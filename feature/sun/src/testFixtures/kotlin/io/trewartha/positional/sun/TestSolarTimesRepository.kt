package io.trewartha.positional.sun

import io.trewartha.positional.core.measurement.Coordinates
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime

/**
 * In-memory [SolarTimesRepository] for tests.
 *
 * Each time is `null` until set for its coordinates and date.
 */
public class TestSolarTimesRepository : SolarTimesRepository {

    private val sunrises = mutableMapOf<Pair<Coordinates, LocalDate>, LocalTime?>()
    private val sunsets = mutableMapOf<Pair<Coordinates, LocalDate>, LocalTime?>()
    private val astronomicalDawns = mutableMapOf<Pair<Coordinates, LocalDate>, LocalTime?>()
    private val astronomicalDusks = mutableMapOf<Pair<Coordinates, LocalDate>, LocalTime?>()
    private val nauticalDawns = mutableMapOf<Pair<Coordinates, LocalDate>, LocalTime?>()
    private val nauticalDusks = mutableMapOf<Pair<Coordinates, LocalDate>, LocalTime?>()
    private val civilDawns = mutableMapOf<Pair<Coordinates, LocalDate>, LocalTime?>()
    private val civilDusks = mutableMapOf<Pair<Coordinates, LocalDate>, LocalTime?>()

    override fun getSunrise(coordinates: Coordinates, date: LocalDate): LocalTime? =
        sunrises.getTimeOrNull(coordinates, date)

    override fun getSunset(coordinates: Coordinates, date: LocalDate): LocalTime? =
        sunsets.getTimeOrNull(coordinates, date)

    override fun getCivilDawn(coordinates: Coordinates, date: LocalDate): LocalTime? =
        civilDawns.getTimeOrNull(coordinates, date)

    override fun getCivilDusk(coordinates: Coordinates, date: LocalDate): LocalTime? =
        civilDusks.getTimeOrNull(coordinates, date)

    override fun getNauticalDawn(coordinates: Coordinates, date: LocalDate): LocalTime? =
        nauticalDawns.getTimeOrNull(coordinates, date)

    override fun getNauticalDusk(coordinates: Coordinates, date: LocalDate): LocalTime? =
        nauticalDusks.getTimeOrNull(coordinates, date)

    override fun getAstronomicalDawn(coordinates: Coordinates, date: LocalDate): LocalTime? =
        astronomicalDawns.getTimeOrNull(coordinates, date)

    override fun getAstronomicalDusk(coordinates: Coordinates, date: LocalDate): LocalTime? =
        astronomicalDusks.getTimeOrNull(coordinates, date)

    /**
     * Sets the astronomical dawn at [coordinates] on [date] to [astronomicalDawn],
     * where `null` means there is none.
     */
    public fun setAstronomicalDawn(
        coordinates: Coordinates,
        date: LocalDate,
        astronomicalDawn: LocalTime?
    ) {
        astronomicalDawns[Pair(coordinates, date)] = astronomicalDawn
    }

    /**
     * Sets the astronomical dusk at [coordinates] on [date] to [astronomicalDusk],
     * where `null` means there is none.
     */
    public fun setAstronomicalDusk(
        coordinates: Coordinates,
        date: LocalDate,
        astronomicalDusk: LocalTime?
    ) {
        astronomicalDusks[Pair(coordinates, date)] = astronomicalDusk
    }

    /**
     * Sets the civil dawn at [coordinates] on [date] to [civilDawn],
     * where `null` means there is none.
     */
    public fun setCivilDawn(coordinates: Coordinates, date: LocalDate, civilDawn: LocalTime?) {
        civilDawns[Pair(coordinates, date)] = civilDawn
    }

    /**
     * Sets the civil dusk at [coordinates] on [date] to [civilDusk],
     * where `null` means there is none.
     */
    public fun setCivilDusk(coordinates: Coordinates, date: LocalDate, civilDusk: LocalTime?) {
        civilDusks[Pair(coordinates, date)] = civilDusk
    }

    /**
     * Sets the nautical dawn at [coordinates] on [date] to [nauticalDawn],
     * where `null` means there is none.
     */
    public fun setNauticalDawn(
        coordinates: Coordinates,
        date: LocalDate,
        nauticalDawn: LocalTime?
    ) {
        nauticalDawns[Pair(coordinates, date)] = nauticalDawn
    }

    /**
     * Sets the nautical dusk at [coordinates] on [date] to [nauticalDusk],
     * where `null` means there is none.
     */
    public fun setNauticalDusk(
        coordinates: Coordinates,
        date: LocalDate,
        nauticalDusk: LocalTime?
    ) {
        nauticalDusks[Pair(coordinates, date)] = nauticalDusk
    }

    /**
     * Sets the sunrise at [coordinates] on [date] to [sunrise],
     * where `null` means there is none.
     */
    public fun setSunrise(coordinates: Coordinates, date: LocalDate, sunrise: LocalTime?) {
        sunrises[Pair(coordinates, date)] = sunrise
    }

    /**
     * Sets the sunset at [coordinates] on [date] to [sunset],
     * where `null` means there is none.
     */
    public fun setSunset(coordinates: Coordinates, date: LocalDate, sunset: LocalTime?) {
        sunsets[Pair(coordinates, date)] = sunset
    }
}

private fun Map<Pair<Coordinates, LocalDate>, LocalTime?>.getTimeOrNull(
    coordinates: Coordinates,
    date: LocalDate
): LocalTime? = get(Pair(coordinates, date))
