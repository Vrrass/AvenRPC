package com.avenrpc.common;

/**
 * Builds {@link PresenceData} from the configuration and the current Minecraft game state.
 *
 * <p>This class is independent of Minecraft APIs. It only depends on the common configuration
 * and data types, which keeps the Discord presence logic testable and shared across versions.
 */
public class PresenceManager {

    private final ConfigManager configManager;

    public PresenceManager(ConfigManager configManager) {
        this.configManager = configManager;
    }

    /**
     * Builds the presence data for the given game state.
     *
     * @param state        the current game state
     * @param startTimeMs  the time the current session started (epoch milliseconds)
     * @param mcVersion    the Minecraft version string, or {@code null}
     * @return the presence data to publish
     */
    public PresenceData buildPresence(GameState state, long startTimeMs, String mcVersion) {
        AvenRPCConfig config = configManager.getConfig();
        PresenceData data = new PresenceData();

        if (!config.enabled) {
            return data.clear();
        }

        data.startTimestamp = config.settings.showElapsedTime ? startTimeMs / 1000L : null;

        switch (state) {
            case MAIN_MENU:
                buildMainMenu(data, config);
                break;
            case CONNECTING:
                buildConnecting(data, config);
                break;
            case SINGLEPLAYER:
                buildSingleplayer(data, config);
                break;
            case MULTIPLAYER:
                buildMultiplayer(data, config);
                break;
            case DISCONNECTING:
                buildDisconnecting(data, config);
                break;
            case UNKNOWN:
            default:
                return data.clear();
        }

        applyImages(data, config);
        if (config.settings.showMinecraftVersion && mcVersion != null && !mcVersion.isEmpty()) {
            data.state = data.state == null ? "Minecraft " + mcVersion : data.state + " | Minecraft " + mcVersion;
        }

        applyButtons(data, config);
        return data;
    }

    private void buildMainMenu(PresenceData data, AvenRPCConfig config) {
        data.details = config.clientName + " - " + config.mainMenu.details;
        data.state = config.mainMenu.state;
    }

    private void buildConnecting(PresenceData data, AvenRPCConfig config) {
        data.details = config.clientName + " - " + config.mainMenu.details;
        data.state = "Connecting to server...";
    }

    private void buildSingleplayer(PresenceData data, AvenRPCConfig config) {
        data.details = config.clientName + " - " + config.singleplayer.details;
        data.state = config.singleplayer.state;
    }

    private void buildMultiplayer(PresenceData data, AvenRPCConfig config) {
        data.details = config.clientName + " - " + config.multiplayer.details;
        data.state = config.multiplayer.state;
    }

    private void buildDisconnecting(PresenceData data, AvenRPCConfig config) {
        data.details = config.clientName + " - " + config.mainMenu.details;
        data.state = "Disconnecting from server...";
    }

    private void applyImages(PresenceData data, AvenRPCConfig config) {
        if (config.images.useSameImage) {
            String key = config.images.image != null ? config.images.image : DeveloperConfig.DEFAULT_IMAGE_KEY;
            data.largeImageKey = key;
            data.smallImageKey = key;
            data.largeImageText = config.images.largeText;
            data.smallImageText = config.images.smallText;
        } else {
            data.largeImageKey = config.images.largeImage != null ? config.images.largeImage : DeveloperConfig.DEFAULT_IMAGE_KEY;
            data.smallImageKey = config.images.smallImage != null ? config.images.smallImage : DeveloperConfig.DEFAULT_IMAGE_KEY;
            data.largeImageText = config.images.largeText;
            data.smallImageText = config.images.smallText;
        }
    }

    private void applyButtons(PresenceData data, AvenRPCConfig config) {
        data.buttonLabel1 = config.buttonLabel1;
        data.buttonUrl1 = config.buttonUrl1;
    }

    public AvenRPCConfig getConfig() {
        return configManager.getConfig();
    }
}
