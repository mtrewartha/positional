package io.trewartha.positional.settings

import io.trewartha.positional.core.measurement.Units
import kotlinx.coroutines.flow.Flow

/**
 * User's app settings.
 */
public interface SettingsRepository {

    /**
     * Emits the [CompassMode] of the compass screen.
     */
    public val compassMode: Flow<CompassMode>

    /**
     * Emits the vibration when the compass crosses north.
     */
    public val compassNorthVibration: Flow<CompassNorthVibration>

    /**
     * Emits the format in which location coordinates are shown.
     */
    public val coordinatesFormat: Flow<CoordinatesFormat>

    /**
     * Emits whether the location screen shows accuracies.
     */
    public val locationAccuracyVisibility: Flow<LocationAccuracyVisibility>

    /**
     * Emits the app's color theme.
     */
    public val theme: Flow<Theme>

    /**
     * Emits the units in which measurements are shown.
     */
    public val units: Flow<Units>

    /**
     * Sets the [CompassMode] of the compass screen to [compassMode].
     */
    public suspend fun setCompassMode(compassMode: CompassMode)

    /**
     * Sets the vibration when the compass crosses north to [compassNorthVibration].
     */
    public suspend fun setCompassNorthVibration(compassNorthVibration: CompassNorthVibration)

    /**
     * Sets the format in which location coordinates are shown to [coordinatesFormat].
     */
    public suspend fun setCoordinatesFormat(coordinatesFormat: CoordinatesFormat)

    /**
     * Sets whether the location screen shows accuracies to [visibility].
     */
    public suspend fun setLocationAccuracyVisibility(visibility: LocationAccuracyVisibility)

    /**
     * Sets the app's color theme to [theme].
     */
    public suspend fun setTheme(theme: Theme)

    /**
     * Sets the units in which measurements are shown to [units].
     */
    public suspend fun setUnits(units: Units)
}
