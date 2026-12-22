package com.avenrpc.common;

/**
 * Detects the current Minecraft game state and notifies listeners of transitions.
 *
 * <p>Implementations are Minecraft-version-specific. The common module depends only on this
 * interface and the {@link GameState} enum. Server address detection is intentionally not
 * included; the mod reports only the broad game state (main menu, singleplayer, multiplayer).
 */
public interface GameStateManager {

    /**
     * Returns the current game state.
     *
     * @return the current {@link GameState}, never {@code null}
     */
    GameState getCurrentState();

    /**
     * Registers a listener invoked whenever the detected game state changes.
     *
     * @param listener the state change listener
     */
    void registerStateChangeListener(StateChangeListener listener);

    /** Listener for game state transitions. */
    @FunctionalInterface
    interface StateChangeListener {
        /**
         * Called when the game state changes.
         *
         * @param oldState the previous state
         * @param newState the new state
         */
        void onStateChanged(GameState oldState, GameState newState);
    }
}
