package com.avenrpc.common;

/**
 * The Minecraft game states Aven RPC reports to Discord.
 */
public enum GameState {
    /** The player is at the Minecraft main menu. */
    MAIN_MENU,
    /** The player is connecting to a server. */
    CONNECTING,
    /** The player is in a singleplayer world. */
    SINGLEPLAYER,
    /** The player is connected to a multiplayer server. */
    MULTIPLAYER,
    /** The player is disconnecting from a server. */
    DISCONNECTING,
    /** The state could not be determined (e.g. during loading screens). */
    UNKNOWN
}
