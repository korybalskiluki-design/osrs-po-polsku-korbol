package pl.osrs;

import com.google.inject.Inject;
import com.google.inject.Provides;
import java.util.function.UnaryOperator;
import net.runelite.api.ChatMessageType;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.MenuEntry;
import net.runelite.api.MessageNode;
import net.runelite.api.events.BeforeRender;
import net.runelite.api.events.ChatMessage;
import net.runelite.api.events.ClientTick;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.MenuOpened;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.DrawManager;
import net.runelite.client.ui.overlay.OverlayManager;

@PluginDescriptor(name = "OSRS po polsku (Korbol)", description = "Polskie opcje menu i napisy do wybranych tekstów gry")
public class PolskiPlugin extends Plugin
{
    @Inject private OverlayManager overlays;
    @Inject private PolskieNapisy napisy;
    @Inject private PolskiConfig config;
    @Inject private ClientThread clientThread;
    @Inject private PolskieOknaGry oknaGry;
    @Inject private DrawManager drawManager;
    @Inject private PolskieCeleMenu celeMenu;
    @Inject private Client client;

    private final Slownik menu = new Slownik("menu.tsv");
    private final Slownik opisy = new Slownik("opisy.tsv");
    private final Runnable afterDraw = () -> clientThread.invoke(this::restoreFrame);

    @Provides
    PolskiConfig provideConfig(ConfigManager manager)
    {
        return manager.getConfig(PolskiConfig.class);
    }

    @Override
    protected void startUp()
    {
        overlays.add(napisy);
        drawManager.registerEveryFrameListener(afterDraw);
    }

    @Override
    protected void shutDown()
    {
        drawManager.unregisterEveryFrameListener(afterDraw);
        overlays.remove(napisy);
        napisy.clearGameMessage();
        clientThread.invoke(() ->
        {
            oknaGry.restore();
            celeMenu.restoreFrame();
        });
    }

    @Subscribe(priority = -100)
    public void onBeforeRender(BeforeRender event)
    {
        if (config.napisy())
        {
            oknaGry.update();
        }
        else
        {
            oknaGry.restore();
        }
        if (config.nazwy())
        {
            celeMenu.translateFrame();
        }
    }

    @Subscribe(priority = 100)
    public void onClientTick(ClientTick event)
    {
        // Restore game text even if a frame was skipped by the renderer.
        restoreFrame();
    }

    private void restoreFrame()
    {
        oknaGry.restoreFrame();
        celeMenu.restoreFrame();
    }

    @Subscribe(priority = -100)
    public void onChatMessage(ChatMessage event)
    {
        if (config.komunikaty() && event.getType() == ChatMessageType.GAMEMESSAGE)
        {
            if (!replaceChatMessage(event, oknaGry::translateSkillMessage))
            {
                napisy.onGameMessage(event.getMessage());
            }
            return;
        }
        if (!config.zbadaj() || (event.getType() != ChatMessageType.ITEM_EXAMINE
            && event.getType() != ChatMessageType.NPC_EXAMINE && event.getType() != ChatMessageType.OBJECT_EXAMINE))
        {
            return;
        }
        replaceChatMessage(event, text -> TekstGry.translateDialogue(text, opisy));
    }

    private boolean replaceChatMessage(ChatMessage event, UnaryOperator<String> translate)
    {
        MessageNode message = event.getMessageNode();
        String source = message == null ? null : message.getValue();
        if (source == null)
        {
            return false;
        }
        String polish = translate.apply(source);
        if (source.equals(polish))
        {
            return false;
        }
        message.setValue(polish);
        client.refreshChat();
        return true;
    }

    @Subscribe
    public void onGameStateChanged(GameStateChanged event)
    {
        if (event.getGameState() != GameState.LOGGED_IN)
        {
            napisy.clearGameMessage();
        }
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
            if (option == null)
            {
                continue;
            }
            int group = entry.getParam1() >>> 16;
            boolean trade = PolskieOknaGry.isTradeGroup(group);
            String translation = trade ? oknaGry.translateTradeOption(option) : null;
            if (translation == null)
            {
                translation = menu.translate(option);
            }
            if (translation == null && trade)
            {
                translation = TekstGry.translateTradeQuantity(option, menu);
            }
            if (translation == null && group == PolskieOknaGry.SKILLS_PANEL)
            {
                translation = oknaGry.translateSkillGuide(option);
            }
            if (translation != null)
            {
                entry.setOption(Slownik.forGameFont(translation));
            }
        }
    }
}
