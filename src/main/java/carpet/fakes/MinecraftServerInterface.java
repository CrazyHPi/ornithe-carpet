package carpet.fakes;

import carpet.helpers.ServerTickRateManager;

public interface MinecraftServerInterface {
    // g4mespeed compat
    // 	private static final String MINECRAFT_SERVER_INTERFACE_CLASSPATH = "carpet.fakes.MinecraftServerInterface";
    ServerTickRateManager getTickRateManager();
}
