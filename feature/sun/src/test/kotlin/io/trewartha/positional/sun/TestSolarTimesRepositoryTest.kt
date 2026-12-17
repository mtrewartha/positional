package io.trewartha.positional.sun

import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import io.kotest.property.Exhaustive
import io.kotest.property.checkAll
import io.kotest.property.exhaustive.enum
import io.trewartha.positional.core.measurement.Coordinates
import io.trewartha.positional.core.measurement.randomGeodeticCoordinates
import io.trewartha.positional.sun.TestSolarTimesRepository.Event
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.Month
import kotlinx.datetime.TimeZone

class TestSolarTimesRepositoryTest : DescribeSpec({

    fun sut() = TestSolarTimesRepository()

    describe("getting an event's time") {
        context("when no time has been set") {
            it("returns null") {
                checkAll(Exhaustive.enum<Event>()) { event ->
                    val subject = sut()
                    subject.getTime(event, randomGeodeticCoordinates(), DATE, TimeZone.UTC).shouldBeNull()
                }
            }
        }

        context("when a time has been set") {
            it("returns the time") {
                checkAll(Exhaustive.enum<Event>()) { event ->
                    val subject = sut()
                    val coordinates = randomGeodeticCoordinates()
                    val time = LocalTime(1, 2, 3)
                    subject.setTime(event, coordinates, DATE, TimeZone.UTC, time)
                    subject.getTime(event, coordinates, DATE, TimeZone.UTC).shouldBe(time)
                }
            }

            context("when it has been set to null") {
                it("returns null") {
                    checkAll(Exhaustive.enum<Event>()) { event ->
                        val subject = sut()
                        val coordinates = randomGeodeticCoordinates()
                        subject.setTime(event, coordinates, DATE, TimeZone.UTC, LocalTime(1, 2, 3))
                        subject.setTime(event, coordinates, DATE, TimeZone.UTC, null)
                        subject.getTime(event, coordinates, DATE, TimeZone.UTC).shouldBeNull()
                    }
                }
            }

            context("when the time was set for another event") {
                it("returns null") {
                    checkAll(Exhaustive.enum<Event>()) { event ->
                        val subject = sut()
                        val coordinates = randomGeodeticCoordinates()
                        for (otherEvent in Event.entries - event) {
                            subject.setTime(otherEvent, coordinates, DATE, TimeZone.UTC, LocalTime(1, 2, 3))
                        }
                        subject.getTime(event, coordinates, DATE, TimeZone.UTC).shouldBeNull()
                    }
                }
            }

            context("when the time was set for another date") {
                it("returns null") {
                    checkAll(Exhaustive.enum<Event>()) { event ->
                        val subject = sut()
                        val coordinates = randomGeodeticCoordinates()
                        subject.setTime(event, coordinates, DATE, TimeZone.UTC, LocalTime(1, 2, 3))
                        subject.getTime(event, coordinates, LocalDate(2000, Month.JANUARY, 2), TimeZone.UTC)
                            .shouldBeNull()
                    }
                }
            }

            context("when the time was set for another time zone") {
                it("returns null") {
                    checkAll(Exhaustive.enum<Event>()) { event ->
                        val subject = sut()
                        val coordinates = randomGeodeticCoordinates()
                        subject.setTime(event, coordinates, DATE, TimeZone.UTC, LocalTime(1, 2, 3))
                        subject.getTime(event, coordinates, DATE, TimeZone.of("Europe/Paris")).shouldBeNull()
                    }
                }
            }
        }
    }
})

private val DATE = LocalDate(2000, Month.JANUARY, 1)

/**
 * Returns the time that the [SolarTimesRepository] function for [event] gives.
 */
private fun SolarTimesRepository.getTime(
    event: Event,
    coordinates: Coordinates,
    date: LocalDate,
    timeZone: TimeZone
): LocalTime? =
    when (event) {
        Event.ASTRONOMICAL_DAWN -> getAstronomicalDawn(coordinates, date, timeZone)
        Event.NAUTICAL_DAWN -> getNauticalDawn(coordinates, date, timeZone)
        Event.CIVIL_DAWN -> getCivilDawn(coordinates, date, timeZone)
        Event.SUNRISE -> getSunrise(coordinates, date, timeZone)
        Event.SUNSET -> getSunset(coordinates, date, timeZone)
        Event.CIVIL_DUSK -> getCivilDusk(coordinates, date, timeZone)
        Event.NAUTICAL_DUSK -> getNauticalDusk(coordinates, date, timeZone)
        Event.ASTRONOMICAL_DUSK -> getAstronomicalDusk(coordinates, date, timeZone)
    }
