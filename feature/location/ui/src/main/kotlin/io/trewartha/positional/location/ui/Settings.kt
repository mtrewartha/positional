package io.trewartha.positional.location.ui

import androidx.compose.runtime.Immutable
import io.trewartha.positional.core.measurement.Units
import io.trewartha.positional.settings.CoordinatesFormat
import io.trewartha.positional.settings.LocationAccuracyVisibility

/**
 * User settings that affect how the location is shown.
 *
 * @property coordinatesFormat Format in which coordinates are shown.
 * @property units Units in which distances and speeds are shown.
 * @property accuracyVisibility Whether accuracy information is shown.
 */
@Immutable
public data class Settings(
    val coordinatesFormat: CoordinatesFormat,
    val units: Units,
    val accuracyVisibility: LocationAccuracyVisibility
)
