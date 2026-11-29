package pl.osrs;

import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;

@ConfigGroup("osrspopolsku")
public interface PolskiConfig extends Config
{
    @ConfigItem(keyName = "menu", name = "Menu po polsku",
        description = "Tłumaczy rozpoznane opcje po kliknięciu prawym przyciskiem myszy", position = 0)
    default boolean menu()
    {
        return true;
    }

    @ConfigItem(keyName = "napisy", name = "Polskie napisy",
        description = "Tłumaczy rozpoznany tekst w dialogach, zadaniach, umiejętnościach, banku i na giełdzie", position = 1)
    default boolean napisy()
    {
        return true;
    }

    @ConfigItem(keyName = "komunikaty", name = "Komunikaty systemowe",
        description = "Wyświetla polskie napisy do rozpoznanych komunikatów gry", position = 2)
    default boolean komunikaty()
    {
        return true;
    }

    @ConfigItem(keyName = "pokrycie", name = "Pokrycie wbudowanego słownika",
        description = "Pokazuje, ile wykrytych tekstów w bieżącym oknie obsługuje wbudowane tłumaczenie", position = 3)
    default boolean pokrycie()
    {
        return false;
    }

    @ConfigItem(keyName = "nazwy", name = "Polskie nazwy w menu",
        description = "Tłumaczy rozpoznane nazwy przedmiotów i potworów w menu gry", position = 4)
    default boolean nazwy()
    {
        return true;
    }

    @ConfigItem(keyName = "zbadaj", name = "Opisy Zbadaj po polsku",
        description = "Tłumaczy rozpoznane opisy po użyciu opcji Zbadaj", position = 5)
    default boolean zbadaj()
    {
        return true;
    }
}
