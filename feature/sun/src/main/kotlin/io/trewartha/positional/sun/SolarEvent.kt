package io.trewartha.positional.sun

/**
 * Solar event that [SolarTimesRepository] gives a time for, in the order the events occur.
 */
public enum class SolarEvent {
    /**
     * The center of the sun rises to 18° below the horizon.
     */
    ASTRONOMICAL_DAWN,

    /**
     * The center of the sun rises to 12° below the horizon.
     */
    NAUTICAL_DAWN,

    /**
     * The center of the sun rises to 6° below the horizon.
     */
    CIVIL_DAWN,

    /**
     * The upper edge of the sun rises above the horizon, allowing for atmospheric refraction.
     */
    SUNRISE,

    /**
     * The upper edge of the sun sets below the horizon, allowing for atmospheric refraction.
     */
    SUNSET,

    /**
     * The center of the sun sets to 6° below the horizon.
     */
    CIVIL_DUSK,

    /**
     * The center of the sun sets to 12° below the horizon.
     */
    NAUTICAL_DUSK,

    /**
     * The center of the sun sets to 18° below the horizon.
     */
    ASTRONOMICAL_DUSK,
}
