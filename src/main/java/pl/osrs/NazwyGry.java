package pl.osrs;

import com.google.inject.Singleton;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Singleton
final class NazwyGry
{
    private static final Pattern CHARGES = Pattern.compile("\\s*\\((\\d{1,3})\\)$");

    private final Slownik items = new Slownik("przedmioty.tsv");
    private final Slownik npcs = new Slownik("potwory.tsv");

    String item(String name)
    {
        String polish = items.translate(name);
        if (polish != null || name == null)
        {
            return polish;
        }
        Matcher charges = CHARGES.matcher(name);
        if (charges.find())
        {
            String base = items.translate(name.substring(0, charges.start()));
            return base == null ? null : base + " (" + charges.group(1) + ")";
        }
        return null;
    }

    String itemOrPlural(String name)
    {
        String polish = item(name);
        if (polish == null && name.endsWith("ies"))
        {
            polish = item(name.substring(0, name.length() - 3) + "y");
        }
        if (polish == null && name.endsWith("s"))
        {
            polish = item(name.substring(0, name.length() - 1));
        }
        return polish;
    }

    String npc(String name)
    {
        return npcs.translate(name);
    }
}
