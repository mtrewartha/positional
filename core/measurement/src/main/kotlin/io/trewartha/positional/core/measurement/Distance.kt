package io.trewartha.positional.core.measurement

/**
 * Length between two points, in a given [unit].
 *
 * @property magnitude Numeric value of the distance in [unit]. Always finite, and may be negative.
 * @property unit Unit of [magnitude].
 * @throws IllegalArgumentException If [magnitude] isn't finite.
 */
public data class Distance(val magnitude: Double, val unit: Unit) {

    init {
        require(magnitude.isFinite()) { "Distance magnitude must be finite, but was $magnitude" }
    }

    /**
     * Whether [magnitude] is less than zero.
     */
    val isNegative: Boolean get() = magnitude < 0.0

    /**
     * Whether [magnitude] is greater than zero.
     */
    val isPositive: Boolean get() = magnitude > 0.0

    /**
     * Returns this distance in meters.
     */
    public fun inMeters(): Distance = when (unit) {
        Unit.FEET -> Distance(magnitude * M_PER_FT, Unit.METERS)
        Unit.METERS -> this
    }

    /**
     * Returns this distance in feet.
     */
    public fun inFeet(): Distance = when (unit) {
        Unit.FEET -> this
        Unit.METERS -> Distance(magnitude * FT_PER_M, Unit.FEET)
    }

    /**
     * Unit in which a [Distance] is measured.
     */
    public enum class Unit {

        /**
         * Foot (ft), equal to 0.3048 meters.
         */
        FEET,

        /**
         * Meter (m), the SI unit of length.
         */
        METERS
    }
}

/**
 * [Distance] of this many feet.
 */
public val Number.feet: Distance get() = Distance(toDouble(), Distance.Unit.FEET)

/**
 * [Distance] of this many meters.
 */
public val Number.meters: Distance get() = Distance(toDouble(), Distance.Unit.METERS)

private const val FT_PER_M = 3.28084
private const val M_PER_FT = 0.3048
