package com.avenrpc.common;

/**
 * Runtime configuration data model for Aven RPC.
 *
 * <p>This mirrors the {@code avenrpc.json} configuration file structure. Default values are
 * taken from {@link DeveloperConfig}. Instances are created and populated by {@link
 * ConfigManager}.
 */
public class AvenRPCConfig {

    /** Whether Rich Presence is enabled. */
    public boolean enabled = DeveloperConfig.DEFAULT_ENABLED;

    /** Discord Rich Presence button 1 label. */
    public String buttonLabel1 = DeveloperConfig.DEFAULT_BUTTON_LABEL_1;

    /** Discord Rich Presence button 1 URL. */
    public String buttonUrl1 = DeveloperConfig.DEFAULT_BUTTON_URL_1;

    /** Discord Application ID used to identify the application to Discord. */
    public String applicationId = DeveloperConfig.DEFAULT_APPLICATION_ID;

    /** Client name shown in the Rich Presence. */
    public String clientName = DeveloperConfig.CLIENT_NAME;

    /** Image asset configuration. */
    public Images images = new Images();

    /** Main menu presence configuration. */
    public MainMenu mainMenu = new MainMenu();

    /** Singleplayer presence configuration. */
    public Singleplayer singleplayer = new Singleplayer();

    /** Multiplayer presence configuration. */
    public Multiplayer multiplayer = new Multiplayer();

    /** General settings. */
    public Settings settings = new Settings();

    /** Image asset configuration. */
    public static class Images {
        /** Whether to use the same image for both large and small image. */
        public boolean useSameImage = DeveloperConfig.DEFAULT_USE_SAME_IMAGE;
        /** Image key used when {@link #useSameImage} is true. */
        public String image = DeveloperConfig.DEFAULT_IMAGE_KEY;
        /** Large image key (used when {@link #useSameImage} is false). */
        public String largeImage = DeveloperConfig.DEFAULT_IMAGE_KEY;
        /** Small image key (used when {@link #useSameImage} is false). */
        public String smallImage = DeveloperConfig.DEFAULT_IMAGE_KEY;
        /** Hover text for the large image. */
        public String largeText = DeveloperConfig.DEFAULT_LARGE_TEXT;
        /** Hover text for the small image. */
        public String smallText = DeveloperConfig.DEFAULT_SMALL_TEXT;
    }

    /** Main menu presence configuration. */
    public static class MainMenu {
        public String details = DeveloperConfig.DEFAULT_MAIN_MENU_DETAILS;
        public String state = DeveloperConfig.DEFAULT_MAIN_MENU_STATE;
    }

    /** Singleplayer presence configuration. */
    public static class Singleplayer {
        public String details = DeveloperConfig.DEFAULT_SINGLEPLAYER_DETAILS;
        public String state = DeveloperConfig.DEFAULT_SINGLEPLAYER_STATE;
    }

    /** Multiplayer presence configuration. */
    public static class Multiplayer {
        public String details = DeveloperConfig.DEFAULT_MULTIPLAYER_DETAILS;
        public String state = DeveloperConfig.DEFAULT_MULTIPLAYER_STATE;
        /** Whether to display the server address in the presence. */
        public boolean showServerAddress = DeveloperConfig.DEFAULT_SHOW_SERVER_ADDRESS;
        /** Format string for server display; {@code {server}} is replaced with the address. */
        public String serverFormat = DeveloperConfig.DEFAULT_SERVER_FORMAT;
    }

    /** General RPC settings. */
    public static class Settings {
        /** Whether to append the Minecraft version to the presence state. */
        public boolean showMinecraftVersion = DeveloperConfig.DEFAULT_SHOW_MINECRAFT_VERSION;
        /** Whether to include elapsed time in the presence. */
        public boolean showElapsedTime = DeveloperConfig.DEFAULT_SHOW_ELAPSED_TIME;
        /** Presence update interval in seconds. */
        public int updateInterval = DeveloperConfig.DEFAULT_UPDATE_INTERVAL;
        /** Whether to automatically reconnect when Discord becomes available. */
        public boolean autoReconnect = DeveloperConfig.DEFAULT_AUTO_RECONNECT;
    }
}
