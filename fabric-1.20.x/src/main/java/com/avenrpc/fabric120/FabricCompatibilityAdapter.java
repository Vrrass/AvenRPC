package com.avenrpc.fabric120;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.TitleScreen;
import net.fabricmc.loader.api.FabricLoader;

/**
 * Minecraft 1.20.x-specific compatibility adapter.
 *
 * <p>Abstracts the Minecraft/Fabric API calls that differ between versions so the shared
 * Discord RPC implementation remains version-independent.
 */
public final class FabricCompatibilityAdapter {

    private FabricCompatibilityAdapter() {
    }

    /**
     * Returns the Minecraft version string, resolved via Fabric Loader.
     */
    public static String getMinecraftVersion() {
        return FabricLoader.getInstance()
                .getModContainer("minecraft")
                .map(container -> container.getMetadata().getVersion().getFriendlyString())
                .orElse("unknown");
    }

    /**
     * Returns whether the player is currently at the main menu.
     */
    public static boolean isMainMenu(MinecraftClient client) {
        return client.currentScreen instanceof TitleScreen;
    }
}
