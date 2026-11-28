package io.trewartha.positional.compass.ui

import androidx.compose.runtime.Immutable

/**
 * Reason the compass can't show a reading.
 */
@Immutable
public sealed interface CompassError {

    /**
     * Device lacks the sensors that a compass reading needs.
     */
    @Immutable
    public data object SensorsMissing : CompassError
}
