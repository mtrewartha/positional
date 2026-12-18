package io.trewartha.positional.settings.ui

import androidx.compose.runtime.Immutable
import io.trewartha.positional.core.measurement.Units
import io.trewartha.positional.settings.CompassMode
import io.trewartha.positional.settings.CompassNorthVibration
import io.trewartha.positional.settings.CoordinatesFormat
import io.trewartha.positional.settings.LocationAccuracyVisibility
import io.trewartha.positional.settings.Theme

/**
 * User's settings, each `null` until loaded.
 *
 * @property compassMode North that compass azimuths are relative to.
 * @property compassNorthVibration Vibration when the compass crosses north.
 * @property coordinatesFormat Format in which location coordinates are shown.
 * @property locationAccuracyVisibility Whether the location screen shows accuracies.
 * @property theme App's color theme.
 * @property units Units in which measurements are shown.
 */
@Immutable
public data class SettingsState(
    val compassMode: CompassMode? = null,
    val compassNorthVibration: CompassNorthVibration? = null,
    val coordinatesFormat: CoordinatesFormat? = null,
    val locationAccuracyVisibility: LocationAccuracyVisibility? = null,
    val theme: Theme? = null,
    val units: Units? = null,
)
