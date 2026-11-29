package io.trewartha.positional.settings

import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

/**
 * Length of the device vibration when the compass crosses north.
 */
public enum class CompassNorthVibration {

    /**
     * No vibration.
     */
    NONE {
        override val duration = Duration.ZERO
    },

    /**
     * Shortest vibration.
     */
    SHORT {
        override val duration = 10.milliseconds
    },

    /**
     * Vibration longer than [SHORT] and shorter than [LONG].
     */
    MEDIUM {
        override val duration = 50.milliseconds
    },

    /**
     * Longest vibration.
     */
    LONG {
        override val duration = 100.milliseconds
    };

    /**
     * Duration of the vibration, or [Duration.ZERO] for none.
     */
    public abstract val duration: Duration
}
