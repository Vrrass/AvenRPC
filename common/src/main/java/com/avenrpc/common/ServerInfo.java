package com.avenrpc.common;

/**
 * Information about the currently connected multiplayer server.
 */
public class ServerInfo {

    /** The server address (e.g. {@code hypixel.net}). May be {@code null}. */
    public final String address;

    /** The human-readable server name, if known. May be {@code null}. */
    public final String name;

    public ServerInfo(String address, String name) {
        this.address = address;
        this.name = name;
    }

    /** Returns the best display string for the server: name if available, otherwise address. */
    public String getDisplayName() {
        if (name != null && !name.isEmpty()) {
            return name;
        }
        return address;
    }

    @Override
    public String toString() {
        return "ServerInfo{address='" + address + "', name='" + name + "'}";
    }
}
