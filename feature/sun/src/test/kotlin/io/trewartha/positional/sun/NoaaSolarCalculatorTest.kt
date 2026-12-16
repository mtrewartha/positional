package io.trewartha.positional.sun

import io.kotest.assertions.assertSoftly
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.DescribeSpec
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
import io.kotest.property.exhaustive.enum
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

// Reference times come from Skyfield with NASA JPL's DE421 ephemeris (ReferenceTimes.kt). The
// accuracy tests skip an event when the sun's lowest or highest altitude that day is within 1° of
// the event's angle, where a time is very sensitive to small errors in the sun's position.
class NoaaSolarCalculatorTest : DescribeSpec({

    fun sut(): SolarCalculator = NoaaSolarCalculator()

    describe("calculating solar times") {
        context("between 72°S and 72°N") {
            it("gives each time within 30 seconds of the reference") {
                val references = REFERENCE_TIMES.filter { abs(it.latitude) <= 72.0 }
                checkAll(Exhaustive.collection(references.clearEvents())) { (reference, event) ->
                    reference.shouldMatchCalculatedTimeWithin(sut(), event, 30.seconds)
                }
            }

            context("when the coordinates are in another format") {
                it("gives each time within 30 seconds of the reference") {
                    // UTM and MGRS cover 80°S to 84°N
                    val references = REFERENCE_TIMES.filter { abs(it.latitude) <= 72.0 }
                    val formats = Exhaustive.of(Format.UTM, Format.MGRS)
                    checkAll(Exhaustive.collection(references.clearEvents()), formats) { (reference, event), format ->
                        reference.shouldMatchCalculatedTimeWithin(
                            sut(),
                            event,
                            30.seconds,
                            format.convert(reference.coordinates)
                        )
                    }
                }
            }
        }

        context("beyond 72° of latitude") {
            it("gives each time within 1 minute of the reference") {
                val references = REFERENCE_TIMES.filter { abs(it.latitude) > 72.0 }
                checkAll(Exhaustive.collection(references.clearEvents())) { (reference, event) ->
                    reference.shouldMatchCalculatedTimeWithin(sut(), event, 1.minutes)
                }
            }
        }

        context("when the time zone's UTC offset isn't a whole number of hours") {
            it("gives each time within 30 seconds of the reference") {
                val references = REFERENCE_TIMES.filter {
                    it.utcOffsetAtStartOfDate()?.let { offset -> offset.totalSeconds % SECONDS_PER_HOUR != 0 } == true
                }
                checkAll(Exhaustive.collection(references.clearEvents())) { (reference, event) ->
                    reference.shouldMatchCalculatedTimeWithin(sut(), event, 30.seconds)
                }
            }
        }

        context("when the time zone's daylight saving time shifts clocks by 30 minutes") {
            it("gives each time within 30 seconds of the reference") {
                val references = REFERENCE_TIMES.filter { it.timeZone == TimeZone.of("Australia/Lord_Howe") }
                checkAll(Exhaustive.collection(references.clearEvents())) { (reference, event) ->
                    reference.shouldMatchCalculatedTimeWithin(sut(), event, 30.seconds)
                }
            }
        }

        context("when daylight saving time starts or ends on the date") {
            it("gives each time within 30 seconds of the reference") {
                val references = REFERENCE_TIMES.filter {
                    it.utcOffsetAtStartOfDate() != it.utcOffsetAtStartOfNextDate()
                }
                checkAll(Exhaustive.collection(references.clearEvents())) { (reference, event) ->
                    reference.shouldMatchCalculatedTimeWithin(sut(), event, 30.seconds)
                }
            }
        }

        context("when sunrise and sunset occur on a different date in UTC") {
            it("gives them times on the requested date") {
                val kiritimati = GeodeticCoordinates(1.87.degrees, (-157.36).degrees)
                val timeZone = TimeZone.of("Pacific/Kiritimati")
                val date = LocalDate(2023, Month.JUNE, 21)
                assertSoftly {
                    // Reference (ReferenceTimes.kt): sunrise 06:24:10, sunset 18:38:01
                    sut().getSunrise(kiritimati, date, timeZone)
                        .shouldBeWithin(30.seconds, LocalTime(6, 24, 10))
                    sut().getSunset(kiritimati, date, timeZone)
                        .shouldBeWithin(30.seconds, LocalTime(18, 38, 1))
                }
            }
        }

        context("when an event occurs shortly after midnight") {
            it("gives it a time shortly after midnight") {
                val coordinates = GeodeticCoordinates(60.degrees, (-179.9).degrees)
                val timeZone = TimeZone.of("Pacific/Kiritimati")
                val date = LocalDate(2023, Month.JUNE, 21)
                // Reference (ReferenceTimes.kt): civil dusk 01:13:32
                sut().getCivilDusk(coordinates, date, timeZone)
                    .shouldBeWithin(1.minutes, LocalTime(1, 13, 32))
            }
        }

        context("when the time zone skipped the date") {
            it("gives no times") {
                val apia = Place(-13.83, -171.76, "Pacific/Apia", LocalDate(2011, Month.DECEMBER, 30))
                checkAll(Exhaustive.enum<SolarEvent>()) { event ->
                    apia.shouldHaveNoTime(sut(), event)
                }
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
                    ),
                    Exhaustive.of(SolarEvent.SUNRISE, SolarEvent.SUNSET),
                ) { place, event ->
                    place.shouldHaveNoTime(sut(), event)
                }
            }
        }

        context("during midnight sun") {
            it("gives sunrise and sunset no time") {
                checkAll(
                    Exhaustive.of(
                        Place(78.22, 15.65, "Arctic/Longyearbyen", LocalDate(2023, Month.JUNE, 21)),
                        Place(67.86, 20.23, "Europe/Stockholm", LocalDate(2023, Month.JUNE, 21)),
                        Place(-77.85, 166.67, "Antarctica/McMurdo", LocalDate(2023, Month.DECEMBER, 21)),
                        Place(-68.58, 77.97, "Antarctica/Davis", LocalDate(2023, Month.DECEMBER, 21)),
                        Place(90.0, 0.0, "Etc/UTC", LocalDate(2023, Month.JUNE, 21)),
                        Place(-90.0, 0.0, "Etc/UTC", LocalDate(2023, Month.DECEMBER, 21)),
                    ),
                    Exhaustive.of(SolarEvent.SUNRISE, SolarEvent.SUNSET),
                ) { place, event ->
                    place.shouldHaveNoTime(sut(), event)
                }
            }
        }

        context("when the sun sets but never gets 6° below the horizon") {
            val torshavn = Place(62.01, -6.77, "Atlantic/Faroe", LocalDate(2023, Month.JUNE, 21))

            it("gives sunset a time") {
                torshavn.shouldHaveTime(sut(), SolarEvent.SUNSET)
            }

            it("gives civil dawn and civil dusk no time") {
                checkAll(Exhaustive.of(SolarEvent.CIVIL_DAWN, SolarEvent.CIVIL_DUSK)) { event ->
                    torshavn.shouldHaveNoTime(sut(), event)
                }
            }
        }

        context("when the sun gets 6° but never 12° below the horizon") {
            val edinburgh = Place(55.95, -3.19, "Europe/London", LocalDate(2023, Month.JUNE, 21))

            it("gives civil dawn and civil dusk a time") {
                checkAll(Exhaustive.of(SolarEvent.CIVIL_DAWN, SolarEvent.CIVIL_DUSK)) { event ->
                    edinburgh.shouldHaveTime(sut(), event)
                }
            }

            it("gives nautical dawn and nautical dusk no time") {
                checkAll(Exhaustive.of(SolarEvent.NAUTICAL_DAWN, SolarEvent.NAUTICAL_DUSK)) { event ->
                    edinburgh.shouldHaveNoTime(sut(), event)
                }
            }
        }

        context("when the sun stays more than 6° below the horizon all day") {
            val placesBelowSixDegrees = Exhaustive.of(
                Place(74.50, 19.00, "Arctic/Longyearbyen", LocalDate(2023, Month.DECEMBER, 21)),
                Place(-75.58, -26.66, "Etc/UTC", LocalDate(2023, Month.JUNE, 21)),
            )

            it("gives civil dawn, sunrise, sunset, and civil dusk no time") {
                val events = Exhaustive.of(
                    SolarEvent.CIVIL_DAWN,
                    SolarEvent.SUNRISE,
                    SolarEvent.SUNSET,
                    SolarEvent.CIVIL_DUSK
                )
                checkAll(placesBelowSixDegrees, events) { place, event ->
                    place.shouldHaveNoTime(sut(), event)
                }
            }

            context("when the sun gets less than 12° below the horizon") {
                it("gives nautical dawn and nautical dusk a time") {
                    val events = Exhaustive.of(SolarEvent.NAUTICAL_DAWN, SolarEvent.NAUTICAL_DUSK)
                    checkAll(placesBelowSixDegrees, events) { place, event ->
                        place.shouldHaveTime(sut(), event)
                    }
                }
            }
        }

        context("when the coordinates are at 180° of longitude") {
            it("gives the same times as at -180°") {
                checkAll(
                    Exhaustive.enum<SolarEvent>(),
                    Arb.latitude(),
                    Arb.date(),
                    Arb.timeZone()
                ) { event, latitude, date, timeZone ->
                    val east = GeodeticCoordinates(latitude.degrees, 180.degrees)
                    val west = GeodeticCoordinates(latitude.degrees, (-180).degrees)
                    withClue("$event at $latitude° on $date in $timeZone") {
                        event.calculate(sut(), east, date, timeZone) shouldBe
                            event.calculate(sut(), west, date, timeZone)
                    }
                }
            }
        }

        it("doesn't fail") {
            checkAll(
                Exhaustive.enum<SolarEvent>(),
                Arb.finiteCoordinates(),
                Arb.anyDate(),
                Arb.timeZone()
            ) { event, coordinates, date, timeZone ->
                event.calculate(sut(), coordinates, date, timeZone)
            }
        }

        it("gives the same times on every call") {
            checkAll(
                Exhaustive.enum<SolarEvent>(),
                Arb.coordinates(),
                Arb.date(),
                Arb.timeZone()
            ) { event, coordinates, date, timeZone ->
                val subject = sut()
                withClue("$event at $coordinates on $date in $timeZone") {
                    event.calculate(subject, coordinates, date, timeZone) shouldBe
                        event.calculate(subject, coordinates, date, timeZone)
                }
            }
        }
    }
})

/**
 * Solar event, with the altitude in degrees at which it occurs, the [SolarCalculator] function that
 * calculates it, and its time in [ReferenceTimes].
 */
private enum class SolarEvent(
    val altitude: Double,
    val calculate: SolarCalculator.(Coordinates, LocalDate, TimeZone) -> LocalTime?,
    val referenceTime: (ReferenceTimes) -> LocalTime?,
) {
    ASTRONOMICAL_DAWN(-18.0, SolarCalculator::getAstronomicalDawn, ReferenceTimes::astronomicalDawn),
    NAUTICAL_DAWN(-12.0, SolarCalculator::getNauticalDawn, ReferenceTimes::nauticalDawn),
    CIVIL_DAWN(-6.0, SolarCalculator::getCivilDawn, ReferenceTimes::civilDawn),
    SUNRISE(-0.833, SolarCalculator::getSunrise, ReferenceTimes::sunrise),
    SUNSET(-0.833, SolarCalculator::getSunset, ReferenceTimes::sunset),
    CIVIL_DUSK(-6.0, SolarCalculator::getCivilDusk, ReferenceTimes::civilDusk),
    NAUTICAL_DUSK(-12.0, SolarCalculator::getNauticalDusk, ReferenceTimes::nauticalDusk),
    ASTRONOMICAL_DUSK(-18.0, SolarCalculator::getAstronomicalDusk, ReferenceTimes::astronomicalDusk),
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

/**
 * Asserts that [calculator] calculates a time for [event] at this place.
 */
private fun Place.shouldHaveTime(calculator: SolarCalculator, event: SolarEvent) {
    withClue("$this: $event") {
        event.calculate(calculator, coordinates, date, timeZone).shouldNotBeNull()
    }
}

/**
 * Asserts that [calculator] calculates no time for [event] at this place.
 */
private fun Place.shouldHaveNoTime(calculator: SolarCalculator, event: SolarEvent) {
    withClue("$this: $event") {
        event.calculate(calculator, coordinates, date, timeZone).shouldBeNull()
    }
}

private val ReferenceTimes.latitude: Double
    get() = coordinates.latitude.inDegrees().magnitude

/**
 * Returns the time zone's UTC offset at the start of the date, or `null` if the time zone skipped
 * the date.
 */
private fun ReferenceTimes.utcOffsetAtStartOfDate(): UtcOffset? =
    lowestSunAltitude?.let { timeZone.offsetAt(date.atStartOfDayIn(timeZone)) }

private fun ReferenceTimes.utcOffsetAtStartOfNextDate(): UtcOffset {
    val nextDate = date + DatePeriod(days = 1)
    return timeZone.offsetAt(nextDate.atStartOfDayIn(timeZone))
}

/**
 * Returns whether the sun's lowest and highest altitude on the date are both more than
 * [MIN_ALTITUDE_CLEARANCE_DEGREES] from [event]'s altitude, or `true` if the time zone skipped the
 * date.
 */
private fun ReferenceTimes.clears(event: SolarEvent): Boolean {
    val lowest = lowestSunAltitude ?: return true
    val highest = checkNotNull(highestSunAltitude)
    return minOf(abs(event.altitude - lowest), abs(event.altitude - highest)) > MIN_ALTITUDE_CLEARANCE_DEGREES
}

/**
 * Returns each event of each of these references whose angle the sun's altitude clears, paired
 * with its reference.
 */
private fun List<ReferenceTimes>.clearEvents(): List<Pair<ReferenceTimes, SolarEvent>> =
    flatMap { reference -> SolarEvent.entries.filter { reference.clears(it) }.map { reference to it } }

/**
 * Asserts that the time of [event] that [calculator] calculates at [coordinates] on this
 * reference's date and in its time zone is within [tolerance] of this reference's time, or that
 * both are `null`.
 */
private fun ReferenceTimes.shouldMatchCalculatedTimeWithin(
    calculator: SolarCalculator,
    event: SolarEvent,
    tolerance: Duration,
    coordinates: Coordinates = this.coordinates,
) {
    withClue("$place on $date in $timeZone: $event") {
        event.calculate(calculator, coordinates, date, timeZone).shouldBeWithin(tolerance, event.referenceTime(this))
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

/**
 * Smallest difference in degrees between an event's altitude and the sun's lowest or highest
 * altitude that day for which the accuracy tests check the event.
 */
private const val MIN_ALTITUDE_CLEARANCE_DEGREES = 1.0

private const val SECONDS_PER_HOUR = 3600
private const val SECONDS_PER_DAY = 86400

/**
 * Largest UTC offset that a time zone can have.
 */
private const val MAX_UTC_OFFSET_SECONDS = 18 * SECONDS_PER_HOUR
