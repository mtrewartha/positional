package io.trewartha.positional.compass

import io.trewartha.positional.core.measurement.Angle
import io.trewartha.positional.core.measurement.degrees

/**
 * Compass heading, with the accuracies of the sensors it was measured with.
 *
 * @throws IllegalArgumentException If [angle] is outside [0, 360) degrees.
 */
public data class Azimuth @Throws(IllegalArgumentException::class) constructor(

    /**
     * Clockwise angle from north, in [0, 360) degrees.
     */
    val angle: Angle,

    /**
     * Accuracy of the accelerometer, or `null` if unavailable.
     */
    val accelerometerAccuracy: Accuracy? = null,

    /**
     * Accuracy of the magnetometer, or `null` if unavailable.
     */
    val magnetometerAccuracy: Accuracy? = null
) {
    init {
        require(angle.inDegrees().magnitude in VALID_RANGE) {
            "$angle is outside of range [0, 360)"
        }
    }

    /**
     * Returns an azimuth whose angle is this azimuth's angle plus [angle], wrapped into [0, 360)
     * degrees.
     *
     * For example, 359° plus 2° is 1°, and 1° plus -2° is 359°. The result has no sensor
     * accuracies.
     *
     * @throws IllegalArgumentException If this azimuth's angle plus [angle] is less than -360°.
     */
    public operator fun plus(angle: Angle): Azimuth {
        val degrees = this.angle.inDegrees().magnitude
        val addendDegrees = angle.inDegrees().magnitude
        // Add and mod 360 to wrap the result sums below 0 and above 360 back into the 0..360 range
        val sumDegrees = (((degrees + addendDegrees) + DEGREES_360) % DEGREES_360).degrees
        return Azimuth(sumDegrees)
    }

    /**
     * Accuracy that a sensor reports for its readings.
     */
    public enum class Accuracy {

        /**
         * Sensor reports no usable accuracy status.
         */
        UNUSABLE,

        /**
         * Sensor reports that its readings are unreliable.
         */
        UNRELIABLE,

        /**
         * Sensor reports low accuracy.
         */
        LOW,

        /**
         * Sensor reports medium accuracy.
         */
        MEDIUM,

        /**
         * Sensor reports high accuracy.
         */
        HIGH
    }
}

private const val DEGREES_0 = 0.0
private const val DEGREES_360 = 360.0
private val VALID_RANGE = DEGREES_0..<DEGREES_360
