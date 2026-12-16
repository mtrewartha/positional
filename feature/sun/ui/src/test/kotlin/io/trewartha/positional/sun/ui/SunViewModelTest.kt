package io.trewartha.positional.sun.ui

import app.cash.turbine.test
import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import io.trewartha.positional.core.measurement.Coordinates
import io.trewartha.positional.core.measurement.GeodeticCoordinates
import io.trewartha.positional.core.measurement.degrees
import io.trewartha.positional.core.test.FakeClock
import io.trewartha.positional.core.ui.State
import io.trewartha.positional.location.Location
import io.trewartha.positional.location.TestLocator
import io.trewartha.positional.sun.SolarCalculator
import kotlin.time.Clock
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.Month
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.minus
import kotlinx.datetime.plus

class SunViewModelTest : DescribeSpec({

    fun sut(
        clock: Clock,
        locator: TestLocator = TestLocator(),
    ): SunViewModel = SunViewModel(clock, locator)

    describe("today's date") {
        context("just after initialization") {
            it("is the current date") {
                val today = LocalDate(2024, Month.JANUARY, 1)
                val clock = FakeClock(today.atStartOfDayIn(TimeZone.currentSystemDefault()))
                sut(clock = clock).state.value.todaysDate.shouldBe(today)
            }
        }

        context("when the locator has emitted a location") {
            it("is the current date") {
                val today = LocalDate(2024, Month.JANUARY, 1)
                val clock = FakeClock(today.atStartOfDayIn(TimeZone.currentSystemDefault()))
                val locator = TestLocator()
                val subject = sut(clock = clock, locator = locator)
                subject.state.test {
                    awaitItem() // Ignore the current state
                    locator.setLocation(
                        Location(
                            today.atStartOfDayIn(TimeZone.currentSystemDefault()),
                            GeodeticCoordinates(0.degrees, 0.degrees)
                        )
                    )

                    awaitItem().todaysDate.shouldBe(today)
                }
            }
        }
    }

    describe("the selected date") {
        context("just after initialization") {
            it("matches today's date") {
                val today = LocalDate(2024, Month.JANUARY, 1)
                val clock = FakeClock(today.atStartOfDayIn(TimeZone.currentSystemDefault()))
                val subject = sut(clock = clock)
                subject.state.value.selectedDate.shouldBe(subject.state.value.todaysDate)
            }
        }

        context("when the locator has emitted a location") {
            it("matches today's date") {
                val today = LocalDate(2024, Month.JANUARY, 1)
                val clock = FakeClock(today.atStartOfDayIn(TimeZone.currentSystemDefault()))
                val locator = TestLocator()
                val subject = sut(clock = clock, locator = locator)
                subject.state.test {
                    awaitItem() // Ignore the current state
                    locator.setLocation(
                        Location(
                            today.atStartOfDayIn(TimeZone.currentSystemDefault()),
                            GeodeticCoordinates(0.degrees, 0.degrees)
                        )
                    )

                    val result = awaitItem()
                    result.selectedDate.shouldBe(result.todaysDate)
                }
            }

            context("when the user selects a new date") {
                it("is updated to the new date") {
                    val today = LocalDate(2024, Month.JANUARY, 1)
                    val clock = FakeClock(today.atStartOfDayIn(TimeZone.currentSystemDefault()))
                    val locator = TestLocator()
                    val subject = sut(
                        clock = clock,
                        locator = locator,
                    )
                    val coordinates = GeodeticCoordinates(0.degrees, 0.degrees)
                    val expectedSelectedDate = today + DatePeriod(days = 1)
                    subject.state.test {
                        awaitItem() // Ignore the current state
                        locator.setLocation(
                            Location(
                                today.atStartOfDayIn(TimeZone.currentSystemDefault()),
                                coordinates
                            )
                        )
                        awaitItem()

                        subject.onAction(SunAction.SelectDate(expectedSelectedDate))

                        awaitItem().selectedDate.shouldBe(expectedSelectedDate)
                    }
                }
            }

            context("when the user decrements the date") {
                it("moves back by one day") {
                    val today = LocalDate(2024, Month.JANUARY, 1)
                    val clock = FakeClock(today.atStartOfDayIn(TimeZone.currentSystemDefault()))
                    val locator = TestLocator()
                    val subject = sut(
                        clock = clock,
                        locator = locator,
                    )
                    val coordinates = GeodeticCoordinates(0.degrees, 0.degrees)
                    subject.state.test {
                        awaitItem() // Ignore the current state
                        locator.setLocation(
                            Location(
                                today.atStartOfDayIn(TimeZone.currentSystemDefault()),
                                coordinates
                            )
                        )
                        awaitItem()

                        subject.onAction(SunAction.SelectPreviousDay)

                        awaitItem().selectedDate.shouldBe(today - DatePeriod(days = 1))
                    }
                }
            }

            context("when the user increments the date") {
                it("moves forward by one day") {
                    val today = LocalDate(2024, Month.JANUARY, 1)
                    val clock = FakeClock(today.atStartOfDayIn(TimeZone.currentSystemDefault()))
                    val locator = TestLocator()
                    val subject = sut(
                        clock = clock,
                        locator = locator,
                    )
                    val coordinates = GeodeticCoordinates(0.degrees, 0.degrees)
                    subject.state.test {
                        awaitItem() // Ignore the current state
                        locator.setLocation(
                            Location(
                                today.atStartOfDayIn(TimeZone.currentSystemDefault()),
                                coordinates
                            )
                        )
                        awaitItem()

                        subject.onAction(SunAction.SelectNextDay)

                        awaitItem().selectedDate.shouldBe(today + DatePeriod(days = 1))
                    }
                }
            }

            context("when the user has selected a different date") {
                context("when the user resets to today") {
                    it("is updated to today") {
                        val today = LocalDate(2024, Month.JANUARY, 1)
                        val clock = FakeClock(today.atStartOfDayIn(TimeZone.currentSystemDefault()))
                        val locator = TestLocator()
                        val subject = sut(
                            clock = clock,
                            locator = locator,
                        )
                        val coordinates = GeodeticCoordinates(0.degrees, 0.degrees)
                        subject.state.test {
                            awaitItem() // Ignore the current state
                            locator.setLocation(
                                Location(
                                    today.atStartOfDayIn(TimeZone.currentSystemDefault()),
                                    coordinates
                                )
                            )
                            awaitItem()

                            val differentDate = today + DatePeriod(days = 5)
                            subject.onAction(SunAction.SelectDate(differentDate))
                            awaitItem()

                            subject.onAction(SunAction.SelectToday)

                            awaitItem().selectedDate.shouldBe(today)
                        }
                    }
                }
            }
        }
    }

    describe("the solar times") {
        context("just after initialization") {
            it("each time is in the loading state") {
                val today = LocalDate(2024, Month.JANUARY, 1)
                val clock = FakeClock(today.atStartOfDayIn(TimeZone.currentSystemDefault()))
                val subject = sut(clock = clock)
                val times = with(subject.state.value) {
                    listOf(
                        astronomicalDawn,
                        nauticalDawn,
                        civilDawn,
                        sunrise,
                        sunset,
                        civilDusk,
                        nauticalDusk,
                        astronomicalDusk
                    )
                }
                for (time in times) time.shouldBeInstanceOf<State.Loading>()
            }
        }

        context("when the locator emits a location") {
            it("are the calculated times for that location on today's date") {
                val today = LocalDate(2024, Month.JANUARY, 1)
                val timeZone = TimeZone.currentSystemDefault()
                val clock = FakeClock(today.atStartOfDayIn(timeZone))
                val locator = TestLocator()
                val subject = sut(clock = clock, locator = locator)
                val coordinates = GeodeticCoordinates(0.degrees, 0.degrees)
                subject.state.test {
                    awaitItem() // Ignore the current state

                    locator.setLocation(Location(today.atStartOfDayIn(timeZone), coordinates))

                    awaitItem().loadedTimes() shouldBe calculatedTimes(coordinates, today, timeZone)
                }
            }

            context("when the user selects another date") {
                it("are the calculated times for that location on the new date") {
                    val today = LocalDate(2024, Month.JANUARY, 1)
                    val timeZone = TimeZone.currentSystemDefault()
                    val clock = FakeClock(today.atStartOfDayIn(timeZone))
                    val locator = TestLocator()
                    val subject = sut(clock = clock, locator = locator)
                    val coordinates = GeodeticCoordinates(0.degrees, 0.degrees)
                    val newDate = LocalDate(2024, Month.JUNE, 21)
                    subject.state.test {
                        awaitItem() // Ignore the current state
                        locator.setLocation(Location(today.atStartOfDayIn(timeZone), coordinates))
                        awaitItem()

                        subject.onAction(SunAction.SelectDate(newDate))

                        awaitItem().loadedTimes() shouldBe calculatedTimes(coordinates, newDate, timeZone)
                    }
                }
            }
        }
    }
})

/**
 * Returns the eight solar times in this state, from astronomical dawn to astronomical dusk, failing
 * if any of them isn't loaded.
 */
private fun SunState.loadedTimes(): List<LocalTime?> =
    listOf(
        astronomicalDawn,
        nauticalDawn,
        civilDawn,
        sunrise,
        sunset,
        civilDusk,
        nauticalDusk,
        astronomicalDusk
    ).map { it.shouldBeInstanceOf<State.Loaded<LocalTime?>>().dataOrNull }

/**
 * Returns the eight solar times that [SolarCalculator] gives for [coordinates] on [date] in
 * [timeZone], from astronomical dawn to astronomical dusk.
 */
private fun calculatedTimes(
    coordinates: Coordinates,
    date: LocalDate,
    timeZone: TimeZone
): List<LocalTime?> =
    with(SolarCalculator) {
        listOf(
            getAstronomicalDawn(coordinates, date, timeZone),
            getNauticalDawn(coordinates, date, timeZone),
            getCivilDawn(coordinates, date, timeZone),
            getSunrise(coordinates, date, timeZone),
            getSunset(coordinates, date, timeZone),
            getCivilDusk(coordinates, date, timeZone),
            getNauticalDusk(coordinates, date, timeZone),
            getAstronomicalDusk(coordinates, date, timeZone)
        )
    }
