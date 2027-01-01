package io.trewartha.positional.location.ui.format

import io.trewartha.positional.core.measurement.Coordinates
import io.trewartha.positional.core.measurement.Distance
import io.trewartha.positional.core.measurement.UtmCoordinates.Companion.EASTING_NORTHING_LENGTH
import io.trewartha.positional.core.measurement.UtmCoordinates.Companion.EASTING_NORTHING_PAD_CHAR
import java.util.Locale
import kotlin.math.roundToInt

/**
 * Formats coordinates in the Universal Transverse Mercator (UTM) system.
 */
public class UtmFormatter(private val locale: Locale) : CoordinatesFormatter {

    override fun formatForDisplay(coordinates: Coordinates?): List<String?> =
        coordinates?.let {
            it.asUtmCoordinates()?.let { utmCoordinates ->
                val zoneAndHemisphere = "${utmCoordinates.zone}${utmCoordinates.hemisphere}"
                val easting = EASTING_FORMAT
                    .format(locale, utmCoordinates.easting.inRoundedMeters())
                val northing = NORTHING_FORMAT
                    .format(locale, utmCoordinates.northing.inRoundedMeters())
                listOf(zoneAndHemisphere, easting, northing)
            } ?: List(UTM_COORDINATES_SIZE) { "" }
        } ?: List(UTM_COORDINATES_SIZE) { null }

    override fun formatForCopy(coordinates: Coordinates): String =
        formatForDisplay(coordinates).joinToString(" ")
}

private fun Distance.inRoundedMeters(): Int = inMeters().magnitude.roundToInt()

private const val NUMBER_FORMAT = "%1$$EASTING_NORTHING_PAD_CHAR${EASTING_NORTHING_LENGTH}d"
private const val EASTING_FORMAT = "${NUMBER_FORMAT}m E"
private const val NORTHING_FORMAT = "${NUMBER_FORMAT}m N"
private const val UTM_COORDINATES_SIZE = 3
