package io.trewartha.positional.sun

import io.trewartha.positional.core.measurement.Coordinates
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone

/**
 * Provides the times of solar events.
 *
 * Each time is the time of one [SolarEvent] at some coordinates on a date in a time zone, or `null`
 * if the event doesn't occur on that date. The date is the calendar date in the time zone, and each
 * time uses the time zone's UTC offset at the moment of the event. An event belongs to the date on
 * which it occurs in the time zone, even when it occurs on a different date in UTC. A date that the
 * time zone skipped has no events.
 */
public interface SolarTimesRepository {

    /**
     * Returns the time of [event] at [coordinates] on [date] in [timeZone], or `null` if it doesn't
     * occur on that date.
     */
    public fun getTime(event: SolarEvent, coordinates: Coordinates, date: LocalDate, timeZone: TimeZone): LocalTime?
}

/**
 * Returns a new [SolarTimesRepository].
 */
public fun SolarTimesRepository(): SolarTimesRepository = NoaaSolarTimesRepository()
