package com.avenrpc.common;

/**
 * Detects the currently connected multiplayer server.
 *
 * <p>Implementations are Minecraft-version-specific. The detector must never return the address
 * of a previously visited server and must return {@code null} when not on a multiplayer server.
 */
public interface ServerDetector {

    /**
     * Detects the currently connected multiplayer server.
     *
     * @return a {@link ServerInfo}, or {@code null} if the player is not connected to a
     *         multiplayer server or the server information is unavailable
     */
    ServerInfo detectCurrentServer();
}
