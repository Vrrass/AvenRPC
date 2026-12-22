package com.avenrpc.common;

/**
 * The data to publish as Discord Rich Presence.
 *
 * <p>If {@link #clear} is {@code true}, any existing presence should be cleared rather than
 * updated. Only the three main game states are represented; no dimension, biome, coordinate,
 * health, inventory or statistics information is included.
 */
public class PresenceData {

    /** Whether to clear the current Discord presence. */
    public boolean clear;

    /** The first line of the presence (details). */
    public String details;
    /** The second line of the presence (state). */
    public String state;

    /** Large image asset key. */
    public String largeImageKey;
    /** Hover text for the large image. */
    public String largeImageText;
    /** Small image asset key. */
    public String smallImageKey;
    /** Hover text for the small image. */
    public String smallImageText;

    /** Unix epoch seconds when the current session started, or {@code null}. */
    public Long startTimestamp;

    /** Button 1 label, or {@code null} if no button should be shown. */
    public String buttonLabel1;
    /** Button 1 URL, or {@code null} if no button should be shown. */
    public String buttonUrl1;

    public PresenceData() {
    }

    public PresenceData clear() {
        this.clear = true;
        return this;
    }

    public boolean isClear() {
        return clear;
    }
}
