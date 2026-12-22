package com.avenrpc.common;

import dev.firstdark.rpc.models.DiscordRichPresence;
import dev.firstdark.rpc.models.DiscordRichPresence.RPCButton;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * High-level Discord Rich Presence manager.
 *
 * <p>Ties together the Discord connection and presence building. Updates are throttled so the
 * presence is only sent to Discord when the game state actually changes.
 */
public class DiscordRPCManager {

    private final DiscordConnectionManager connectionManager;
    private final PresenceManager presenceManager;
    private final ScheduledExecutorService scheduler;

    private volatile GameState lastState = GameState.UNKNOWN;
    private volatile String lastMcVersion = null;
    private volatile PresenceData lastPresence = null;
    private volatile long sessionStartTimeMs = System.currentTimeMillis();

    public DiscordRPCManager(DiscordConnectionManager connectionManager, PresenceManager presenceManager) {
        this.connectionManager = connectionManager;
        this.presenceManager = presenceManager;
        this.scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "AvenRPC-Discord-Updater");
            t.setDaemon(true);
            return t;
        });
    }

    /**
     * Initializes Discord RPC and connects asynchronously.
     *
     * @param applicationId the Discord Application ID
     */
    public void init(String applicationId) {
        sessionStartTimeMs = System.currentTimeMillis();

        connectionManager.connect(applicationId);
        scheduleUpdates();
        AvenRPCLogger.info("DiscordRPCManager initialized, scheduling presence updates (interval: "
                + presenceManager.getConfig().settings.updateInterval + "s)");
    }

    /** Starts the periodic presence update task. */
    private void scheduleUpdates() {
        int interval = presenceManager.getConfig().settings.updateInterval;
        if (interval <= 0) {
            interval = DeveloperConfig.DEFAULT_UPDATE_INTERVAL;
        }
        scheduler.scheduleAtFixedRate(this::tick, 0, interval, TimeUnit.SECONDS);
        AvenRPCLogger.debug("Discord presence update task scheduled (interval: " + interval + "s)");
    }

    /** Called on each update tick. Sends a presence update only when something changed. */
    private void tick() {
        if (!connectionManager.isConnected() || connectionManager.hasPermanentError()) {
            return;
        }
        GameState state = lastState;
        String mcVersion = lastMcVersion;
        PresenceData data = presenceManager.buildPresence(state, sessionStartTimeMs, mcVersion);
        if (shouldUpdate(data)) {
            sendPresence(data);
            lastPresence = data;
        }
    }

    /** Returns whether the new presence differs from the last sent presence. */
    private boolean shouldUpdate(PresenceData data) {
        if (lastPresence == null) {
            return true;
        }
        if (data.isClear() != lastPresence.isClear()) {
            return true;
        }
        if (data.isClear()) {
            return false;
        }
        return !java.util.Objects.equals(data.details, lastPresence.details)
                || !java.util.Objects.equals(data.state, lastPresence.state)
                || !java.util.Objects.equals(data.largeImageKey, lastPresence.largeImageKey)
                || !java.util.Objects.equals(data.smallImageKey, lastPresence.smallImageKey)
                || !java.util.Objects.equals(data.largeImageText, lastPresence.largeImageText)
                || !java.util.Objects.equals(data.smallImageText, lastPresence.smallImageText)
                || !java.util.Objects.equals(data.startTimestamp, lastPresence.startTimestamp)
                || !java.util.Objects.equals(data.buttonLabel1, lastPresence.buttonLabel1)
                || !java.util.Objects.equals(data.buttonUrl1, lastPresence.buttonUrl1);
    }

    private void sendPresence(PresenceData data) {
        try {
            var builder = DiscordRichPresence.builder();
            if (data.isClear()) {
                builder.details("").state("");
                AvenRPCLogger.info("Cleared Discord presence (state: " + lastState + ")");
            } else {
                builder
                        .details(data.details == null ? "" : data.details)
                        .state(data.state == null ? "" : data.state)
                        .largeImageKey(data.largeImageKey == null ? "" : data.largeImageKey)
                        .largeImageText(data.largeImageText == null ? "" : data.largeImageText)
                        .smallImageKey(data.smallImageKey == null ? "" : data.smallImageKey)
                        .smallImageText(data.smallImageText == null ? "" : data.smallImageText);
                if (data.buttonLabel1 != null && data.buttonUrl1 != null
                        && !data.buttonLabel1.isEmpty() && !data.buttonUrl1.isEmpty()) {
                    RPCButton button = RPCButton.of(data.buttonLabel1, data.buttonUrl1);
                    builder.button(button);
                    AvenRPCLogger.debug("Added Discord button: '" + data.buttonLabel1 + "' -> " + data.buttonUrl1);
                }
                if (data.startTimestamp != null) {
                    builder.startTimestamp(data.startTimestamp);
                }
            }
            connectionManager.getRpc().updatePresence(builder.build());
            AvenRPCLogger.info("Published Discord presence: state='" + lastState + "', details='" + data.details + "', stateLine='" + data.state + "'");
        } catch (Throwable t) {
            AvenRPCLogger.warn("Failed to publish Discord presence", t);
        }
    }

    /**
     * Notifies the manager that the game state changed. Causes an immediate presence update.
     *
     * @param state   the new game state
     * @param mcVersion the Minecraft version string, or {@code null}
     */
    public void onStateChanged(GameState state, String mcVersion) {
        if (connectionManager.hasPermanentError()) {
            return;
        }
        boolean changed = state != lastState
                || !java.util.Objects.equals(mcVersion, lastMcVersion);
        lastState = state;
        lastMcVersion = mcVersion;
        if (changed) {
            AvenRPCLogger.info("Game state notification: " + state + ", mcVersion=" + mcVersion);
            if (connectionManager.isConnected()) {
                tick();
            }
        }
    }

    /** Returns the last detected game state. */
    public GameState getLastState() {
        return lastState;
    }

    /**
     * Clears the Discord presence and shuts down the connection. Should be called when Minecraft
     * closes so the presence does not remain visible after the client exits.
     */
    public void shutdown() {
        try {
            if (connectionManager.isConnected()) {
                var builder = DiscordRichPresence.builder().details("").state("");
                connectionManager.getRpc().updatePresence(builder.build());
                AvenRPCLogger.info("Cleared Discord presence on shutdown");
            }
        } catch (Throwable t) {
            AvenRPCLogger.warn("Failed to clear Discord presence on shutdown", t);
        }

        scheduler.shutdownNow();
        try {
            if (!scheduler.awaitTermination(2, TimeUnit.SECONDS)) {
                scheduler.shutdownNow();
            }
        } catch (InterruptedException e) {
            scheduler.shutdownNow();
            Thread.currentThread().interrupt();
        }
        connectionManager.disconnect();
        lastPresence = null;
        AvenRPCLogger.info("Discord RPC manager shut down");
    }
}
