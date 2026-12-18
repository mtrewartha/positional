package io.trewartha.positional.settings.ui

import io.trewartha.positional.core.measurement.Units
import io.trewartha.positional.settings.CompassMode
import io.trewartha.positional.settings.CompassNorthVibration
import io.trewartha.positional.settings.CoordinatesFormat
import io.trewartha.positional.settings.LocationAccuracyVisibility
import io.trewartha.positional.settings.Theme

internal sealed interface SettingsAction {
    data class SetCompassMode(val compassMode: CompassMode) : SettingsAction
    data class SetCompassNorthVibration(val compassNorthVibration: CompassNorthVibration) : SettingsAction
    data class SetCoordinatesFormat(val coordinatesFormat: CoordinatesFormat) : SettingsAction
    data class SetLocationAccuracyVisibility(val visibility: LocationAccuracyVisibility) : SettingsAction
    data class SetTheme(val theme: Theme) : SettingsAction
    data class SetUnits(val units: Units) : SettingsAction
}
