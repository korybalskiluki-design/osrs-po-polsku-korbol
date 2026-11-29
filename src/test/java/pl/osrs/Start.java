package pl.osrs;

import net.runelite.client.RuneLite;
import net.runelite.client.externalplugins.ExternalPluginManager;

public final class Start
{
    private Start() {}

    public static void main(String[] args) throws Exception
    {
        ExternalPluginManager.loadBuiltin(PolskiPlugin.class);
        RuneLite.main(args);
    }
}
