package io.trewartha.positional.compass

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorManager
import io.kotest.assertions.throwables.shouldNotThrowAny
import io.kotest.assertions.throwables.shouldThrow
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.shadows.SensorBuilder

@RunWith(RobolectricTestRunner::class)
class CompassTest {

    @Test
    fun `Creating a compass when the device has every required sensor succeeds`() {
        val context = contextWithSensors(
            Sensor.TYPE_ACCELEROMETER,
            Sensor.TYPE_MAGNETIC_FIELD,
            Sensor.TYPE_ROTATION_VECTOR,
        )

        shouldNotThrowAny { Compass(context) }
    }

    @Test
    fun `Creating a compass when the device lacks an accelerometer throws an IllegalStateException`() {
        val context = contextWithSensors(Sensor.TYPE_MAGNETIC_FIELD, Sensor.TYPE_ROTATION_VECTOR)

        shouldThrow<IllegalStateException> { Compass(context) }
    }

    @Test
    fun `Creating a compass when the device lacks a magnetometer throws an IllegalStateException`() {
        val context = contextWithSensors(Sensor.TYPE_ACCELEROMETER, Sensor.TYPE_ROTATION_VECTOR)

        shouldThrow<IllegalStateException> { Compass(context) }
    }

    @Test
    fun `Creating a compass when the device lacks a rotation vector sensor throws an IllegalStateException`() {
        val context = contextWithSensors(Sensor.TYPE_ACCELEROMETER, Sensor.TYPE_MAGNETIC_FIELD)

        shouldThrow<IllegalStateException> { Compass(context) }
    }

    private fun contextWithSensors(vararg sensorTypes: Int): Context {
        val context = RuntimeEnvironment.getApplication()
        val shadowSensorManager = shadowOf(context.getSystemService(SensorManager::class.java))
        sensorTypes.forEach { shadowSensorManager.addSensor(SensorBuilder.newBuilder().setType(it).build()) }
        return context
    }
}
