package io.trewartha.positional.location.ui.format

import io.trewartha.positional.core.measurement.Angle
import io.trewartha.positional.core.measurement.Coordinates
import java.util.Locale

/**
 * Formats coordinates as decimal degrees.
 */
public class DecimalDegreesFormatter(private val locale: Locale) : CoordinatesFormatter {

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

    private fun String.format(angle: Angle): String = format(locale, angle.inDegrees().magnitude)
}

private const val FORMAT_COPY = "%.5f"
private const val FORMAT_DISPLAY = "%10.5f"
