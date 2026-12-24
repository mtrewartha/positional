package io.trewartha.positional.location.ui.format

import io.trewartha.positional.core.measurement.Coordinates

/**
 * Formats coordinates as text for display, copying, and sharing.
 */
public interface CoordinatesFormatter {

    /**
     * Formats [coordinates] as lines for display to the user.
     *
     * Returns a list of `null`s if [coordinates] is `null`, otherwise a list of non-null lines. The
     * list's length and the meaning of each line depend on the implementation.
     */
    public fun formatForDisplay(coordinates: Coordinates?): List<String?>

    /**
     * Formats [coordinates] as one string for copying or sharing outside the app.
     */
    public fun formatForCopy(coordinates: Coordinates): String
}
