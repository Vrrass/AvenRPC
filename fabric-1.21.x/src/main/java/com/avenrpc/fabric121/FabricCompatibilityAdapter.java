package com.avenrpc.fabric121;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.TitleScreen;
import net.fabricmc.loader.api.FabricLoader;

/**
 * Minecraft 1.21.x-specific compatibility adapter.
 */
public final class FabricCompatibilityAdapter {

    private FabricCompatibilityAdapter() {
    }

    public static String getMinecraftVersion() {
        return FabricLoader.getInstance()
                .getModContainer("minecraft")
                .map(container -> container.getMetadata().getVersion().getFriendlyString())
                .orElse("unknown");
    }

    public static boolean isMainMenu(MinecraftClient client) {
        return client.currentScreen instanceof TitleScreen;
    }
}
