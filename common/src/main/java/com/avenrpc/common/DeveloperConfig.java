package com.avenrpc.common;

/**
 * Centralized developer configuration for Aven RPC.
 *
 * <p>All important developer-defined settings live here so the Discord Application ID,
 * client name, presence texts, image keys, and other RPC-related settings can be changed
 * in one place without editing multiple Java classes.
 *
 * <p>These values are the defaults used when generating the configuration file. The actual
 * runtime configuration is loaded from {@code avenrpc.json} by {@link ConfigManager} and may
 * override these defaults.
 */
public final class DeveloperConfig {

    /** Mod identifier used for Fabric metadata and config file name. */
    public static final String MOD_ID = "avenrpc";

    /** Human-readable mod name. */
    public static final String MOD_NAME = "Aven RPC";

    /** Client name displayed in Rich Presence details by default. */
    public static final String CLIENT_NAME = "Aven Client";

    /** Official Discord Application ID hardcoded for plug-and-play operation. */
    public static final String DEFAULT_APPLICATION_ID = "1584616352294113280";

    /** Default image asset key used for both large and small images in shared-image mode. */
    public static final String DEFAULT_IMAGE_KEY = "aven_logo";

    /** Whether the same image is used for large and small image by default. */
    public static final boolean DEFAULT_USE_SAME_IMAGE = true;

    /** Default hover text for the large image. */
    public static final String DEFAULT_LARGE_TEXT = "Aven Client";

    /** Default hover text for the small image. */
    public static final String DEFAULT_SMALL_TEXT = "Aven Client";

    /** Main menu presence details. */
    public static final String DEFAULT_MAIN_MENU_DETAILS = "Playing Aven Client";
    /** Main menu presence state. */
    public static final String DEFAULT_MAIN_MENU_STATE = "In Main Menu";

    /** Singleplayer presence details. */
    public static final String DEFAULT_SINGLEPLAYER_DETAILS = "Playing Aven Client";
    /** Singleplayer presence state. */
    public static final String DEFAULT_SINGLEPLAYER_STATE = "Playing Singleplayer";

    /** Multiplayer presence details. */
    public static final String DEFAULT_MULTIPLAYER_DETAILS = "Playing Aven Client";
    /** Multiplayer presence state. */
    public static final String DEFAULT_MULTIPLAYER_STATE = "Playing Multiplayer";

    /** Whether to show the server address in multiplayer presence by default. */
    public static final boolean DEFAULT_SHOW_SERVER_ADDRESS = true;

    /** Default server display format. {@code {server}} is replaced with the server address. */
    public static final String DEFAULT_SERVER_FORMAT = "Server: {server}";

    /** Whether to append the Minecraft version to presence by default. */
    public static final boolean DEFAULT_SHOW_MINECRAFT_VERSION = true;

    /** Whether to show elapsed time in presence by default. */
    public static final boolean DEFAULT_SHOW_ELAPSED_TIME = true;

    /** Default presence update interval in seconds. */
    public static final int DEFAULT_UPDATE_INTERVAL = 15;

    /** Whether to automatically reconnect to Discord when it becomes available. */
    public static final boolean DEFAULT_AUTO_RECONNECT = true;

    /** Whether Rich Presence is enabled by default. */
    public static final boolean DEFAULT_ENABLED = true;

    /** Discord Rich Presence button 1 label. */
    public static final String DEFAULT_BUTTON_LABEL_1 = "Closed Alpha";

    /** Discord Rich Presence button 1 URL. */
    public static final String DEFAULT_BUTTON_URL_1 = "https://www.youtube.com/watch?v=QDia3e12czc";

    private DeveloperConfig() {
    }
}
