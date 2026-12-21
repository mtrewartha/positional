package io.trewartha.positional.compass

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorManager
import kotlinx.coroutines.flow.Flow

/**
 * Source of the device's heading relative to north.
 */
public interface Compass {

    /**
     * Device's latest [Azimuth], emitted each time it changes.
     */
    public val azimuth: Flow<Azimuth>
}

/**
 * Returns a new [Compass] that reads the device's sensors through the application context of
 * [context], or `null` if the device lacks an accelerometer, magnetometer, or rotation vector
 * sensor.
 */
public fun Compass(context: Context): Compass? {
    val sensorManager = context.applicationContext.getSystemService(SensorManager::class.java)
    return try {
        AospCompass(
            sensorManager,
            requireNotNull(sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)),
            requireNotNull(sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)),
            requireNotNull(sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)),
        )
    } catch (_: IllegalArgumentException) {
        null
    }
}
