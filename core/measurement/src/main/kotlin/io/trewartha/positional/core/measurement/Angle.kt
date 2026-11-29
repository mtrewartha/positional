package io.trewartha.positional.core.measurement

/**
 * Measure of rotation between two intersecting lines, in a given [unit].
 *
 * @property magnitude Numeric value of the angle in [unit]. Always finite.
 * @property unit Unit of [magnitude].
 * @throws IllegalArgumentException If [magnitude] isn't finite.
 */
public data class Angle(val magnitude: Double, val unit: Unit) {

    init {
        require(magnitude.isFinite()) { "Angle magnitude must be finite, but was $magnitude" }
    }

    /**
     * Returns this angle in degrees.
     */
    public fun inDegrees(): Angle = this

    /**
     * Returns the sum of this angle and [other], in degrees.
     */
    public operator fun plus(other: Angle): Angle =
        (magnitude + other.inDegrees().magnitude).degrees

    override fun toString(): String = when (unit) {
        Unit.DEGREES -> FORMAT_DEGREES.format(magnitude)
    }

    /**
     * Unit in which an [Angle] is measured.
     */
    public enum class Unit {

        /**
         * Degrees (°), 1/360 of a full turn.
         */
        DEGREES {
            override val format = FORMAT_DEGREES
        };

        /**
         * Java format string that renders a magnitude in this unit, with its symbol.
         */
        public abstract val format: String
    }
}

/**
 * [Angle] of this many degrees.
 */
public inline val Number.degrees: Angle get() = Angle(toDouble(), Angle.Unit.DEGREES)

private const val FORMAT_DEGREES = "%,f°"
