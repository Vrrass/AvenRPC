package com.avenrpc.common;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonSyntaxException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;

/**
 * Loads, validates, saves and reloads the Aven RPC configuration.
 *
 * <p>The configuration file {@code avenrpc.json} is located in the Minecraft config directory.
 * It is automatically generated with default values on first launch. Missing or corrupted
 * configuration is handled gracefully by falling back to defaults.
 */
public class ConfigManager {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final String FILE_NAME = "avenrpc.json";

    private final Path configFile;
    private AvenRPCConfig config;
    private ReloadListener reloadListener;

    public ConfigManager(Path configDirectory) {
        this.configFile = configDirectory.resolve(FILE_NAME);
    }

    /** Set a listener notified whenever the configuration is (re)loaded. */
    public void setReloadListener(ReloadListener listener) {
        this.reloadListener = listener;
    }

    /** Returns the current configuration, loading defaults if not yet loaded. */
    public AvenRPCConfig getConfig() {
        if (config == null) {
            load();
        }
        return config;
    }

    /**
     * Loads the configuration from disk. If the file is missing, invalid or cannot be read,
     * default values are used and the file is written out.
     */
    public synchronized void load() {
        AvenRPCConfig loaded = readConfig();
        if (loaded == null) {
            loaded = new AvenRPCConfig();
        }
        validateAndSanitize(loaded);
        this.config = loaded;
        if (reloadListener != null) {
            reloadListener.onReload(config);
        }
    }

    /** Reloads the configuration from disk. Safe to call at runtime without restarting. */
    public synchronized void reload() {
        load();
    }

    /** Saves the current configuration to disk. */
    public synchronized void save() {
        AvenRPCConfig current = config != null ? config : new AvenRPCConfig();
        try {
            Files.createDirectories(configFile.getParent());
            String json = GSON.toJson(current);
            Files.writeString(configFile, json, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        } catch (IOException e) {
            AvenRPCLogger.warn("Failed to save Aven RPC configuration to " + configFile, e);
        }
    }

    /** Returns the configuration file path. */
    public Path getConfigFile() {
        return configFile;
    }

    private AvenRPCConfig readConfig() {
        try {
            if (!Files.isReadable(configFile)) {
                return null;
            }
            String json = Files.readString(configFile);
            if (json == null || json.trim().isEmpty()) {
                return null;
            }
            return GSON.fromJson(json, AvenRPCConfig.class);
        } catch (JsonSyntaxException e) {
            AvenRPCLogger.warn("Aven RPC configuration is corrupted, using defaults", e);
            return null;
        } catch (IOException e) {
            AvenRPCLogger.warn("Failed to read Aven RPC configuration", e);
            return null;
        }
    }

    private void validateAndSanitize(AvenRPCConfig cfg) {
        if (cfg == null) {
            cfg = new AvenRPCConfig();
        }
        if (cfg.applicationId == null || cfg.applicationId.trim().isEmpty()) {
            cfg.applicationId = DeveloperConfig.DEFAULT_APPLICATION_ID;
        }
        if (cfg.clientName == null || cfg.clientName.trim().isEmpty()) {
            cfg.clientName = DeveloperConfig.CLIENT_NAME;
        }
        if (cfg.images.largeText == null || cfg.images.largeText.trim().isEmpty()) {
            cfg.images.largeText = DeveloperConfig.DEFAULT_LARGE_TEXT;
        }
        if (cfg.images.smallText == null || cfg.images.smallText.trim().isEmpty()) {
            cfg.images.smallText = DeveloperConfig.DEFAULT_SMALL_TEXT;
        }
        if (cfg.images.image == null || cfg.images.image.trim().isEmpty()) {
            cfg.images.image = DeveloperConfig.DEFAULT_IMAGE_KEY;
        }
        if (cfg.images.largeImage == null || cfg.images.largeImage.trim().isEmpty()) {
            cfg.images.largeImage = DeveloperConfig.DEFAULT_IMAGE_KEY;
        }
        if (cfg.images.smallImage == null || cfg.images.smallImage.trim().isEmpty()) {
            cfg.images.smallImage = DeveloperConfig.DEFAULT_IMAGE_KEY;
        }
        if (cfg.mainMenu.details == null) {
            cfg.mainMenu.details = DeveloperConfig.DEFAULT_MAIN_MENU_DETAILS;
        }
        if (cfg.mainMenu.state == null) {
            cfg.mainMenu.state = DeveloperConfig.DEFAULT_MAIN_MENU_STATE;
        }
        if (cfg.singleplayer.details == null) {
            cfg.singleplayer.details = DeveloperConfig.DEFAULT_SINGLEPLAYER_DETAILS;
        }
        if (cfg.singleplayer.state == null) {
            cfg.singleplayer.state = DeveloperConfig.DEFAULT_SINGLEPLAYER_STATE;
        }
        if (cfg.multiplayer.details == null) {
            cfg.multiplayer.details = DeveloperConfig.DEFAULT_MULTIPLAYER_DETAILS;
        }
        if (cfg.multiplayer.state == null) {
            cfg.multiplayer.state = DeveloperConfig.DEFAULT_MULTIPLAYER_STATE;
        }
        if (cfg.multiplayer.serverFormat == null || cfg.multiplayer.serverFormat.trim().isEmpty()) {
            cfg.multiplayer.serverFormat = DeveloperConfig.DEFAULT_SERVER_FORMAT;
        }
        if (cfg.settings.updateInterval <= 0) {
            cfg.settings.updateInterval = DeveloperConfig.DEFAULT_UPDATE_INTERVAL;
        }
    }

    /** Listener notified when the configuration is reloaded. */
    @FunctionalInterface
    public interface ReloadListener {
        void onReload(AvenRPCConfig config);
    }
}
