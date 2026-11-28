package io.trewartha.positional.settings

/**
 * Whether a compass azimuth is relative to true north or magnetic north.
 */
public enum class CompassMode {

    /**
     * Azimuth relative to true (geographic) north.
     */
    TRUE_NORTH,

    /**
     * Azimuth relative to magnetic north.
     */
    MAGNETIC_NORTH
}
