package com.avenrpc.fabric121;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;

import com.avenrpc.common.AvenRPCLogger;
import com.avenrpc.common.ConfigManager;
import com.avenrpc.common.DeveloperConfig;
import com.avenrpc.common.DiscordConnectionManager;
import com.avenrpc.common.DiscordRPCManager;
import com.avenrpc.common.GameState;
import com.avenrpc.common.PresenceManager;

import java.nio.file.Path;

/**
 * Fabric client entrypoint for Aven RPC on Minecraft 1.21.x.
 *
 * <p>Wires together the shared Discord RPC implementation with the Minecraft-specific game
 * state detection. Properly shuts down Discord RPC when Minecraft closes so the presence does
 * not remain visible after the client exits. Server address detection is intentionally not
 * included; the mod reports only the broad game state.
 */
public class AvenRPCMod implements ClientModInitializer {

    private static final String MOD_ID = "avenrpc";

    private ConfigManager configManager;
    private FabricGameStateManager gameStateManager;
    private DiscordConnectionManager connectionManager;
    private PresenceManager presenceManager;
    private DiscordRPCManager discordRPCManager;

    @Override
    public void onInitializeClient() {
        AvenRPCLogger.info("Initializing Aven RPC on Minecraft 1.21.x");

        Path configDir = MinecraftClient.getInstance().runDirectory.toPath().resolve("config");

        configManager = new ConfigManager(configDir);
        configManager.load();

        presenceManager = new PresenceManager(configManager);

        connectionManager = new DiscordConnectionManager();
        discordRPCManager = new DiscordRPCManager(connectionManager, presenceManager);

        gameStateManager = new FabricGameStateManager();

        discordRPCManager.init(DeveloperConfig.DEFAULT_APPLICATION_ID);

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            try {
                connectionManager.runCallbacks();
                GameState state = gameStateManager.getCurrentState();
                String mcVersion = com.avenrpc.fabric121.FabricCompatibilityAdapter.getMinecraftVersion();
                discordRPCManager.onStateChanged(state, mcVersion);
            } catch (Throwable t) {
                AvenRPCLogger.error("Error in Aven RPC tick", t);
            }
        });

        configManager.setReloadListener(cfg -> AvenRPCLogger.info("Aven RPC configuration reloaded"));

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            AvenRPCLogger.info("Minecraft client stopping, shutting down Aven RPC");
            if (discordRPCManager != null) {
                discordRPCManager.shutdown();
            }
            if (connectionManager != null) {
                connectionManager.disconnect();
            }
            AvenRPCLogger.info("Aven RPC shut down");
        }, "AvenRPC-Shutdown"));

        AvenRPCLogger.info("Aven RPC initialized");
    }
}
