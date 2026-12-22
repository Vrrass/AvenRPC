package com.avenrpc.common;

import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Minimal logger for Aven RPC.
 *
 * <p>Kept dependency-free (uses {@link java.util.logging}) so the common module remains
 * independent of Minecraft and third-party logging frameworks.
 */
public final class AvenRPCLogger {

    private static final Logger LOGGER = Logger.getLogger("AvenRPC");

    private AvenRPCLogger() {
    }

    public static void debug(String message) {
        LOGGER.log(Level.FINE, message);
    }

    public static void info(String message) {
        LOGGER.log(Level.INFO, message);
    }

    public static void warn(String message) {
        LOGGER.log(Level.WARNING, message);
    }

    public static void warn(String message, Throwable throwable) {
        LOGGER.log(Level.WARNING, message, throwable);
    }

    public static void error(String message) {
        LOGGER.log(Level.SEVERE, message);
    }

    public static void error(String message, Throwable throwable) {
        LOGGER.log(Level.SEVERE, message, throwable);
    }
}
