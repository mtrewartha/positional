package io.trewartha.positional.sun

import io.kotest.assertions.assertSoftly
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.collections.shouldContainOnlyNulls
import io.kotest.matchers.comparables.shouldBeLessThanOrEqualTo
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.property.Arb
import io.kotest.property.Exhaustive
import io.kotest.property.arbitrary.bind
import io.kotest.property.arbitrary.choice
import io.kotest.property.arbitrary.int
import io.kotest.property.arbitrary.localDate
import io.kotest.property.arbitrary.map
import io.kotest.property.arbitrary.numericDouble
import io.kotest.property.arbitrary.of
import io.kotest.property.checkAll
import io.kotest.property.exhaustive.collection
import io.kotest.property.exhaustive.of
import io.trewartha.positional.core.measurement.Coordinates
import io.trewartha.positional.core.measurement.GeodeticCoordinates
import io.trewartha.positional.core.measurement.degrees
import java.time.ZoneOffset
import kotlin.math.abs
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.Month
import kotlinx.datetime.TimeZone
import kotlinx.datetime.UtcOffset
import kotlinx.datetime.asTimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.offsetAt
import kotlinx.datetime.plus
import kotlinx.datetime.toKotlinLocalDate
import kotlinx.datetime.toKotlinUtcOffset

class SolarCalculatorTest : DescribeSpec({

    describe("calculating solar times") {
        context("between 72°S and 72°N") {
            it("gives each time within 30 seconds of the NOAA Solar Calculator") {
                val references = NOAA_REFERENCES.filter { abs(it.latitude) <= 72.0 }
                checkAll(Exhaustive.collection(references)) { reference ->
                    reference.shouldMatchCalculatedTimesWithin(30.seconds)
                }
            }

            context("when the coordinates are in another format") {
                it("gives each time within 30 seconds of the NOAA Solar Calculator") {
                    // UTM and MGRS cover 80°S to 84°N
                    val references = NOAA_REFERENCES.filter { abs(it.latitude) <= 72.0 }
                    val formats = Exhaustive.of(Format.UTM, Format.MGRS)
                    checkAll(Exhaustive.collection(references), formats) { reference, format ->
                        reference.shouldMatchCalculatedTimesWithin(
                            30.seconds,
                            format.convert(reference.coordinates)
                        )
                    }
                }
            }
        }

        context("beyond 72° of latitude") {
            it("gives each time within 1 minute of the NOAA Solar Calculator") {
                val references = NOAA_REFERENCES.filter { abs(it.latitude) > 72.0 }
                checkAll(Exhaustive.collection(references)) { reference ->
                    reference.shouldMatchCalculatedTimesWithin(1.minutes)
                }
            }
        }

        context("when the time zone's UTC offset isn't a whole number of hours") {
            it("gives each time within 30 seconds of the NOAA Solar Calculator") {
                val references = NOAA_REFERENCES.filter {
                    it.utcOffsetAtStartOfDate().totalSeconds % SECONDS_PER_HOUR != 0
                }
                checkAll(Exhaustive.collection(references)) { reference ->
                    reference.shouldMatchCalculatedTimesWithin(30.seconds)
                }
            }
        }

        context("when the time zone's daylight saving time shifts clocks by 30 minutes") {
            it("gives each time within 30 seconds of the NOAA Solar Calculator") {
                val references = NOAA_REFERENCES.filter { it.timeZone == TimeZone.of("Australia/Lord_Howe") }
                checkAll(Exhaustive.collection(references)) { reference ->
                    reference.shouldMatchCalculatedTimesWithin(30.seconds)
                }
            }
        }

        context("when daylight saving time starts or ends on the date") {
            it("gives each time within 30 seconds of the NOAA Solar Calculator") {
                val references = NOAA_REFERENCES.filter {
                    it.utcOffsetAtStartOfDate() != it.utcOffsetAtStartOfNextDate()
                }
                checkAll(Exhaustive.collection(references)) { reference ->
                    reference.shouldMatchCalculatedTimesWithin(30.seconds)
                }
            }
        }

        context("when sunrise and sunset occur on a different date in UTC") {
            it("gives them times on the requested date") {
                val kiritimati = GeodeticCoordinates(1.87.degrees, (-157.36).degrees)
                val timeZone = TimeZone.of("Pacific/Kiritimati")
                val date = LocalDate(2023, Month.JUNE, 21)
                assertSoftly {
                    // NOAA Solar Calculator (NoaaReference.kt): sunrise 06:24:09, sunset 18:38:01
                    SolarCalculator.getSunrise(kiritimati, date, timeZone)
                        .shouldBeWithin(30.seconds, LocalTime(6, 24, 9))
                    SolarCalculator.getSunset(kiritimati, date, timeZone)
                        .shouldBeWithin(30.seconds, LocalTime(18, 38, 1))
                }
            }
        }

        context("when an event occurs shortly after midnight") {
            it("gives it a time shortly after midnight") {
                val coordinates = GeodeticCoordinates(60.degrees, (-179.9).degrees)
                val timeZone = TimeZone.of("Pacific/Kiritimati")
                val date = LocalDate(2023, Month.JUNE, 21)
                // NOAA Solar Calculator (NoaaReference.kt): civil dusk 01:13:37
                SolarCalculator.getCivilDusk(coordinates, date, timeZone)
                    .shouldBeWithin(30.seconds, LocalTime(1, 13, 37))
            }
        }

        context("when the time zone skipped the date") {
            it("gives no times") {
                val apia = GeodeticCoordinates((-13.83).degrees, (-171.76).degrees)
                val timeZone = TimeZone.of("Pacific/Apia")
                val date = LocalDate(2011, Month.DECEMBER, 30)
                SolarEvent.entries.map { it.calculate(apia, date, timeZone) }.shouldContainOnlyNulls()
            }
        }

        context("during polar night") {
            it("gives sunrise and sunset no time") {
                checkAll(
                    Exhaustive.of(
                        Place(78.22, 15.65, "Arctic/Longyearbyen", LocalDate(2023, Month.DECEMBER, 21)),
                        Place(-77.85, 166.67, "Antarctica/McMurdo", LocalDate(2023, Month.JUNE, 21)),
                        Place(90.0, 0.0, "Etc/UTC", LocalDate(2023, Month.DECEMBER, 21)),
                        Place(-90.0, 0.0, "Etc/UTC", LocalDate(2023, Month.JUNE, 21)),
                    )
                ) { place ->
                    assertSoftly {
                        SolarCalculator.getSunrise(place.coordinates, place.date, place.timeZone).shouldBeNull()
                        SolarCalculator.getSunset(place.coordinates, place.date, place.timeZone).shouldBeNull()
                    }
                }
            }
        }

        context("during midnight sun") {
            it("gives sunrise and sunset no time") {
                checkAll(
                    Exhaustive.of(
                        Place(78.22, 15.65, "Arctic/Longyearbyen", LocalDate(2023, Month.JUNE, 21)),
                        Place(66.50, 25.73, "Europe/Helsinki", LocalDate(2023, Month.JUNE, 21)),
                        Place(-77.85, 166.67, "Antarctica/McMurdo", LocalDate(2023, Month.DECEMBER, 21)),
                        Place(-66.66, 140.0, "Antarctica/DumontDUrville", LocalDate(2023, Month.DECEMBER, 21)),
                        Place(90.0, 0.0, "Etc/UTC", LocalDate(2023, Month.JUNE, 21)),
                        Place(-90.0, 0.0, "Etc/UTC", LocalDate(2023, Month.DECEMBER, 21)),
                    )
                ) { place ->
                    assertSoftly {
                        SolarCalculator.getSunrise(place.coordinates, place.date, place.timeZone).shouldBeNull()
                        SolarCalculator.getSunset(place.coordinates, place.date, place.timeZone).shouldBeNull()
                    }
                }
            }
        }

        context("when the sun sets but never gets 6° below the horizon") {
            val torshavn = Place(62.01, -6.77, "Atlantic/Faroe", LocalDate(2023, Month.JUNE, 21))

            it("gives sunset a time") {
                SolarCalculator.getSunset(torshavn.coordinates, torshavn.date, torshavn.timeZone)
                    .shouldNotBeNull()
            }

            it("gives civil dawn and civil dusk no time") {
                assertSoftly {
                    SolarCalculator.getCivilDawn(torshavn.coordinates, torshavn.date, torshavn.timeZone)
                        .shouldBeNull()
                    SolarCalculator.getCivilDusk(torshavn.coordinates, torshavn.date, torshavn.timeZone)
                        .shouldBeNull()
                }
            }
        }

        context("when the sun gets 6° but never 12° below the horizon") {
            val ushuaia = Place(-54.80, -68.30, "America/Argentina/Ushuaia", LocalDate(2023, Month.DECEMBER, 21))

            it("gives civil dawn and civil dusk a time") {
                assertSoftly {
                    SolarCalculator.getCivilDawn(ushuaia.coordinates, ushuaia.date, ushuaia.timeZone)
                        .shouldNotBeNull()
                    SolarCalculator.getCivilDusk(ushuaia.coordinates, ushuaia.date, ushuaia.timeZone)
                        .shouldNotBeNull()
                }
            }

            it("gives nautical dawn and nautical dusk no time") {
                assertSoftly {
                    SolarCalculator.getNauticalDawn(ushuaia.coordinates, ushuaia.date, ushuaia.timeZone)
                        .shouldBeNull()
                    SolarCalculator.getNauticalDusk(ushuaia.coordinates, ushuaia.date, ushuaia.timeZone)
                        .shouldBeNull()
                }
            }
        }

        context("when the sun stays more than 6° below the horizon all day") {
            it("gives civil dawn, sunrise, sunset, and civil dusk no time") {
                checkAll(
                    Exhaustive.of(
                        Place(78.22, 15.65, "Arctic/Longyearbyen", LocalDate(2023, Month.DECEMBER, 21)),
                        Place(-77.85, 166.67, "Antarctica/McMurdo", LocalDate(2023, Month.JUNE, 21)),
                    )
                ) { place ->
                    val events = listOf(
                        SolarEvent.CIVIL_DAWN,
                        SolarEvent.SUNRISE,
                        SolarEvent.SUNSET,
                        SolarEvent.CIVIL_DUSK
                    )
                    events.map { it.calculate(place.coordinates, place.date, place.timeZone) }
                        .shouldContainOnlyNulls()
                }
            }

            context("when the sun gets less than 12° below the horizon") {
                it("gives nautical dawn and nautical dusk a time") {
                    checkAll(
                        Exhaustive.of(
                            Place(78.22, 15.65, "Arctic/Longyearbyen", LocalDate(2023, Month.DECEMBER, 21)),
                            Place(-77.85, 166.67, "Antarctica/McMurdo", LocalDate(2023, Month.JUNE, 21)),
                        )
                    ) { place ->
                        assertSoftly {
                            SolarCalculator.getNauticalDawn(place.coordinates, place.date, place.timeZone)
                                .shouldNotBeNull()
                            SolarCalculator.getNauticalDusk(place.coordinates, place.date, place.timeZone)
                                .shouldNotBeNull()
                        }
                    }
                }
            }
        }

        context("when the coordinates are at 180° of longitude") {
            it("gives the same times as at -180°") {
                checkAll(Arb.latitude(), Arb.date(), Arb.timeZone()) { latitude, date, timeZone ->
                    val east = GeodeticCoordinates(latitude.degrees, 180.degrees)
                    val west = GeodeticCoordinates(latitude.degrees, (-180).degrees)
                    SolarEvent.entries.map { it.calculate(east, date, timeZone) } shouldBe
                        SolarEvent.entries.map { it.calculate(west, date, timeZone) }
                }
            }
        }

        it("doesn't fail") {
            checkAll(Arb.finiteCoordinates(), Arb.anyDate(), Arb.timeZone()) { coordinates, date, timeZone ->
                for (event in SolarEvent.entries) event.calculate(coordinates, date, timeZone)
            }
        }

        it("gives the same times on every call") {
            checkAll(Arb.coordinates(), Arb.date(), Arb.timeZone()) { coordinates, date, timeZone ->
                SolarEvent.entries.map { it.calculate(coordinates, date, timeZone) } shouldBe
                    SolarEvent.entries.map { it.calculate(coordinates, date, timeZone) }
            }
        }
    }
})

/**
 * Solar event, with the [SolarCalculator] function that calculates it and its time in a
 * [NoaaReference].
 */
private enum class SolarEvent(
    val calculate: (Coordinates, LocalDate, TimeZone) -> LocalTime?,
    val noaaTime: (NoaaReference) -> LocalTime?,
) {
    ASTRONOMICAL_DAWN(SolarCalculator::getAstronomicalDawn, NoaaReference::astronomicalDawn),
    NAUTICAL_DAWN(SolarCalculator::getNauticalDawn, NoaaReference::nauticalDawn),
    CIVIL_DAWN(SolarCalculator::getCivilDawn, NoaaReference::civilDawn),
    SUNRISE(SolarCalculator::getSunrise, NoaaReference::sunrise),
    SUNSET(SolarCalculator::getSunset, NoaaReference::sunset),
    CIVIL_DUSK(SolarCalculator::getCivilDusk, NoaaReference::civilDusk),
    NAUTICAL_DUSK(SolarCalculator::getNauticalDusk, NoaaReference::nauticalDusk),
    ASTRONOMICAL_DUSK(SolarCalculator::getAstronomicalDusk, NoaaReference::astronomicalDusk),
}

/**
 * Coordinate format that [SolarCalculator] accepts besides geodetic coordinates.
 */
private enum class Format(val convert: (GeodeticCoordinates) -> Coordinates) {
    UTM({ checkNotNull(it.asUtmCoordinates()) }),
    MGRS({ it.asMgrsCoordinates() }),
}

/**
 * Place at [latitude] and [longitude] in degrees, in the time zone [timeZoneId], on [date].
 */
private data class Place(
    val latitude: Double,
    val longitude: Double,
    val timeZoneId: String,
    val date: LocalDate,
) {
    val coordinates: GeodeticCoordinates get() = GeodeticCoordinates(latitude.degrees, longitude.degrees)
    val timeZone: TimeZone get() = TimeZone.of(timeZoneId)
}

private val NoaaReference.latitude: Double
    get() = coordinates.latitude.inDegrees().magnitude

private fun NoaaReference.utcOffsetAtStartOfDate(): UtcOffset =
    timeZone.offsetAt(date.atStartOfDayIn(timeZone))

private fun NoaaReference.utcOffsetAtStartOfNextDate(): UtcOffset {
    val nextDate = date + DatePeriod(days = 1)
    return timeZone.offsetAt(nextDate.atStartOfDayIn(timeZone))
}

/**
 * Asserts that each solar event [SolarCalculator] calculates at [coordinates] on this reference's
 * date and in its time zone is within [tolerance] of this reference's time, and that it has no time
 * when this reference has none.
 */
private fun NoaaReference.shouldMatchCalculatedTimesWithin(
    tolerance: Duration,
    coordinates: Coordinates = this.coordinates,
) {
    val reference = this
    assertSoftly {
        for (event in SolarEvent.entries) {
            withClue("$place on $date in $timeZone: $event") {
                event.calculate(coordinates, date, timeZone)
                    .shouldBeWithin(tolerance, event.noaaTime(reference))
            }
        }
    }
}

/**
 * Asserts that this time is within [tolerance] of [expected] on a 24-hour clock, or that both are
 * `null`.
 */
private fun LocalTime?.shouldBeWithin(tolerance: Duration, expected: LocalTime?) {
    if (expected == null) {
        shouldBeNull()
    } else {
        val difference = abs(shouldNotBeNull().toSecondOfDay() - expected.toSecondOfDay())
        val circularDifference = minOf(difference, SECONDS_PER_DAY - difference)
        withClue("$this should be within $tolerance of $expected") {
            circularDifference.toLong() shouldBeLessThanOrEqualTo tolerance.inWholeSeconds
        }
    }
}

private fun Arb.Companion.latitude(): Arb<Double> = Arb.numericDouble(-90.0, 90.0)

private fun Arb.Companion.coordinates(): Arb<GeodeticCoordinates> =
    Arb.bind(Arb.latitude(), Arb.numericDouble(-180.0, 180.0)) { latitude, longitude ->
        GeodeticCoordinates(latitude.degrees, longitude.degrees)
    }

private fun Arb.Companion.finiteCoordinates(): Arb<GeodeticCoordinates> =
    Arb.bind(Arb.numericDouble(), Arb.numericDouble()) { latitude, longitude ->
        GeodeticCoordinates(latitude.degrees, longitude.degrees)
    }

private fun Arb.Companion.date(): Arb<LocalDate> =
    Arb.localDate(java.time.LocalDate.of(1900, 1, 1), java.time.LocalDate.of(2100, 12, 31))
        .map { it.toKotlinLocalDate() }

private fun Arb.Companion.anyDate(): Arb<LocalDate> =
    Arb.localDate(java.time.LocalDate.MIN, java.time.LocalDate.MAX).map { it.toKotlinLocalDate() }

private fun Arb.Companion.timeZone(): Arb<TimeZone> =
    Arb.choice(
        Arb.of(TimeZone.availableZoneIds.sorted()).map { TimeZone.of(it) },
        Arb.int(-MAX_UTC_OFFSET_SECONDS..MAX_UTC_OFFSET_SECONDS)
            .map { ZoneOffset.ofTotalSeconds(it).toKotlinUtcOffset().asTimeZone() },
    )

private const val SECONDS_PER_HOUR = 3600
private const val SECONDS_PER_DAY = 86400

/**
 * Largest UTC offset that a time zone can have.
 */
private const val MAX_UTC_OFFSET_SECONDS = 18 * SECONDS_PER_HOUR
