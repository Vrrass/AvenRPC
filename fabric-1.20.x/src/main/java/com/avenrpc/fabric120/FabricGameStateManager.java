package com.avenrpc.fabric120;

import net.minecraft.client.MinecraftClient;

import com.avenrpc.common.AvenRPCLogger;
import com.avenrpc.common.GameState;
import com.avenrpc.common.GameStateManager;
import com.avenrpc.common.ServerInfo;

import java.util.ArrayList;
import java.util.List;

/**
 * Minecraft 1.20.x implementation of {@link GameStateManager}.
 *
 * <p>Detects main menu, singleplayer and multiplayer states from the Minecraft client and
 * notifies registered listeners of transitions.
 */
public class FabricGameStateManager implements GameStateManager {

    private final MinecraftClient client = MinecraftClient.getInstance();
    private final FabricServerDetector serverDetector = new FabricServerDetector();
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
        if (FabricCompatibilityAdapter.isMainMenu(client)) {
            return GameState.MAIN_MENU;
        }
        if (client.isIntegratedServerRunning()) {
            return GameState.SINGLEPLAYER;
        }
        if (serverDetector.detectCurrentServer() != null) {
            return GameState.MULTIPLAYER;
        }
        return GameState.UNKNOWN;
    }
}
