package pl.osrs;

import com.google.inject.Inject;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.MenuAction;
import net.runelite.api.MenuEntry;

final class PolskieCeleMenu
{
    private static final String ARROW = " -> ";
    private static final Pattern LABEL = Pattern.compile("((?:<[^>]*>)*)([^<>]+?)((?:<[^>]*>)*)");
    private static final Pattern LEVEL = Pattern.compile("(?i)\\(level-(\\d+)\\)");
    private static final Set<MenuAction> GROUND_ITEMS = EnumSet.of(
        MenuAction.GROUND_ITEM_FIRST_OPTION, MenuAction.GROUND_ITEM_SECOND_OPTION,
        MenuAction.GROUND_ITEM_THIRD_OPTION, MenuAction.GROUND_ITEM_FOURTH_OPTION,
        MenuAction.GROUND_ITEM_FIFTH_OPTION, MenuAction.EXAMINE_ITEM_GROUND,
        MenuAction.WIDGET_TARGET_ON_GROUND_ITEM, MenuAction.ITEM_USE_ON_GROUND_ITEM);
    private static final Set<MenuAction> NPC_ACTIONS = EnumSet.of(
        MenuAction.NPC_FIRST_OPTION, MenuAction.NPC_SECOND_OPTION, MenuAction.NPC_THIRD_OPTION,
        MenuAction.NPC_FOURTH_OPTION, MenuAction.NPC_FIFTH_OPTION, MenuAction.EXAMINE_NPC,
        MenuAction.WIDGET_TARGET_ON_NPC, MenuAction.ITEM_USE_ON_NPC);

    private final Client client;
    private final NazwyGry names;
    private final List<Change> changes = new ArrayList<>();

    @Inject
    PolskieCeleMenu(Client client, NazwyGry names)
    {
        this.client = client;
        this.names = names;
    }

    void translateFrame()
    {
        if (client.getGameState() != GameState.LOGGED_IN || !changes.isEmpty())
        {
            return;
        }

        for (MenuEntry entry : client.getMenu().getMenuEntries())
        {
            MenuAction action = entry.getType();
            boolean npc = NPC_ACTIONS.contains(action);
            if (!npc && !isItem(entry, action))
            {
                continue;
            }

            String original = entry.getTarget();
            if (original == null || original.isBlank())
            {
                continue;
            }
            String translated = translateTarget(original, npc);
            if (!translated.equals(original))
            {
                entry.setTarget(translated);
                changes.add(new Change(entry, original, translated));
            }
        }
    }

    private static boolean isItem(MenuEntry entry, MenuAction action)
    {
        return GROUND_ITEMS.contains(action) || entry.isItemOp() || entry.getItemId() >= 0
            && (action == MenuAction.CC_OP || action == MenuAction.CC_OP_LOW_PRIORITY
                || action == MenuAction.WIDGET_TARGET_ON_WIDGET || action == MenuAction.WIDGET_TARGET
                || action == MenuAction.EXAMINE_ITEM || action == MenuAction.ITEM_USE
                || action == MenuAction.ITEM_USE_ON_ITEM || action == MenuAction.WIDGET_USE_ON_ITEM);
    }

    private String translateTarget(String target, boolean npc)
    {
        int arrow = target.indexOf(ARROW);
        String prefix = "";
        if (arrow >= 0)
        {
            prefix = translateLabel(target.substring(0, arrow), names::item) + ARROW;
            target = target.substring(arrow + ARROW.length());
        }
        Matcher level = LEVEL.matcher(target);
        if (npc && level.find())
        {
            String name = target.substring(0, level.start()).stripTrailing();
            String polish = translateLabel(name, names::npc);
            if (name.equals(polish))
            {
                return prefix + target;
            }
            return prefix + polish + " (poz. " + level.group(1) + ")"
                + target.substring(level.end());
        }
        return prefix + translateLabel(target, npc ? names::npc : names::item);
    }

    private static String translateLabel(String label, Function<String, String> lookup)
    {
        Matcher matcher = LABEL.matcher(label);
        if (!matcher.matches())
        {
            return label;
        }
        String polish = lookup.apply(matcher.group(2));
        return polish == null ? label : matcher.group(1) + Slownik.forGameFont(polish) + matcher.group(3);
    }

    void restoreFrame()
    {
        for (Change change : changes)
        {
            if (change.translated.equals(change.entry.getTarget()))
            {
                change.entry.setTarget(change.original);
            }
        }
        changes.clear();
    }

    private static final class Change
    {
        private final MenuEntry entry;
        private final String original;
        private final String translated;

        private Change(MenuEntry entry, String original, String translated)
        {
            this.entry = entry;
            this.original = original;
            this.translated = translated;
        }
    }
}
