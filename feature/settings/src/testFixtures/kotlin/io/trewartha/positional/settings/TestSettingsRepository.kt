package io.trewartha.positional.settings

import io.trewartha.positional.core.measurement.Units
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

/**
 * In-memory [SettingsRepository] for tests.
 *
 * Its settings start as the given initial settings, which by default are those of a user who hasn't
 * set any.
 */
public class TestSettingsRepository(
    initialSettings: Settings = Settings(
        compassMode = CompassMode.TRUE_NORTH,
        compassNorthVibration = CompassNorthVibration.MEDIUM,
        coordinatesFormat = CoordinatesFormat.DD,
        locationAccuracyVisibility = LocationAccuracyVisibility.SHOW,
        theme = Theme.DEVICE,
        units = Units.IMPERIAL,
    )
) : SettingsRepository {

    override val settings: Flow<Settings>
        get() = _settings
    private val _settings = MutableStateFlow(initialSettings)

    override suspend fun setCompassMode(compassMode: CompassMode) {
        _settings.update { it.copy(compassMode = compassMode) }
    }

    override suspend fun setCompassNorthVibration(compassNorthVibration: CompassNorthVibration) {
        _settings.update { it.copy(compassNorthVibration = compassNorthVibration) }
    }

    override suspend fun setCoordinatesFormat(coordinatesFormat: CoordinatesFormat) {
        _settings.update { it.copy(coordinatesFormat = coordinatesFormat) }
    }

    override suspend fun setLocationAccuracyVisibility(visibility: LocationAccuracyVisibility) {
        _settings.update { it.copy(locationAccuracyVisibility = visibility) }
    }

    override suspend fun setTheme(theme: Theme) {
        _settings.update { it.copy(theme = theme) }
    }

    override suspend fun setUnits(units: Units) {
        _settings.update { it.copy(units = units) }
    }
}
