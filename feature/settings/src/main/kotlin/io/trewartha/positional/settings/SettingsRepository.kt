package io.trewartha.positional.settings

import android.content.Context
import io.trewartha.positional.core.measurement.Units
import kotlinx.coroutines.flow.Flow

/**
 * Repository of the user's app settings.
 */
public interface SettingsRepository {

    /**
     * Current settings, followed by the new settings after each change.
     *
     * A setting that the user hasn't set has its default value.
     */
    public val settings: Flow<Settings>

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

/**
 * Returns a new [SettingsRepository] that saves settings on the device, using the application
 * context of [context]. Every instance reads and writes the same settings.
 */
public fun SettingsRepository(context: Context): SettingsRepository =
    DataStoreSettingsRepository(context.applicationContext.settingsDataStore)
