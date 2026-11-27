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
        description = "Wyświetla napisy do rozpoznanych dialogów i tekstów dziennika", position = 1)
    default boolean napisy()
    {
        return true;
    }
}
