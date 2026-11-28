package io.trewartha.positional.settings

/**
 * Format in which geographic coordinates are shown.
 */
public enum class CoordinatesFormat {

    /**
     * Decimal degrees (DD).
     */
    DD,

    /**
     * Degrees and decimal minutes (DDM).
     */
    DDM,

    /**
     * Degrees, minutes, and seconds (DMS).
     */
    DMS,

    /**
     * Military Grid Reference System (MGRS).
     */
    MGRS,

    /**
     * Universal Transverse Mercator (UTM).
     */
    UTM
}
