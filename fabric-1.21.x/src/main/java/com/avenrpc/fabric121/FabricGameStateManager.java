package com.avenrpc.fabric121;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.TitleScreen;

import com.avenrpc.common.AvenRPCLogger;
import com.avenrpc.common.GameState;
import com.avenrpc.common.GameStateManager;

import java.util.ArrayList;
import java.util.List;

/**
 * Minecraft 1.21.x implementation of {@link GameStateManager}.
 *
 * <p>Detects main menu, singleplayer, multiplayer, and unknown states from the Minecraft client.
 * Multiplayer is detected via {@link MinecraftClient#getNetworkHandler()} combined with
 * {@link MinecraftClient#isIntegratedServerRunning()} to distinguish external servers from
 * integrated singleplayer servers. Server address detection is intentionally not included.
 */
public class FabricGameStateManager implements GameStateManager {

    private final MinecraftClient client = MinecraftClient.getInstance();
    private GameState currentState = GameState.UNKNOWN;
    private final List<GameStateManager.StateChangeListener> listeners = new ArrayList<>();

    @Override
    public GameState getCurrentState() {
        return detectState();
    }

    @Override
    public void registerStateChangeListener(StateChangeListener listener) {
        listeners.add(listener);
    }

    /** Polls the current state and notifies listeners if it changed. */
    public void tick() {
        GameState previous = currentState;
        GameState state = detectState();
        if (state != previous) {
            currentState = state;
            AvenRPCLogger.info("Game state changed: " + previous + " -> " + state);
            for (GameStateManager.StateChangeListener listener : listeners) {
                try {
                    listener.onStateChanged(previous, state);
                } catch (Throwable t) {
                    com.avenrpc.common.AvenRPCLogger.warn("Error notifying state change listener", t);
                }
            }
        }
    }

    private GameState detectState() {
        if (client == null) {
            return GameState.UNKNOWN;
        }

        // Main menu
        if (FabricCompatibilityAdapter.isMainMenu(client)) {
            return GameState.MAIN_MENU;
        }

        // Connected to an external server (multiplayer)
        // Network handler is non-null and integrated server is not running
        try {
            var networkHandler = client.getNetworkHandler();
            if (networkHandler != null && !client.isIntegratedServerRunning()) {
                return GameState.MULTIPLAYER;
            }
        } catch (Throwable ignored) {
        }

        // Integrated server = singleplayer
        try {
            if (client.isIntegratedServerRunning()) {
                return GameState.SINGLEPLAYER;
            }
        } catch (Throwable ignored) {
        }

        return GameState.UNKNOWN;
    }
}
