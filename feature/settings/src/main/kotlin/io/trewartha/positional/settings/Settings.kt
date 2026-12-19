package io.trewartha.positional.settings

import io.trewartha.positional.core.measurement.Units

/**
 * User's app settings.
 *
 * @property compassMode North that compass azimuths are relative to.
 * @property compassNorthVibration Vibration when the compass crosses north.
 * @property coordinatesFormat Format in which location coordinates are shown.
 * @property locationAccuracyVisibility Whether the location screen shows accuracies.
 * @property theme App's color theme.
 * @property units Units in which measurements are shown.
 */
public data class Settings(
    val compassMode: CompassMode,
    val compassNorthVibration: CompassNorthVibration,
    val coordinatesFormat: CoordinatesFormat,
    val locationAccuracyVisibility: LocationAccuracyVisibility,
    val theme: Theme,
    val units: Units,
)
