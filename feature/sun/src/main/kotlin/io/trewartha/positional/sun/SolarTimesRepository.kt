package io.trewartha.positional.sun

import io.trewartha.positional.core.measurement.Coordinates
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime

/**
 * Solar times at a given place on a given date.
 */
public interface SolarTimesRepository {

    /**
     * Returns the time of astronomical dawn at [coordinates] on [date], in the device's time zone,
     * or `null` if there is none.
     */
    public fun getAstronomicalDawn(coordinates: Coordinates, date: LocalDate): LocalTime?

    /**
     * Returns the time of astronomical dusk at [coordinates] on [date], in the device's time zone,
     * or `null` if there is none.
     */
    public fun getAstronomicalDusk(coordinates: Coordinates, date: LocalDate): LocalTime?

    /**
     * Returns the time of civil dawn at [coordinates] on [date], in the device's time zone,
     * or `null` if there is none.
     */
    public fun getCivilDawn(coordinates: Coordinates, date: LocalDate): LocalTime?

    /**
     * Returns the time of civil dusk at [coordinates] on [date], in the device's time zone,
     * or `null` if there is none.
     */
    public fun getCivilDusk(coordinates: Coordinates, date: LocalDate): LocalTime?

    /**
     * Returns the time of nautical dawn at [coordinates] on [date], in the device's time zone,
     * or `null` if there is none.
     */
    public fun getNauticalDawn(coordinates: Coordinates, date: LocalDate): LocalTime?

    /**
     * Returns the time of nautical dusk at [coordinates] on [date], in the device's time zone,
     * or `null` if there is none.
     */
    public fun getNauticalDusk(coordinates: Coordinates, date: LocalDate): LocalTime?

    /**
     * Returns the time of sunrise at [coordinates] on [date], in the device's time zone,
     * or `null` if there is none.
     */
    public fun getSunrise(coordinates: Coordinates, date: LocalDate): LocalTime?

    /**
     * Returns the time of sunset at [coordinates] on [date], in the device's time zone,
     * or `null` if there is none.
     */
    public fun getSunset(coordinates: Coordinates, date: LocalDate): LocalTime?
}
