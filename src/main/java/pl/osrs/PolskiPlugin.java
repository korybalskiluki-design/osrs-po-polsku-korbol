package pl.osrs;

import com.google.inject.Inject;
import com.google.inject.Provides;
import net.runelite.api.MenuEntry;
import net.runelite.api.events.MenuOpened;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.overlay.OverlayManager;

@PluginDescriptor(name = "OSRS po polsku (Korbol)", description = "Polskie opcje menu i napisy do wybranych tekstów gry")
public class PolskiPlugin extends Plugin
{
    @Inject private OverlayManager overlays;
    @Inject private PolskieNapisy napisy;
    @Inject private PolskiConfig config;

    private final Slownik menu = new Slownik("menu.tsv");

    @Provides
    PolskiConfig provideConfig(ConfigManager manager)
    {
        return manager.getConfig(PolskiConfig.class);
    }

    @Override
    protected void startUp()
    {
        overlays.add(napisy);
    }

    @Override
    protected void shutDown()
    {
        overlays.remove(napisy);
    }

    @Subscribe(priority = -100)
    public void onMenuOpened(MenuOpened event)
    {
        if (!config.menu())
        {
            return;
        }
        // Leave menus in English while other plugins build or reorder them.
        for (MenuEntry entry : event.getMenuEntries())
        {
            String option = entry.getOption();
            String translation = menu.translate(option);
            if (translation != null)
            {
                entry.setOption(Slownik.forGameFont(translation));
            }
        }
    }
}
