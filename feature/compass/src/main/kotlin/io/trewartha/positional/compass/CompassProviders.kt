package io.trewartha.positional.compass

import android.app.Application
import android.hardware.Sensor
import android.hardware.SensorManager
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Provides
import io.trewartha.positional.AppScope

/**
 * Provides compass dependencies to [AppScope].
 */
@ContributesTo(AppScope::class)
public interface CompassProviders {

    /**
     * Returns a new [Compass] for the sensors of [sensorManager], or null if the device lacks an
     * accelerometer, magnetometer, or rotation vector sensor.
     */
    @Provides
    public fun compass(sensorManager: SensorManager): Compass? =
        try {
            AospCompass(
                sensorManager,
                requireNotNull(sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)),
                requireNotNull(sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)),
                requireNotNull(sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR))
            )
        } catch (_: IllegalArgumentException) {
            null
        }

    /**
     * Returns the system [SensorManager] of [application].
     */
    @Provides
    public fun sensorManager(application: Application): SensorManager =
        application.getSystemService(SensorManager::class.java)
}
