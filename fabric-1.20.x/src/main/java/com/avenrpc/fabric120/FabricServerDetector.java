package com.avenrpc.fabric120;

import net.minecraft.client.MinecraftClient;

import com.avenrpc.common.AvenRPCLogger;
import com.avenrpc.common.ServerDetector;
import com.avenrpc.common.ServerInfo;

/**
 * Minecraft 1.20.x implementation of {@link ServerDetector}.
 *
 * <p>Reads the currently connected multiplayer server address from the Minecraft client using
 * reflective access so it tolerates minor naming differences between versions. Never returns
 * the address of a previously visited server.
 */
public class FabricServerDetector implements ServerDetector {

    private final MinecraftClient client = MinecraftClient.getInstance();

    @Override
    public ServerInfo detectCurrentServer() {
        Object entry = findCurrentServerEntry(client);
        if (entry == null) {
            return null;
        }
        String address = readStringField(entry, "address");
        if (address == null) {
            return null;
        }
        String name = readStringField(entry, "name");
        return new ServerInfo(address, name);
    }

    private Object findCurrentServerEntry(MinecraftClient client) {
        try {
            java.lang.reflect.Field field = MinecraftClient.class.getDeclaredField("currentServerEntry");
            field.setAccessible(true);
            Object value = field.get(client);
            if (value != null) {
                return value;
            }
        } catch (Throwable ignored) {
        }
        try {
            java.lang.reflect.Method method = MinecraftClient.class.getMethod("getCurrentServerEntry");
            return method.invoke(client);
        } catch (Throwable ignored) {
        }
        return null;
    }

    private String readStringField(Object object, String fieldName) {
        try {
            java.lang.reflect.Field field = object.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            Object value = field.get(object);
            if (value instanceof String) {
                return (String) value;
            }
        } catch (Throwable ignored) {
        }
        return null;
    }
}
