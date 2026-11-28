package io.trewartha.positional.core.measurement

import earth.worldwind.geom.coords.UTMCoord
import kotlin.math.roundToInt

/**
 * Coordinates in the
 * [Universal Transverse Mercator](https://en.wikipedia.org/wiki/Universal_Transverse_Mercator_coordinate_system)
 * (UTM) projection.
 *
 * @property zone UTM zone of the position.
 * @property hemisphere Hemisphere of the position.
 * @property easting Non-negative easting within [zone].
 * @property northing Non-negative northing within [zone].
 * @throws IllegalArgumentException If the values don't form valid UTM coordinates.
 */
public data class UtmCoordinates(
    val zone: Int,
    val hemisphere: Hemisphere,
    val easting: Distance,
    val northing: Distance
) : Coordinates {

    private val worldWindUtmCoordinates = try {
        val hemisphere = when (hemisphere) {
            Hemisphere.NORTH -> earth.worldwind.geom.coords.Hemisphere.N
            Hemisphere.SOUTH -> earth.worldwind.geom.coords.Hemisphere.S
        }
        require(!easting.isNegative) { "Easting must not be negative but was $easting" }
        require(!northing.isNegative) { "Northing must not be negative but was $northing" }
        val easting = easting.inMeters().magnitude
        val northing = northing.inMeters().magnitude
        UTMCoord.fromUTM(zone, hemisphere, easting, northing)
    } catch (exception: IllegalArgumentException) {
        throw IllegalArgumentException("Invalid UTM coordinates: $this", exception)
    }

    override fun asGeodeticCoordinates(): GeodeticCoordinates =
        try {
            GeodeticCoordinates(
                worldWindUtmCoordinates.latitude.asAngle(),
                worldWindUtmCoordinates.longitude.asAngle()
            )
        } catch (_: IllegalArgumentException) {
            throw IllegalArgumentException("Invalid UTM coordinates")
        }

    override fun asMgrsCoordinates(): MgrsCoordinates = asGeodeticCoordinates().asMgrsCoordinates()

    override fun asUtmCoordinates(): UtmCoordinates? = this

    override fun toString(): String {
        val easting = easting.inRoundedAndPaddedMeters()
        val northing = northing.inRoundedAndPaddedMeters()
        return "$zone$hemisphere ${easting}m E ${northing}m N"
    }

    /**
     * Constants for the printed form of UTM coordinates.
     */
    public companion object {

        /**
         * Number of digits in a printed easting or northing.
         */
        public const val EASTING_NORTHING_LENGTH: Int = 7

        /**
         * Character that left-pads a printed easting or northing.
         */
        public const val EASTING_NORTHING_PAD_CHAR: Char = '0'
    }
}

private fun Distance.inRoundedAndPaddedMeters(): String =
    inMeters().magnitude.roundToInt().toString()
        .padStart(UtmCoordinates.EASTING_NORTHING_LENGTH, UtmCoordinates.EASTING_NORTHING_PAD_CHAR)
