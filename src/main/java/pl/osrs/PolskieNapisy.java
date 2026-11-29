package pl.osrs;

import com.google.inject.Inject;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import net.runelite.api.widgets.Widget;
import net.runelite.client.ui.overlay.OverlayPanel;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.components.LineComponent;
import net.runelite.client.ui.overlay.components.TitleComponent;

final class PolskieNapisy extends OverlayPanel
{
    private static final Font FONT = new Font(Font.SANS_SERIF, Font.PLAIN, 13);
    private static final int TEXT_WIDTH = 290;
    private static final long NOTICE_DURATION_NS = 6_000_000_000L;

    private final PolskiConfig config;
    private final PolskieOknaGry oknaGry;
    private final Slownik gameMessages = new Slownik("komunikaty.tsv");
    private volatile GameNotice notice;

    @Inject
    PolskieNapisy(PolskiConfig config, PolskieOknaGry oknaGry)
    {
        this.config = config;
        this.oknaGry = oknaGry;
        setPosition(OverlayPosition.ABOVE_CHATBOX_RIGHT);
    }

    @Override
    public Dimension render(Graphics2D graphics)
    {
        Map<String, Boolean> coverage = new LinkedHashMap<>();
        if (config.napisy() && config.pokrycie())
        {
            Set<Widget> visited = Collections.newSetFromMap(new IdentityHashMap<>());
            oknaGry.forEachTextWidget((widget, journal) ->
            {
                Rectangle viewport = journal && widget != null && widget.getType() == 0 ? widget.getBounds() : null;
                collect(widget, journal, coverage, visited, viewport);
            });
        }
        GameNotice current = notice;
        String message = config.komunikaty() && current != null
            && System.nanoTime() - current.createdAt < NOTICE_DURATION_NS ? current.text : null;
        boolean showCoverage = !coverage.isEmpty();
        if (message == null && !showCoverage)
        {
            return null;
        }

        Graphics2D layer = (Graphics2D) graphics.create();
        try
        {
            layer.setFont(FONT);
            getPanelComponent().setPreferredSize(new Dimension(TEXT_WIDTH + 10, 0));
            getPanelComponent().getChildren().add(TitleComponent.builder().text("Tłumaczenie").build());
            if (message != null)
            {
                wrap(message, layer.getFontMetrics());
            }
            if (showCoverage)
            {
                long matches = coverage.values().stream().filter(Boolean::booleanValue).count();
                addLine("Pokrycie tego okna: " + matches + "/" + coverage.size());
            }
            return super.render(layer);
        }
        finally
        {
            layer.dispose();
        }
    }

    void onGameMessage(String raw)
    {
        String translated = raw == null ? null : gameMessages.translate(TekstGry.plain(raw));
        if (translated != null)
        {
            notice = new GameNotice(translated);
        }
    }

    void clearGameMessage()
    {
        notice = null;
    }

    private void collect(Widget widget, boolean journal, Map<String, Boolean> entries,
                         Set<Widget> visited, Rectangle viewport)
    {
        if (widget == null || widget.isHidden() || !visited.add(widget))
        {
            return;
        }
        if (viewport == null || viewport.intersects(widget.getBounds()))
        {
            String original = oknaGry.originalText(widget);
            for (String text : oknaGry.textEntries(original, journal))
            {
                String polish = oknaGry.translateQuestText(text, journal);
                entries.merge(text, !text.equals(polish), Boolean::logicalOr);
            }
        }
        Widget[] children = widget.getChildren();
        if (children != null)
        {
            for (Widget child : children)
            {
                collect(child, journal, entries, visited, viewport);
            }
        }
        if (viewport != null && widget.getType() == 0)
        {
            Widget[] staticChildren = widget.getStaticChildren();
            if (staticChildren != null)
            {
                for (Widget child : staticChildren)
                {
                    collect(child, journal, entries, visited, viewport);
                }
            }
        }
    }

    private void wrap(String translation, FontMetrics metrics)
    {
        StringBuilder line = new StringBuilder();
        for (String word : translation.split(" "))
        {
            if (line.length() > 0 && metrics.stringWidth(line + " " + word) > TEXT_WIDTH)
            {
                addLine(line.toString());
                line.setLength(0);
            }
            if (line.length() > 0)
            {
                line.append(' ');
            }
            line.append(word);
        }
        addLine(line.toString());
    }

    private static final class GameNotice
    {
        private final String text;
        private final long createdAt = System.nanoTime();

        private GameNotice(String text)
        {
            this.text = text;
        }
    }

    private void addLine(String text)
    {
        getPanelComponent().getChildren().add(LineComponent.builder().left(text).build());
    }
}
