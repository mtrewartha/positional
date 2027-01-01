package io.trewartha.positional.compass

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorManager
import io.kotest.assertions.throwables.shouldNotThrowAny
import io.kotest.assertions.throwables.shouldThrow
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.junit.jupiter.RobolectricExtension
import org.robolectric.shadows.SensorBuilder

@ExtendWith(RobolectricExtension::class)
class CompassTest {

    @Nested
    @DisplayName("creating a compass")
    inner class CreatingACompass {

        @Nested
        @DisplayName("when the device has every required sensor")
        inner class WhenEverySensorIsPresent {

            @Test
            fun `succeeds`() {
                val context = contextWithSensors(
                    Sensor.TYPE_ACCELEROMETER,
                    Sensor.TYPE_MAGNETIC_FIELD,
                    Sensor.TYPE_ROTATION_VECTOR,
                )

                shouldNotThrowAny { Compass(context) }
            }
        }

        @Nested
        @DisplayName("when the device lacks an accelerometer")
        inner class WhenAccelerometerIsMissing {

            @Test
            fun `throws an IllegalStateException`() {
                val context = contextWithSensors(Sensor.TYPE_MAGNETIC_FIELD, Sensor.TYPE_ROTATION_VECTOR)

                shouldThrow<IllegalStateException> { Compass(context) }
            }
        }

        @Nested
        @DisplayName("when the device lacks a magnetometer")
        inner class WhenMagnetometerIsMissing {

            @Test
            fun `throws an IllegalStateException`() {
                val context = contextWithSensors(Sensor.TYPE_ACCELEROMETER, Sensor.TYPE_ROTATION_VECTOR)

                shouldThrow<IllegalStateException> { Compass(context) }
            }
        }

        @Nested
        @DisplayName("when the device lacks a rotation vector sensor")
        inner class WhenRotationVectorSensorIsMissing {

            @Test
            fun `throws an IllegalStateException`() {
                val context = contextWithSensors(Sensor.TYPE_ACCELEROMETER, Sensor.TYPE_MAGNETIC_FIELD)

                shouldThrow<IllegalStateException> { Compass(context) }
            }
        }
    }

    private fun contextWithSensors(vararg sensorTypes: Int): Context {
        val context = RuntimeEnvironment.getApplication()
        val shadowSensorManager = shadowOf(context.getSystemService(SensorManager::class.java))
        sensorTypes.forEach { shadowSensorManager.addSensor(SensorBuilder.newBuilder().setType(it).build()) }
        return context
    }
}
