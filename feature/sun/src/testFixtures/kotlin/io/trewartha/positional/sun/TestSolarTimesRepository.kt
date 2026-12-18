package io.trewartha.positional.sun

import io.trewartha.positional.core.measurement.Coordinates
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone

/**
 * [SolarTimesRepository] whose times are set by [setTime].
 *
 * Each time is `null` until set for its event, coordinates, date, and time zone.
 */
public class TestSolarTimesRepository : SolarTimesRepository {

    private val times = mutableMapOf<Key, LocalTime?>()

    override fun getTime(event: SolarEvent, coordinates: Coordinates, date: LocalDate, timeZone: TimeZone): LocalTime? =
        times[Key(event, coordinates, date, timeZone)]

    /**
     * Sets the time of [event] at [coordinates] on [date] in [timeZone] to [time], where `null`
     * means the event doesn't occur.
     */
    public fun setTime(
        event: SolarEvent,
        coordinates: Coordinates,
        date: LocalDate,
        timeZone: TimeZone,
        time: LocalTime?
    ) {
        times[Key(event, coordinates, date, timeZone)] = time
    }

    private data class Key(
        val event: SolarEvent,
        val coordinates: Coordinates,
        val date: LocalDate,
        val timeZone: TimeZone,
    )
}
