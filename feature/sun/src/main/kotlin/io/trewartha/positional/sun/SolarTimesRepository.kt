package io.trewartha.positional.sun

import io.trewartha.positional.core.measurement.Coordinates
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone

/**
 * Provides the times of solar events.
 *
 * Each function returns the time of one solar event at some coordinates on a date in a time zone,
 * or `null` if the event doesn't occur on that date. The date is the calendar date in the time
 * zone, and each time uses the time zone's UTC offset at the moment of the event. An event belongs
 * to the date on which it occurs in the time zone, even when it occurs on a different date in UTC.
 * A date that the time zone skipped has no events.
 */
public interface SolarTimesRepository {

    /**
     * Returns the time at which the center of the sun rises to 18° below the horizon at
     * [coordinates] on [date] in [timeZone], or `null` if it doesn't on that date.
     */
    public fun getAstronomicalDawn(coordinates: Coordinates, date: LocalDate, timeZone: TimeZone): LocalTime?

    /**
     * Returns the time at which the center of the sun sets to 18° below the horizon at
     * [coordinates] on [date] in [timeZone], or `null` if it doesn't on that date.
     */
    public fun getAstronomicalDusk(coordinates: Coordinates, date: LocalDate, timeZone: TimeZone): LocalTime?

    /**
     * Returns the time at which the center of the sun rises to 6° below the horizon at
     * [coordinates] on [date] in [timeZone], or `null` if it doesn't on that date.
     */
    public fun getCivilDawn(coordinates: Coordinates, date: LocalDate, timeZone: TimeZone): LocalTime?

    /**
     * Returns the time at which the center of the sun sets to 6° below the horizon at
     * [coordinates] on [date] in [timeZone], or `null` if it doesn't on that date.
     */
    public fun getCivilDusk(coordinates: Coordinates, date: LocalDate, timeZone: TimeZone): LocalTime?

    /**
     * Returns the time at which the center of the sun rises to 12° below the horizon at
     * [coordinates] on [date] in [timeZone], or `null` if it doesn't on that date.
     */
    public fun getNauticalDawn(coordinates: Coordinates, date: LocalDate, timeZone: TimeZone): LocalTime?

    /**
     * Returns the time at which the center of the sun sets to 12° below the horizon at
     * [coordinates] on [date] in [timeZone], or `null` if it doesn't on that date.
     */
    public fun getNauticalDusk(coordinates: Coordinates, date: LocalDate, timeZone: TimeZone): LocalTime?

    /**
     * Returns the time at which the upper edge of the sun rises above the horizon at [coordinates]
     * on [date] in [timeZone], allowing for atmospheric refraction, or `null` if it doesn't on that
     * date.
     */
    public fun getSunrise(coordinates: Coordinates, date: LocalDate, timeZone: TimeZone): LocalTime?

    /**
     * Returns the time at which the upper edge of the sun sets below the horizon at [coordinates]
     * on [date] in [timeZone], allowing for atmospheric refraction, or `null` if it doesn't on that
     * date.
     */
    public fun getSunset(coordinates: Coordinates, date: LocalDate, timeZone: TimeZone): LocalTime?
}
