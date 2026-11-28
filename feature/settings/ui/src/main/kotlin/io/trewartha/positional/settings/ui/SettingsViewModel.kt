package io.trewartha.positional.settings.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import io.trewartha.positional.AppScope
import io.trewartha.positional.core.measurement.Units
import io.trewartha.positional.core.ui.flow.ForViewModel
import io.trewartha.positional.settings.CompassMode
import io.trewartha.positional.settings.CompassNorthVibration
import io.trewartha.positional.settings.CoordinatesFormat
import io.trewartha.positional.settings.LocationAccuracyVisibility
import io.trewartha.positional.settings.SettingsRepository
import io.trewartha.positional.settings.Theme
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Exposes the user's settings and saves changes to them.
 */
@ContributesIntoMap(AppScope::class)
@ViewModelKey
@Inject
public class SettingsViewModel(
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    /** Current [CompassMode], or `null` until loaded. */
    public val compassMode: StateFlow<CompassMode?> = settingsRepository.compassMode
        .stateIn(viewModelScope, SharingStarted.ForViewModel, initialValue = null)

    /** Current [CompassNorthVibration], or `null` until loaded. */
    public val compassNorthVibration: StateFlow<CompassNorthVibration?> =
        settingsRepository.compassNorthVibration
            .stateIn(viewModelScope, SharingStarted.ForViewModel, initialValue = null)

    /** Current [CoordinatesFormat], or `null` until loaded. */
    public val coordinatesFormat: StateFlow<CoordinatesFormat?> =
        settingsRepository.coordinatesFormat
            .stateIn(viewModelScope, SharingStarted.ForViewModel, initialValue = null)

    /** Current [LocationAccuracyVisibility], or `null` until loaded. */
    public val locationAccuracyVisibility: StateFlow<LocationAccuracyVisibility?> =
        settingsRepository.locationAccuracyVisibility
            .stateIn(viewModelScope, SharingStarted.ForViewModel, initialValue = null)

    /** Current [Theme], or `null` until loaded. */
    public val theme: StateFlow<Theme?> = settingsRepository.theme
        .stateIn(viewModelScope, SharingStarted.ForViewModel, initialValue = null)

    /** Current [Units], or `null` until loaded. */
    public val units: StateFlow<Units?> = settingsRepository.units
        .stateIn(viewModelScope, SharingStarted.ForViewModel, initialValue = null)

    /**
     * Saves [compassMode] as the compass mode.
     */
    public fun onCompassModeChange(compassMode: CompassMode) {
        viewModelScope.launch { settingsRepository.setCompassMode(compassMode) }
    }

    /**
     * Saves [compassNorthVibration] as the vibration when the compass crosses north.
     */
    public fun onCompassNorthVibrationChange(compassNorthVibration: CompassNorthVibration) {
        viewModelScope.launch { settingsRepository.setCompassNorthVibration(compassNorthVibration) }
    }

    /**
     * Saves [coordinatesFormat] as the coordinates format.
     */
    public fun onCoordinatesFormatChange(coordinatesFormat: CoordinatesFormat) {
        viewModelScope.launch { settingsRepository.setCoordinatesFormat(coordinatesFormat) }
    }

    /**
     * Saves [visibility] as the location accuracy visibility.
     */
    public fun onLocationAccuracyVisibilityChange(visibility: LocationAccuracyVisibility) {
        viewModelScope.launch { settingsRepository.setLocationAccuracyVisibility(visibility) }
    }

    /**
     * Saves [theme] as the color theme.
     */
    public fun onThemeChange(theme: Theme) {
        viewModelScope.launch { settingsRepository.setTheme(theme) }
    }

    /**
     * Saves [units] as the measurement units.
     */
    public fun onUnitsChange(units: Units) {
        viewModelScope.launch { settingsRepository.setUnits(units) }
    }
}
