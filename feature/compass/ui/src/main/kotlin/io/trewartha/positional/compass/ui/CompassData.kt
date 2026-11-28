package io.trewartha.positional.compass.ui

import androidx.compose.runtime.Immutable
import io.trewartha.positional.compass.Azimuth
import io.trewartha.positional.core.measurement.Angle
import io.trewartha.positional.settings.CompassMode
import io.trewartha.positional.settings.CompassNorthVibration

/**
 * Compass reading with the settings that affect how it is shown.
 *
 * @property azimuth Direction the device is facing.
 * @property declination Angle between magnetic and true north, or `null` if unknown.
 * @property mode Whether [azimuth] is relative to true or magnetic north.
 * @property northVibration Length of the vibration when the device faces north.
 */
@Immutable
public data class CompassData(
    val azimuth: Azimuth,
    val declination: Angle?,
    val mode: CompassMode,
    val northVibration: CompassNorthVibration
)
