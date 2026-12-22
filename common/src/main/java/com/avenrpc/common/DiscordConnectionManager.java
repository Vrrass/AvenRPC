package com.avenrpc.common;

import dev.firstdark.rpc.DiscordRpc;
import dev.firstdark.rpc.handlers.DiscordEventHandler;
import dev.firstdark.rpc.handlers.RPCEventHandler;
import dev.firstdark.rpc.models.User;
import dev.firstdark.rpc.enums.ErrorCode;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Manages the Discord RPC connection lifecycle: connect, disconnect, reconnection and shutdown.
 *
 * <p>All Discord communication happens off the Minecraft main thread. Discord not being installed
 * or running is handled gracefully: the connection attempts fail silently and are retried with
 * exponential backoff until Discord becomes available or the mod shuts down.
 *
 * <p>Invalid Application IDs are treated as permanent configuration errors: no retries are
 * attempted and the mod logs a single actionable error instead.
 */
public class DiscordConnectionManager {

    private static final int INITIAL_RETRY_DELAY_SECONDS = 5;
    private static final int MAX_RETRY_DELAY_SECONDS = 60;
    private static final int MAX_RETRY_ATTEMPTS = 12;

    private final DiscordRpc rpc = new DiscordRpc();
    private final DiscordEventHandler handler = new RPCEventHandler() {
        @Override
        public void ready(User user) {
            retryCount = 0;
            permanentError = false;
            connected = true;
            initialized = true;
            retryScheduled = false;
            AvenRPCLogger.info("Discord RPC connection established successfully.");
        }

        @Override
        public void disconnected(ErrorCode errorCode, String message) {
            connected = false;
            if (isPermanentError(message)) {
                permanentError = true;
                retryScheduled = false;
                AvenRPCLogger.error("Discord RPC disabled due to permanent error: " + message);
                return;
            }
            AvenRPCLogger.warn("Discord RPC disconnected: " + errorCode + " - " + message);
            scheduleRetry();
        }

        @Override
        public void errored(ErrorCode errorCode, String message) {
            if (isPermanentError(message)) {
                permanentError = true;
                retryScheduled = false;
                AvenRPCLogger.error("Discord RPC disabled due to permanent error: " + message);
                return;
            }
            AvenRPCLogger.error("Discord RPC error: " + errorCode + " - " + message);
        }
    };

    private volatile boolean connected = false;
    private volatile boolean initialized = false;
    private volatile boolean permanentError = false;
    private volatile String applicationId;
    private volatile int retryCount = 0;
    private volatile boolean retryScheduled = false;
    private final AtomicBoolean shutdown = new AtomicBoolean(false);
    private ScheduledExecutorService retryScheduler;

    /** Whether Discord is currently connected and ready. */
    public boolean isConnected() {
        return connected && initialized && !shutdown.get() && !permanentError;
    }

    /** Whether a permanent configuration error (e.g. invalid Application ID) has occurred. */
    public boolean hasPermanentError() {
        return permanentError;
    }

    private static boolean isPermanentError(String message) {
        if (message == null) {
            return false;
        }
        String lower = message.toLowerCase();
        return lower.contains("invalid client id")
                || lower.contains("invalid_client_id")
                || lower.contains("invalid application id")
                || lower.contains("invalid_application_id");
    }

    /**
     * Initializes and connects to Discord asynchronously.
     *
     * @param applicationId the Discord Application ID
     * @return a future that completes when the initial connection attempt finishes
     */
    public CompletableFuture<Void> connect(String applicationId) {
        this.applicationId = applicationId;
        return CompletableFuture.runAsync(() -> {
            attemptConnect();
        });
    }

    private void attemptConnect() {
        if (shutdown.get() || permanentError) {
            return;
        }
        try {
            rpc.init(applicationId, handler, false);
            initialized = true;
            AvenRPCLogger.info("Discord RPC initialized, awaiting connection from Discord client...");
        } catch (Throwable t) {
            initialized = false;
            connected = false;
            AvenRPCLogger.warn("Discord RPC connection failed due to a temporary error. Retrying...", t);
            scheduleRetry();
        }
    }

    private void scheduleRetry() {
        if (shutdown.get() || permanentError || retryScheduled || retryCount >= MAX_RETRY_ATTEMPTS) {
            if (retryCount >= MAX_RETRY_ATTEMPTS && !permanentError) {
                AvenRPCLogger.error("Max reconnect attempts reached. Giving up.");
            }
            return;
        }
        retryScheduled = true;
        int delay = Math.min(INITIAL_RETRY_DELAY_SECONDS * (1 << Math.min(retryCount, 4)), MAX_RETRY_DELAY_SECONDS);
        ensureRetryScheduler();
        retryScheduler.schedule(() -> {
            retryScheduled = false;
            if (shutdown.get() || permanentError) {
                return;
            }
            retryCount++;
            AvenRPCLogger.info("Discord RPC connection failed due to a temporary error. Retrying... (attempt " + retryCount + ")");
            attemptConnect();
        }, delay, TimeUnit.SECONDS);
    }

    private void ensureRetryScheduler() {
        if (retryScheduler == null || retryScheduler.isShutdown()) {
            retryScheduler = Executors.newSingleThreadScheduledExecutor(r -> {
                Thread t = new Thread(r, "AvenRPC-Discord-Retry");
                t.setDaemon(true);
                return t;
            });
        }
    }

    /** Disconnects and shuts down the Discord RPC connection. Cancels all pending retries. */
    public void disconnect() {
        shutdown.set(true);
        retryScheduled = false;
        permanentError = false;
        if (retryScheduler != null) {
            retryScheduler.shutdownNow();
            retryScheduler = null;
        }
        try {
            rpc.shutdown();
        } catch (Throwable t) {
            AvenRPCLogger.warn("Error shutting down Discord RPC", t);
        } finally {
            initialized = false;
            connected = false;
        }
    }

    /** Runs Discord callbacks. Should be called periodically from a background thread. */
    public void runCallbacks() {
        if (initialized && !shutdown.get() && !permanentError) {
            try {
                rpc.runCallbacks();
            } catch (Throwable t) {
                AvenRPCLogger.warn("Error running Discord RPC callbacks", t);
            }
        }
    }

    /** Returns the underlying {@link DiscordRpc} instance for updating presence. */
    public DiscordRpc getRpc() {
        return rpc;
    }

    /** Returns the configured application ID, or {@code null} if not initialized. */
    public String getApplicationId() {
        return applicationId;
    }
}
