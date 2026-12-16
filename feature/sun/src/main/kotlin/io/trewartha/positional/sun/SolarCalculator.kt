package io.trewartha.positional.sun

import io.trewartha.positional.core.measurement.Coordinates
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.roundToLong
import kotlin.math.sin
import kotlin.math.tan
import kotlin.time.Instant
import kotlinx.datetime.DateTimeArithmeticException
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

/**
 * Calculates the times of solar events with the equations of the
 * [NOAA Solar Calculator](https://gml.noaa.gov/grad/solcalc/).
 *
 * Each function returns the time of one solar event at some coordinates on a date in a time zone,
 * or `null` if the event doesn't occur on that date. The date is the calendar date in the time
 * zone, and each time uses the time zone's UTC offset at the moment of the event. An event belongs
 * to the date on which it occurs in the time zone, even when it occurs on a different date in UTC.
 * A date that the time zone skipped has no events.
 *
 * Compared with NASA JPL's DE421 ephemeris, each time is within 30 seconds between 72°S and 72°N,
 * and within 1 minute beyond, when the sun's lowest and highest altitudes that day are both more
 * than 1° from the event's angle. Closer to that angle, a small error in the sun's position moves
 * the time by minutes, and near the start or end of polar night or midnight sun, an event can be
 * on a neighboring date or missing.
 */
public object SolarCalculator {

    /**
     * Returns the time at which the center of the sun rises to 18° below the horizon at
     * [coordinates] on [date] in [timeZone], or `null` if it doesn't on that date.
     */
    public fun getAstronomicalDawn(
        coordinates: Coordinates,
        date: LocalDate,
        timeZone: TimeZone
    ): LocalTime? = getTime(coordinates, date, timeZone, ASTRONOMICAL_TWILIGHT_ZENITH, RISING)

    /**
     * Returns the time at which the center of the sun sets to 18° below the horizon at
     * [coordinates] on [date] in [timeZone], or `null` if it doesn't on that date.
     */
    public fun getAstronomicalDusk(
        coordinates: Coordinates,
        date: LocalDate,
        timeZone: TimeZone
    ): LocalTime? = getTime(coordinates, date, timeZone, ASTRONOMICAL_TWILIGHT_ZENITH, SETTING)

    /**
     * Returns the time at which the center of the sun rises to 6° below the horizon at
     * [coordinates] on [date] in [timeZone], or `null` if it doesn't on that date.
     */
    public fun getCivilDawn(coordinates: Coordinates, date: LocalDate, timeZone: TimeZone): LocalTime? =
        getTime(coordinates, date, timeZone, CIVIL_TWILIGHT_ZENITH, RISING)

    /**
     * Returns the time at which the center of the sun sets to 6° below the horizon at
     * [coordinates] on [date] in [timeZone], or `null` if it doesn't on that date.
     */
    public fun getCivilDusk(coordinates: Coordinates, date: LocalDate, timeZone: TimeZone): LocalTime? =
        getTime(coordinates, date, timeZone, CIVIL_TWILIGHT_ZENITH, SETTING)

    /**
     * Returns the time at which the center of the sun rises to 12° below the horizon at
     * [coordinates] on [date] in [timeZone], or `null` if it doesn't on that date.
     */
    public fun getNauticalDawn(
        coordinates: Coordinates,
        date: LocalDate,
        timeZone: TimeZone
    ): LocalTime? = getTime(coordinates, date, timeZone, NAUTICAL_TWILIGHT_ZENITH, RISING)

    /**
     * Returns the time at which the center of the sun sets to 12° below the horizon at
     * [coordinates] on [date] in [timeZone], or `null` if it doesn't on that date.
     */
    public fun getNauticalDusk(
        coordinates: Coordinates,
        date: LocalDate,
        timeZone: TimeZone
    ): LocalTime? = getTime(coordinates, date, timeZone, NAUTICAL_TWILIGHT_ZENITH, SETTING)

    /**
     * Returns the time at which the upper edge of the sun rises above the horizon at [coordinates]
     * on [date] in [timeZone], allowing for atmospheric refraction, or `null` if it doesn't on that
     * date.
     */
    public fun getSunrise(coordinates: Coordinates, date: LocalDate, timeZone: TimeZone): LocalTime? =
        getTime(coordinates, date, timeZone, SUNRISE_SUNSET_ZENITH, RISING)

    /**
     * Returns the time at which the upper edge of the sun sets below the horizon at [coordinates]
     * on [date] in [timeZone], allowing for atmospheric refraction, or `null` if it doesn't on that
     * date.
     */
    public fun getSunset(coordinates: Coordinates, date: LocalDate, timeZone: TimeZone): LocalTime? =
        getTime(coordinates, date, timeZone, SUNRISE_SUNSET_ZENITH, SETTING)

    private fun getTime(
        coordinates: Coordinates,
        date: LocalDate,
        timeZone: TimeZone,
        zenith: Double,
        rising: Boolean
    ): LocalTime? {
        val geodeticCoordinates = coordinates.asGeodeticCoordinates()
        val latitude = geodeticCoordinates.latitude.inDegrees().magnitude
        val longitude = geodeticCoordinates.longitude.inDegrees().magnitude.normalizedLongitude()
        // The equations find an event near the UTC day, offset by the longitude. With UTC offsets
        // from -12 to +14 hours, an event on a local date can come from two UTC days before it to
        // two UTC days after it.
        val epochDay = date.toEpochDays()
        return (-MAX_UTC_DAYS_FROM_DATE..MAX_UTC_DAYS_FROM_DATE)
            .mapNotNull { days ->
                getEventInstant(epochDay + days, latitude, longitude, zenith, rising)
                    ?.toLocalDateTimeOrNull(timeZone)
            }
            .filter { it.date == date }
            .minOrNull()
            ?.time
    }

    /**
     * Returns the instant of the event that the equations find for the UTC day [utcEpochDay] days
     * after 1970-01-01, or `null` if there is none.
     *
     * The sun's position changes during the day, so this evaluates the equations at a guess
     * (solar noon), then again at each result until the result moves by less than a second.
     */
    private fun getEventInstant(
        utcEpochDay: Long,
        latitude: Double,
        longitude: Double,
        zenith: Double,
        rising: Boolean
    ): Instant? {
        val utcDayStartJulianDay = utcEpochDay + UNIX_EPOCH_JULIAN_DAY
        var minutes: Double? = MINUTES_PER_DAY / 2 - MINUTES_PER_DEGREE * longitude
        var change = Double.POSITIVE_INFINITY
        var passes = 0
        while (minutes != null && change >= CONVERGENCE_MINUTES && passes < MAX_PASSES) {
            val nextMinutes = getEventMinutesAfterUtcDayStart(
                utcDayStartJulianDay + minutes / MINUTES_PER_DAY,
                latitude,
                longitude,
                zenith,
                rising
            )
            change = nextMinutes?.let { abs(it - minutes) } ?: 0.0
            minutes = nextMinutes
            passes++
        }
        return minutes?.let {
            val epochSeconds = utcEpochDay * SECONDS_PER_DAY + it * SECONDS_PER_MINUTE
            Instant.fromEpochSeconds(epochSeconds.roundToLong())
        }
    }

    /**
     * Returns the minutes after the start of the UTC day at which the sun reaches [zenith] with the
     * sun's position at [julianDay], or `null` if it doesn't reach it.
     */
    private fun getEventMinutesAfterUtcDayStart(
        julianDay: Double,
        latitude: Double,
        longitude: Double,
        zenith: Double,
        rising: Boolean
    ): Double? {
        val sun = SunPosition(julianCentury = (julianDay - J2000_JULIAN_DAY) / DAYS_PER_JULIAN_CENTURY)
        val latitudeRadians = latitude.toRadians()
        val declinationRadians = sun.declination.toRadians()
        val hourAngleCosine = cos(zenith.toRadians()) /
            (cos(latitudeRadians) * cos(declinationRadians)) -
            tan(latitudeRadians) * tan(declinationRadians)
        // NaN fails both comparisons, so it also means there's no event.
        if (!(hourAngleCosine >= -1.0 && hourAngleCosine <= 1.0)) return null
        val hourAngle = acos(hourAngleCosine).toDegrees().let { if (rising) it else -it }
        return MINUTES_PER_DAY / 2 - MINUTES_PER_DEGREE * (longitude + hourAngle) - sun.equationOfTime
    }
}

/**
 * Sun's position at [julianCentury], from the equations of the NOAA Solar Calculator.
 */
@Suppress("MagicNumber") // Coefficients from https://gml.noaa.gov/grad/solcalc/main.js
private class SunPosition(julianCentury: Double) {

    /**
     * Sun's declination in degrees.
     */
    val declination: Double

    /**
     * Equation of time in minutes: apparent solar time minus mean solar time.
     */
    val equationOfTime: Double

    init {
        val t = julianCentury
        val geometricMeanLongitude = (280.46646 + t * (36000.76983 + t * 0.0003032)).mod(360.0)
        val geometricMeanAnomaly = 357.52911 + t * (35999.05029 - 0.0001537 * t)
        val eccentricity = 0.016708634 - t * (0.000042037 + 0.0000001267 * t)
        val anomalyRadians = geometricMeanAnomaly.toRadians()
        val equationOfCenter = sin(anomalyRadians) * (1.914602 - t * (0.004817 + 0.000014 * t)) +
            sin(2 * anomalyRadians) * (0.019993 - 0.000101 * t) +
            sin(3 * anomalyRadians) * 0.000289
        val trueLongitude = geometricMeanLongitude + equationOfCenter
        val omega = 125.04 - 1934.136 * t
        val apparentLongitude = trueLongitude - 0.00569 - 0.00478 * sin(omega.toRadians())
        val meanObliquity =
            23.0 + (26.0 + (21.448 - t * (46.8150 + t * (0.00059 - t * 0.001813))) / 60.0) / 60.0
        val obliquity = meanObliquity + 0.00256 * cos(omega.toRadians())
        declination =
            asin(sin(obliquity.toRadians()) * sin(apparentLongitude.toRadians())).toDegrees()

        val y = tan(obliquity.toRadians() / 2).let { it * it }
        val longitudeRadians = geometricMeanLongitude.toRadians()
        equationOfTime = 4 * (
            y * sin(2 * longitudeRadians) -
                2 * eccentricity * sin(anomalyRadians) +
                4 * eccentricity * y * sin(anomalyRadians) * cos(2 * longitudeRadians) -
                0.5 * y * y * sin(4 * longitudeRadians) -
                1.25 * eccentricity * eccentricity * sin(2 * anomalyRadians)
            ).toDegrees()
    }
}

/**
 * Returns this longitude in degrees, moved into the range from -180 up to, but excluding, 180.
 */
private fun Double.normalizedLongitude(): Double = (this + HALF_TURN_DEGREES).mod(FULL_TURN_DEGREES) - HALF_TURN_DEGREES

/**
 * Returns this instant as a date and time in [timeZone], or `null` if the date is beyond the
 * range of dates that can be represented, as for an event near the first or last such date.
 */
private fun Instant.toLocalDateTimeOrNull(timeZone: TimeZone): LocalDateTime? =
    try {
        toLocalDateTime(timeZone)
    } catch (_: DateTimeArithmeticException) {
        null
    }

private fun Double.toDegrees(): Double = Math.toDegrees(this)

private fun Double.toRadians(): Double = Math.toRadians(this)

private const val RISING = true
private const val SETTING = false

private const val SUNRISE_SUNSET_ZENITH = 90.833
private const val CIVIL_TWILIGHT_ZENITH = 96.0
private const val NAUTICAL_TWILIGHT_ZENITH = 102.0
private const val ASTRONOMICAL_TWILIGHT_ZENITH = 108.0

private const val HALF_TURN_DEGREES = 180.0
private const val FULL_TURN_DEGREES = 360.0

private const val UNIX_EPOCH_JULIAN_DAY = 2440587.5
private const val J2000_JULIAN_DAY = 2451545.0
private const val DAYS_PER_JULIAN_CENTURY = 36525.0

private const val SECONDS_PER_MINUTE = 60.0
private const val SECONDS_PER_DAY = 86400.0
private const val MINUTES_PER_DAY = 1440.0

/**
 * Minutes of time it takes the Earth to turn one degree.
 */
private const val MINUTES_PER_DEGREE = 4.0

/**
 * Most UTC days before or after a local date that an event on that date can come from.
 */
private const val MAX_UTC_DAYS_FROM_DATE = 2

/**
 * Change in an event's time, in minutes, below which another pass of the equations isn't needed.
 */
private const val CONVERGENCE_MINUTES = 1.0 / 60.0

/**
 * Most passes of the equations for one event. Events converge in far fewer passes; this only
 * bounds the work if one doesn't.
 */
private const val MAX_PASSES = 30
