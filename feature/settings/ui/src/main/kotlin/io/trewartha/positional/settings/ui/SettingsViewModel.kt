package io.trewartha.positional.settings.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import io.trewartha.positional.AppScope
import io.trewartha.positional.core.ui.flow.ForViewModel
import io.trewartha.positional.settings.SettingsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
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

    /**
     * User's current settings, starting with every setting unloaded.
     */
    public val state: StateFlow<SettingsState> =
        settingsRepository.settings.map {
            SettingsState(
                compassMode = it.compassMode,
                compassNorthVibration = it.compassNorthVibration,
                coordinatesFormat = it.coordinatesFormat,
                locationAccuracyVisibility = it.locationAccuracyVisibility,
                theme = it.theme,
                units = it.units,
            )
        }.stateIn(viewModelScope, SharingStarted.ForViewModel, initialValue = SettingsState())

    internal fun onAction(action: SettingsAction) {
        viewModelScope.launch {
            when (action) {
                is SettingsAction.SetCompassMode ->
                    settingsRepository.setCompassMode(action.compassMode)
                is SettingsAction.SetCompassNorthVibration ->
                    settingsRepository.setCompassNorthVibration(action.compassNorthVibration)
                is SettingsAction.SetCoordinatesFormat ->
                    settingsRepository.setCoordinatesFormat(action.coordinatesFormat)
                is SettingsAction.SetLocationAccuracyVisibility ->
                    settingsRepository.setLocationAccuracyVisibility(action.visibility)
                is SettingsAction.SetTheme ->
                    settingsRepository.setTheme(action.theme)
                is SettingsAction.SetUnits ->
                    settingsRepository.setUnits(action.units)
            }
        }
    }
}
