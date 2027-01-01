package io.trewartha.positional.location.ui.format

import io.trewartha.positional.core.measurement.Angle
import io.trewartha.positional.core.measurement.Coordinates
import java.util.Locale
import kotlin.math.abs

/**
 * Formats coordinates as degrees and decimal minutes.
 */
public class DegreesDecimalMinutesFormatter(private val locale: Locale) : CoordinatesFormatter {

    override fun formatForDisplay(coordinates: Coordinates?): List<String?> {
        val geodeticCoordinates = coordinates?.asGeodeticCoordinates()
        return listOf(
            geodeticCoordinates?.latitude?.let { FORMAT_DISPLAY.format(it) },
            geodeticCoordinates?.longitude?.let { FORMAT_DISPLAY.format(it) }
        )
    }

    override fun formatForCopy(coordinates: Coordinates): String {
        val geodeticCoordinates = coordinates.asGeodeticCoordinates()
        val latitude = FORMAT_COPY.format(geodeticCoordinates.latitude)
        val longitude = FORMAT_COPY.format(geodeticCoordinates.longitude)
        return "$latitude${locale.coordinateSeparator}$longitude"
    }

    private fun String.format(angle: Angle): String {
        val decimalDegrees = angle.inDegrees().magnitude
        val degrees = decimalDegrees.toInt()
        val minutes = abs(decimalDegrees - degrees) * MINUTES_PER_DEGREE
        return format(locale, degrees, minutes.toFloatRoundedToFiveDecimalPlaces())
    }
}

private const val FORMAT_COPY = "%1d° %2$.3f'"
private const val FORMAT_DISPLAY = "%1\$4d° %2\$06.3f'"
