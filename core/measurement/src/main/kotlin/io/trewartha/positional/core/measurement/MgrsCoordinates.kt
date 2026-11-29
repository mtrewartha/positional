package io.trewartha.positional.core.measurement

import earth.worldwind.geom.coords.MGRSCoord
import kotlin.math.roundToInt

/**
 * Coordinates in the
 * [Military Grid Reference System](https://en.wikipedia.org/wiki/Military_Grid_Reference_System)
 * (MGRS).
 *
 * @property gridZoneDesignator UTM zone and MGRS latitude band for positions between 80°S and
 * 84°N; otherwise A, B, Y, or Z.
 * @property gridSquareID ID of the 100 km grid square.
 * @property easting Non-negative easting within the 100 km grid square.
 * @property northing Non-negative northing within the 100 km grid square.
 * @throws IllegalArgumentException If the values don't form valid MGRS coordinates.
 */
public data class MgrsCoordinates(
    val gridZoneDesignator: String,
    val gridSquareID: String,
    val easting: Distance,
    val northing: Distance
) : Coordinates {

    private val worldWindMgrsCoordinates = try {
        require(!easting.isNegative) { "Easting must not be negative but was $easting" }
        require(!northing.isNegative) { "Northing must not be negative but was $northing" }
        val easting = easting.inRoundedAndPaddedMeters()
        val northing = northing.inRoundedAndPaddedMeters()
        MGRSCoord.fromString("$gridZoneDesignator $gridSquareID $easting $northing")
    } catch (exception: IllegalArgumentException) {
        throw IllegalArgumentException("Invalid MGRS coordinates: $this", exception)
    }

    override fun asGeodeticCoordinates(): GeodeticCoordinates =
        with(worldWindMgrsCoordinates) {
            GeodeticCoordinates(latitude.asAngle(), longitude.asAngle())
        }

    override fun asMgrsCoordinates(): MgrsCoordinates = this

    override fun asUtmCoordinates(): UtmCoordinates? = asGeodeticCoordinates().asUtmCoordinates()

    override fun toString(): String {
        val easting = easting.inRoundedAndPaddedMeters()
        val northing = northing.inRoundedAndPaddedMeters()
        return "$gridZoneDesignator$gridSquareID$easting$northing"
    }

    /**
     * Constants for the printed form of MGRS coordinates.
     */
    public companion object {

        /**
         * Number of digits in a printed easting or northing.
         */
        public const val EASTING_NORTHING_LENGTH: Int = 5

        /**
         * Character that left-pads a printed easting or northing.
         */
        public const val EASTING_NORTHING_PAD_CHAR: Char = '0'
    }
}

private fun Distance.inRoundedAndPaddedMeters(): String =
    inMeters().magnitude.roundToInt().toString().padStart(
        MgrsCoordinates.EASTING_NORTHING_LENGTH,
        MgrsCoordinates.EASTING_NORTHING_PAD_CHAR
    )
