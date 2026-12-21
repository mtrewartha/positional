package io.trewartha.positional.location.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import io.trewartha.positional.AppScope
import io.trewartha.positional.core.ui.State
import io.trewartha.positional.core.ui.asStates
import io.trewartha.positional.core.ui.flow.ForViewModel
import io.trewartha.positional.location.Location
import io.trewartha.positional.location.Locator
import io.trewartha.positional.settings.SettingsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

@ContributesIntoMap(AppScope::class)
@ViewModelKey
@Inject
internal class LocationViewModel(
    locator: Locator,
    settingsRepository: SettingsRepository
) : ViewModel() {

    public val location: StateFlow<State<Location, Unit>> = locator.location
        .asStates()
        .stateIn(viewModelScope, SharingStarted.ForViewModel, initialValue = State.Loading)

    public val settings: StateFlow<State<Settings, Unit>> =
        settingsRepository.settings
            .map { Settings(it.coordinatesFormat, it.units, it.locationAccuracyVisibility) }
            .asStates()
            .stateIn(viewModelScope, SharingStarted.ForViewModel, initialValue = State.Loading)
}
