package pl.osrs;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import java.awt.Rectangle;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.UnaryOperator;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.widgets.Widget;

@Singleton
final class PolskieOknaGry
{
    private static final int[] DIALOG_WIDGETS = {
        InterfaceID.ChatLeft.TEXT, InterfaceID.ChatRight.TEXT,
        InterfaceID.Objectbox.TEXT, InterfaceID.Chatmenu.OPTIONS
    };
    // These components belong to the quest list interface (group 399).
    private static final int QUEST_LIST = 399;
    private static final int QUEST_COMPLETION = 153;
    private static final int[] QUEST_LIST_LABELS = {1, 9, 10};
    // Skill guide, level-up and skills panel interface groups.
    private static final int SKILL_GUIDE = 214;
    private static final int LEVEL_UP = 233;
    static final int SKILLS_PANEL = 320;
    private static final int NPC_DIALOG_NAME = 15138820;
    private static final int CONTAINER_WIDGET_TYPE = 0;
    // Verified against the bank and GE interface groups in the local game cache.
    private static final int BANK = 12;
    private static final int BANK_INVENTORY = 15;
    private static final int DEPOSIT_BOX = 192;
    private static final int EXCHANGE_HISTORY = 383;
    private static final int EXCHANGE = 465;
    private static final int EXCHANGE_INVENTORY = 467;
    private static final int[] BANK_LABELS = {3, 29, 31, 33, 35, 37, 40, 42, 45, 47, 49, 81, 87, 93,
        98, 101, 112, 126, 128};

    private final Client client;
    private final NazwyGry names;
    private final Slownik dictionary = new Slownik("teksty.tsv");
    private final Slownik trade = new Slownik("handel.tsv");
    private final Map<Widget, Translation> rendered = new IdentityHashMap<>();
    private boolean frameTranslated;

    @Inject
    PolskieOknaGry(Client client, NazwyGry names)
    {
        this.client = client;
        this.names = names;
    }

    void update()
    {
        if (client.getGameState() != GameState.LOGGED_IN)
        {
            restore();
            return;
        }

        Set<Widget> visited = Collections.newSetFromMap(new IdentityHashMap<>());
        translateQuestWindows(visited);
        UnaryOperator<String> translateQuestList = text -> TekstGry.translateQuestList(text, dictionary);
        for (int component : QUEST_LIST_LABELS)
        {
            translate(client.getWidget(QUEST_LIST, component), translateQuestList, visited, null);
        }
        translatePanel(client.getWidget(QUEST_LIST, 2), translateQuestList, visited);
        translatePanel(client.getWidget(SKILL_GUIDE, 0), this::translateSkillText, visited);
        translatePanel(client.getWidget(SKILLS_PANEL, 0), this::translateSkillText, visited);
        for (int component = 1; component <= 3; component++)
        {
            translate(client.getWidget(LEVEL_UP, component), this::translateSkillText, visited, null);
        }
        translate(client.getWidget(NPC_DIALOG_NAME), text -> TekstGry.translateStyled(text, names::npc),
            visited, null);
        translateTradeWindows(visited);
        rendered.entrySet().removeIf(entry ->
        {
            if (visited.contains(entry.getKey()))
            {
                return false;
            }
            entry.getValue().restore(entry.getKey());
            return true;
        });
    }

    void restoreFrame()
    {
        if (frameTranslated)
        {
            rendered.forEach((widget, text) -> text.restore(widget));
            frameTranslated = false;
        }
    }

    void restore()
    {
        restoreFrame();
        rendered.clear();
    }

    String originalText(Widget widget)
    {
        String current = widget.getText();
        Translation previous = rendered.get(widget);
        return previous != null && previous.polish.equals(current) ? previous.original : current;
    }

    String translateQuestText(String text, boolean journal)
    {
        String polish = journal ? TekstGry.translateJournal(text, dictionary) : TekstGry.translateDialogue(text, dictionary);
        return Objects.equals(text, polish) ? TekstGry.translateQuestPattern(text, dictionary, names) : polish;
    }

    List<String> textEntries(String text, boolean journal)
    {
        return TekstGry.entries(text, journal, dictionary);
    }

    String translateSkillGuide(String option)
    {
        return TekstGry.translateSkillGuide(option, dictionary);
    }

    String translateSkillMessage(String text)
    {
        return TekstGry.translateSkillGameMessage(text, dictionary);
    }

    private void translateQuestWindows(Set<Widget> visited)
    {
        forEachQuestWidget((widget, surface) ->
        {
            boolean journal = surface == QuestSurface.JOURNAL || surface == QuestSurface.JOURNAL_TITLE;
            UnaryOperator<String> translator = text -> translateQuestText(text, journal);
            if (surface == QuestSurface.JOURNAL)
            {
                translatePanel(widget, translator, visited);
            }
            else
            {
                translate(widget, translator, visited, null);
            }
        });
        translatePanel(client.getWidget(QUEST_COMPLETION, 0),
            text -> TekstGry.translateQuestList(text, dictionary), visited);
    }

    private void translatePanel(Widget root, UnaryOperator<String> translator, Set<Widget> visited)
    {
        if (root != null && !root.isHidden())
        {
            translate(root, translator, visited, root.getBounds());
        }
    }

    private String translateSkillText(String text)
    {
        return TekstGry.translateSkillText(text, dictionary, names);
    }

    private void translateTradeWindows(Set<Widget> visited)
    {
        Widget bank = client.getWidget(BANK, 0);
        if (bank != null && !bank.isHidden())
        {
            for (int component : BANK_LABELS)
            {
                translate(client.getWidget(BANK, component), this::translateBankText, visited, null);
            }
        }
        translatePanel(client.getWidget(DEPOSIT_BOX, 0), this::translateBankText, visited);
        translatePanel(client.getWidget(EXCHANGE, 0), this::translateExchangeText, visited);
        translatePanel(client.getWidget(EXCHANGE_HISTORY, 0), this::translateExchangeText, visited);
    }

    static boolean isTradeGroup(int group)
    {
        return group == BANK || group == BANK_INVENTORY || group == DEPOSIT_BOX || group == EXCHANGE
            || group == EXCHANGE_HISTORY || group == EXCHANGE_INVENTORY;
    }

    String translateTradeOption(String option)
    {
        return trade.translate(option);
    }

    private String translateBankText(String text)
    {
        return TekstGry.translateTradeText(text, trade, name -> null);
    }

    private String translateExchangeText(String text)
    {
        return TekstGry.translateTradeText(text, trade, names::item);
    }

    void forEachTextWidget(BiConsumer<Widget, Boolean> consumer)
    {
        forEachQuestWidget((widget, surface) ->
            consumer.accept(widget, surface == QuestSurface.JOURNAL || surface == QuestSurface.JOURNAL_TITLE));
    }

    private void forEachQuestWidget(BiConsumer<Widget, QuestSurface> consumer)
    {
        consumer.accept(client.getWidget(InterfaceID.Questjournal.TITLE), QuestSurface.JOURNAL_TITLE);
        consumer.accept(client.getWidget(InterfaceID.Questjournal.TEXTLAYER), QuestSurface.JOURNAL);
        for (int componentId : DIALOG_WIDGETS)
        {
            consumer.accept(client.getWidget(componentId), QuestSurface.DIALOGUE);
        }
    }

    private void translate(Widget widget, UnaryOperator<String> translator,
                           Set<Widget> visited, Rectangle viewport)
    {
        if (widget == null || widget.isHidden() || !visited.add(widget))
        {
            return;
        }

        if (viewport == null || viewport.intersects(widget.getBounds()))
        {
            translateText(widget, translator);
        }

        Widget[] children = widget.getChildren();
        if (children != null)
        {
            for (Widget child : children)
            {
                translate(child, translator, visited, viewport);
            }
        }
        if (viewport != null && widget.getType() == CONTAINER_WIDGET_TYPE)
        {
            Widget[] staticChildren = widget.getStaticChildren();
            if (staticChildren != null)
            {
                for (Widget child : staticChildren)
                {
                    translate(child, translator, visited, viewport);
                }
            }
        }
    }

    private void translateText(Widget widget, UnaryOperator<String> translator)
    {
        String text = widget.getText();
        if (text == null || text.isEmpty())
        {
            rendered.remove(widget);
            return;
        }

        Translation previous = rendered.get(widget);
        if (previous != null && previous.polish.equals(text))
        {
            return;
        }
        if (previous == null || !previous.original.equals(text))
        {
            previous = new Translation(text, translator.apply(text));
            rendered.put(widget, previous);
        }
        if (!previous.polish.equals(text))
        {
            widget.setText(previous.polish);
            frameTranslated = true;
        }
    }

    private enum QuestSurface
    {
        JOURNAL,
        JOURNAL_TITLE,
        DIALOGUE
    }

    private static final class Translation
    {
        private final String original;
        private final String polish;

        private Translation(String original, String polish)
        {
            this.original = original;
            this.polish = polish;
        }

        private void restore(Widget widget)
        {
            if (!original.equals(polish) && polish.equals(widget.getText()))
            {
                widget.setText(original);
            }
        }
    }
}
