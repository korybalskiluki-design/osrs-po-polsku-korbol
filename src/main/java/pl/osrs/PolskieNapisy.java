package pl.osrs;

import com.google.inject.Inject;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.util.LinkedHashSet;
import java.util.Set;
import net.runelite.api.Client;
import net.runelite.api.widgets.Widget;
import net.runelite.api.widgets.WidgetInfo;
import net.runelite.client.ui.overlay.OverlayPanel;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.components.LineComponent;
import net.runelite.client.ui.overlay.components.TitleComponent;

final class PolskieNapisy extends OverlayPanel
{
    private static final Font FONT = new Font(Font.SANS_SERIF, Font.PLAIN, 13);
    private static final int TEXT_WIDTH = 290;
    private static final WidgetInfo[] TEXT_WIDGETS = {
        WidgetInfo.DIALOG_NPC_TEXT, WidgetInfo.DIALOG_PLAYER_TEXT,
        WidgetInfo.DIALOG_SPRITE_TEXT, WidgetInfo.DIALOG_OPTION_OPTIONS,
        WidgetInfo.DIARY_QUEST_WIDGET_TITLE, WidgetInfo.DIARY_QUEST_WIDGET_TEXT
    };

    private final Client client;
    private final PolskiConfig config;
    private final Slownik texts = new Slownik("teksty.tsv");

    @Inject
    PolskieNapisy(Client client, PolskiConfig config)
    {
        this.client = client;
        this.config = config;
        setPosition(OverlayPosition.ABOVE_CHATBOX_RIGHT);
    }

    @Override
    public Dimension render(Graphics2D graphics)
    {
        if (!config.napisy())
        {
            return null;
        }

        Set<String> translations = new LinkedHashSet<>();
        for (WidgetInfo info : TEXT_WIDGETS)
        {
            collect(client.getWidget(info), translations);
        }
        if (translations.isEmpty())
        {
            return null;
        }

        Graphics2D layer = (Graphics2D) graphics.create();
        try
        {
            layer.setFont(FONT);
            getPanelComponent().setPreferredSize(new Dimension(TEXT_WIDTH + 10, 0));
            getPanelComponent().getChildren().add(TitleComponent.builder().text("Tłumaczenie").build());
            FontMetrics metrics = layer.getFontMetrics();
            for (String translation : translations)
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
            return super.render(layer);
        }
        finally
        {
            layer.dispose();
        }
    }

    private void collect(Widget widget, Set<String> translations)
    {
        if (widget == null || widget.isHidden())
        {
            return;
        }
        String text = widget.getText();
        if (text != null)
        {
            String plain = text.replace("<br>", " ").replaceAll("<[^>]*>", "");
            String translation = texts.translate(plain);
            if (translation != null)
            {
                translations.add(translation);
            }
        }
        Widget[] children = widget.getChildren();
        if (children != null)
        {
            for (Widget child : children)
            {
                collect(child, translations);
            }
        }
    }

    private void addLine(String text)
    {
        getPanelComponent().getChildren().add(LineComponent.builder().left(text).build());
    }
}
