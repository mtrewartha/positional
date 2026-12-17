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

    override fun getAstronomicalDawn(coordinates: Coordinates, date: LocalDate, timeZone: TimeZone): LocalTime? =
        times[Key(Event.ASTRONOMICAL_DAWN, coordinates, date, timeZone)]

    override fun getAstronomicalDusk(coordinates: Coordinates, date: LocalDate, timeZone: TimeZone): LocalTime? =
        times[Key(Event.ASTRONOMICAL_DUSK, coordinates, date, timeZone)]

    override fun getCivilDawn(coordinates: Coordinates, date: LocalDate, timeZone: TimeZone): LocalTime? =
        times[Key(Event.CIVIL_DAWN, coordinates, date, timeZone)]

    override fun getCivilDusk(coordinates: Coordinates, date: LocalDate, timeZone: TimeZone): LocalTime? =
        times[Key(Event.CIVIL_DUSK, coordinates, date, timeZone)]

    override fun getNauticalDawn(coordinates: Coordinates, date: LocalDate, timeZone: TimeZone): LocalTime? =
        times[Key(Event.NAUTICAL_DAWN, coordinates, date, timeZone)]

    override fun getNauticalDusk(coordinates: Coordinates, date: LocalDate, timeZone: TimeZone): LocalTime? =
        times[Key(Event.NAUTICAL_DUSK, coordinates, date, timeZone)]

    override fun getSunrise(coordinates: Coordinates, date: LocalDate, timeZone: TimeZone): LocalTime? =
        times[Key(Event.SUNRISE, coordinates, date, timeZone)]

    override fun getSunset(coordinates: Coordinates, date: LocalDate, timeZone: TimeZone): LocalTime? =
        times[Key(Event.SUNSET, coordinates, date, timeZone)]

    /**
     * Sets the time of [event] at [coordinates] on [date] in [timeZone] to [time], where `null`
     * means the event doesn't occur.
     */
    public fun setTime(event: Event, coordinates: Coordinates, date: LocalDate, timeZone: TimeZone, time: LocalTime?) {
        times[Key(event, coordinates, date, timeZone)] = time
    }

    /**
     * Solar event that [SolarTimesRepository] gives a time for, in the order the events occur.
     */
    public enum class Event {
        /** [SolarTimesRepository.getAstronomicalDawn] */
        ASTRONOMICAL_DAWN,

        /** [SolarTimesRepository.getNauticalDawn] */
        NAUTICAL_DAWN,

        /** [SolarTimesRepository.getCivilDawn] */
        CIVIL_DAWN,

        /** [SolarTimesRepository.getSunrise] */
        SUNRISE,

        /** [SolarTimesRepository.getSunset] */
        SUNSET,

        /** [SolarTimesRepository.getCivilDusk] */
        CIVIL_DUSK,

        /** [SolarTimesRepository.getNauticalDusk] */
        NAUTICAL_DUSK,

        /** [SolarTimesRepository.getAstronomicalDusk] */
        ASTRONOMICAL_DUSK,
    }

    private data class Key(
        val event: Event,
        val coordinates: Coordinates,
        val date: LocalDate,
        val timeZone: TimeZone,
    )
}
