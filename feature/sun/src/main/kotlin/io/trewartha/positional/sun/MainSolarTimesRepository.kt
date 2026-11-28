package io.trewartha.positional.sun

import com.luckycatlabs.sunrisesunset.SunriseSunsetCalculator
import com.luckycatlabs.sunrisesunset.dto.Location
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import io.trewartha.positional.AppScope
import io.trewartha.positional.core.measurement.Coordinates
import java.util.Calendar
import java.util.TimeZone
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime

/**
 * [SolarTimesRepository] that calculates solar times on the device with the sunrise-sunset library
 * (`com.luckycatlabs.sunrisesunset`).
 */
@ContributesBinding(AppScope::class)
@Inject
internal class MainSolarTimesRepository : SolarTimesRepository {

    override fun getAstronomicalDawn(coordinates: Coordinates, date: LocalDate): LocalTime? =
        createLibraryCalculator(coordinates)
            .getAstronomicalSunriseForDate(date.toCalendar())
            .asLocalTime()

    override fun getAstronomicalDusk(coordinates: Coordinates, date: LocalDate): LocalTime? =
        createLibraryCalculator(coordinates)
            .getAstronomicalSunsetForDate(date.toCalendar())
            .asLocalTime()

    override fun getCivilDawn(coordinates: Coordinates, date: LocalDate): LocalTime? =
        createLibraryCalculator(coordinates)
            .getCivilSunriseForDate(date.toCalendar())
            .asLocalTime()

    override fun getCivilDusk(coordinates: Coordinates, date: LocalDate): LocalTime? =
        createLibraryCalculator(coordinates)
            .getCivilSunsetForDate(date.toCalendar())
            .asLocalTime()

    override fun getNauticalDawn(coordinates: Coordinates, date: LocalDate): LocalTime? =
        createLibraryCalculator(coordinates)
            .getNauticalSunriseForDate(date.toCalendar())
            .asLocalTime()

    override fun getNauticalDusk(coordinates: Coordinates, date: LocalDate): LocalTime? =
        createLibraryCalculator(coordinates)
            .getNauticalSunsetForDate(date.toCalendar())
            .asLocalTime()

    override fun getSunrise(coordinates: Coordinates, date: LocalDate): LocalTime? =
        createLibraryCalculator(coordinates)
            .getOfficialSunriseForDate(date.toCalendar())
            .asLocalTime()

    override fun getSunset(coordinates: Coordinates, date: LocalDate): LocalTime? =
        createLibraryCalculator(coordinates)
            .getOfficialSunsetForDate(date.toCalendar())
            .asLocalTime()

    private fun createLibraryCalculator(coordinates: Coordinates) =
        SunriseSunsetCalculator(
            coordinates.asGeodeticCoordinates().let {
                Location(it.latitude.inDegrees().magnitude, it.longitude.inDegrees().magnitude)
            },
            TimeZone.getDefault()
        )

    private fun String.asLocalTime(): LocalTime? = takeIf { it != NO_TIME }?.let(LocalTime::parse)
}

private fun LocalDate.toCalendar(): Calendar =
    Calendar.getInstance().apply {
        set(Calendar.YEAR, year)
        set(Calendar.DAY_OF_YEAR, dayOfYear)
    }

private const val NO_TIME = "99:99"
