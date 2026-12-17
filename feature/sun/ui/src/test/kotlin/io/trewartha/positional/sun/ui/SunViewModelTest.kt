package io.trewartha.positional.sun.ui

import app.cash.turbine.test
import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.shouldBe
import io.kotest.property.Arb
import io.kotest.property.Exhaustive
import io.kotest.property.PropertyContext
import io.kotest.property.arbitrary.bind
import io.kotest.property.arbitrary.constant
import io.kotest.property.arbitrary.kotlinInstant
import io.kotest.property.arbitrary.localTime
import io.kotest.property.arbitrary.map
import io.kotest.property.assume
import io.kotest.property.checkAll
import io.kotest.property.exhaustive.enum
import io.trewartha.positional.core.measurement.Coordinates
import io.trewartha.positional.core.measurement.geodeticCoordinates
import io.trewartha.positional.core.test.FakeClock
import io.trewartha.positional.core.test.date
import io.trewartha.positional.core.test.timeZone
import io.trewartha.positional.core.ui.State
import io.trewartha.positional.location.Location
import io.trewartha.positional.location.Locator
import io.trewartha.positional.location.TestLocator
import io.trewartha.positional.sun.SolarTimesRepository
import io.trewartha.positional.sun.TestSolarTimesRepository
import io.trewartha.positional.sun.TestSolarTimesRepository.Event
import kotlin.time.Clock
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import kotlinx.datetime.toKotlinLocalTime
import kotlinx.datetime.toLocalDateTime

class SunViewModelTest : DescribeSpec({

    fun PropertyContext.sut(
        clock: Clock = FakeClock(Arb.kotlinInstant().bind()),
        locator: Locator = TestLocator(),
        solarTimesRepository: SolarTimesRepository = TestSolarTimesRepository(),
        timeZone: TimeZone = Arb.timeZone().bind(),
    ): SunViewModel = SunViewModel(clock, locator, solarTimesRepository) { timeZone }

    describe("today's date") {
        context("when the locator hasn't emitted a location") {
            it("is the clock's date in the time zone") {
                checkAll(ITERATIONS, Arb.kotlinInstant(), Arb.timeZone()) { now, timeZone ->
                    val subject = sut(clock = FakeClock(now), timeZone = timeZone)

                    subject.state.value.todaysDate shouldBe now.toLocalDateTime(timeZone).date
                }
            }
        }

        context("when the locator has emitted a location") {
            it("is the clock's date in the time zone") {
                checkAll(ITERATIONS, Arb.kotlinInstant(), Arb.timeZone()) { now, timeZone ->
                    val locator = TestLocator()
                    val subject = sut(clock = FakeClock(now), locator = locator, timeZone = timeZone)
                    subject.state.test {
                        awaitItem() // Before the location

                        locator.setLocation(Arb.location().bind())

                        awaitItem().todaysDate shouldBe now.toLocalDateTime(timeZone).date
                    }
                }
            }
        }
    }

    describe("the selected date") {
        context("when no date has been selected") {
            context("when the locator hasn't emitted a location") {
                it("is today's date") {
                    checkAll(ITERATIONS, Arb.kotlinInstant(), Arb.timeZone()) { now, timeZone ->
                        val subject = sut(clock = FakeClock(now), timeZone = timeZone)

                        subject.state.value.selectedDate shouldBe now.toLocalDateTime(timeZone).date
                    }
                }
            }

            context("when the locator has emitted a location") {
                it("is today's date") {
                    checkAll(ITERATIONS, Arb.kotlinInstant(), Arb.timeZone()) { now, timeZone ->
                        val locator = TestLocator()
                        val subject = sut(clock = FakeClock(now), locator = locator, timeZone = timeZone)
                        subject.state.test {
                            awaitItem() // Before the location

                            locator.setLocation(Arb.location().bind())

                            awaitItem().selectedDate shouldBe now.toLocalDateTime(timeZone).date
                        }
                    }
                }
            }
        }
    }

    describe("selecting a date") {
        context("when the locator has emitted a location") {
            it("makes it the selected date") {
                checkAll(ITERATIONS, Arb.date()) { date ->
                    val now = Arb.kotlinInstant().bind()
                    val timeZone = Arb.timeZone().bind()
                    assume(date != now.toLocalDateTime(timeZone).date)
                    val locator = TestLocator()
                    val subject = sut(clock = FakeClock(now), locator = locator, timeZone = timeZone)
                    subject.state.test {
                        awaitItem() // Before the location
                        locator.setLocation(Arb.location().bind())
                        awaitItem() // Today's state

                        subject.onSelectedDateChange(date)

                        awaitItem().selectedDate shouldBe date
                    }
                }
            }
        }
    }

    describe("selecting the previous day") {
        context("when the locator has emitted a location") {
            it("moves the selected date back one day") {
                checkAll(ITERATIONS, Arb.kotlinInstant(), Arb.timeZone()) { now, timeZone ->
                    val locator = TestLocator()
                    val subject = sut(clock = FakeClock(now), locator = locator, timeZone = timeZone)
                    subject.state.test {
                        awaitItem() // Before the location
                        locator.setLocation(Arb.location().bind())
                        awaitItem() // Today's state

                        subject.onSelectedDateDecrement()

                        awaitItem().selectedDate shouldBe now.toLocalDateTime(timeZone).date - DatePeriod(days = 1)
                    }
                }
            }
        }
    }

    describe("selecting the next day") {
        context("when the locator has emitted a location") {
            it("moves the selected date forward one day") {
                checkAll(ITERATIONS, Arb.kotlinInstant(), Arb.timeZone()) { now, timeZone ->
                    val locator = TestLocator()
                    val subject = sut(clock = FakeClock(now), locator = locator, timeZone = timeZone)
                    subject.state.test {
                        awaitItem() // Before the location
                        locator.setLocation(Arb.location().bind())
                        awaitItem() // Today's state

                        subject.onSelectedDateIncrement()

                        awaitItem().selectedDate shouldBe now.toLocalDateTime(timeZone).date + DatePeriod(days = 1)
                    }
                }
            }
        }
    }

    describe("selecting today") {
        context("when the locator has emitted a location") {
            context("when another date is selected") {
                it("makes today the selected date") {
                    checkAll(ITERATIONS, Arb.date()) { otherDate ->
                        val now = Arb.kotlinInstant().bind()
                        val timeZone = Arb.timeZone().bind()
                        val today = now.toLocalDateTime(timeZone).date
                        assume(otherDate != today)
                        val locator = TestLocator()
                        val subject = sut(clock = FakeClock(now), locator = locator, timeZone = timeZone)
                        subject.state.test {
                            awaitItem() // Before the location
                            locator.setLocation(Arb.location().bind())
                            awaitItem() // Today's state
                            subject.onSelectedDateChange(otherDate)
                            awaitItem() // The other date's state

                            subject.onSelectedDateChangedToToday()

                            awaitItem().selectedDate shouldBe today
                        }
                    }
                }
            }
        }
    }

    describe("the solar times") {
        context("when the locator hasn't emitted a location") {
            it("are loading") {
                checkAll(Exhaustive.enum<Event>()) { event ->
                    sut().state.value.time(event) shouldBe State.Loading
                }
            }
        }

        context("when the locator has emitted a location") {
            it("are the repository's times at the location on today's date in the time zone") {
                checkAll(
                    ITERATIONS,
                    Exhaustive.enum<Event>(),
                    Arb.geodeticCoordinates(),
                    Arb.timeZone()
                ) { event, coordinates, timeZone ->
                    val now = Arb.kotlinInstant().bind()
                    val time = Arb.time().bind()
                    val repository = TestSolarTimesRepository()
                    repository.setTime(event, coordinates, now.toLocalDateTime(timeZone).date, timeZone, time)
                    val locator = TestLocator()
                    val subject = sut(
                        clock = FakeClock(now),
                        locator = locator,
                        solarTimesRepository = repository,
                        timeZone = timeZone
                    )
                    subject.state.test {
                        awaitItem() // Before the location

                        locator.setLocation(Arb.location(Arb.constant(coordinates)).bind())

                        awaitItem().time(event) shouldBe State.Loaded(time)
                    }
                }
            }

            context("when the repository has no time for an event") {
                it("is loaded without a time") {
                    checkAll(Exhaustive.enum<Event>()) { event ->
                        val locator = TestLocator()
                        val subject = sut(locator = locator)
                        subject.state.test {
                            awaitItem() // Before the location

                            locator.setLocation(Arb.location().bind())

                            awaitItem().time(event) shouldBe State.Loaded(null)
                        }
                    }
                }
            }

            context("when another date is selected") {
                it("are the repository's times at the location on that date in the time zone") {
                    checkAll(ITERATIONS, Exhaustive.enum<Event>(), Arb.date()) { event, date ->
                        val now = Arb.kotlinInstant().bind()
                        val timeZone = Arb.timeZone().bind()
                        assume(date != now.toLocalDateTime(timeZone).date)
                        val coordinates = Arb.geodeticCoordinates().bind()
                        val time = Arb.time().bind()
                        val repository = TestSolarTimesRepository()
                        repository.setTime(event, coordinates, date, timeZone, time)
                        val locator = TestLocator()
                        val subject = sut(
                            clock = FakeClock(now),
                            locator = locator,
                            solarTimesRepository = repository,
                            timeZone = timeZone
                        )
                        subject.state.test {
                            awaitItem() // Before the location
                            locator.setLocation(Arb.location(Arb.constant(coordinates)).bind())
                            awaitItem() // Today's state

                            subject.onSelectedDateChange(date)

                            awaitItem().time(event) shouldBe State.Loaded(time)
                        }
                    }
                }
            }
        }
    }
})

/**
 * Returns this state's time of [event].
 */
private fun SunState.time(event: Event): State<LocalTime?, Nothing> =
    when (event) {
        Event.ASTRONOMICAL_DAWN -> astronomicalDawn
        Event.NAUTICAL_DAWN -> nauticalDawn
        Event.CIVIL_DAWN -> civilDawn
        Event.SUNRISE -> sunrise
        Event.SUNSET -> sunset
        Event.CIVIL_DUSK -> civilDusk
        Event.NAUTICAL_DUSK -> nauticalDusk
        Event.ASTRONOMICAL_DUSK -> astronomicalDusk
    }

/**
 * Returns an [Arb] of locations with any timestamp and coordinates from [coordinates].
 */
private fun Arb.Companion.location(coordinates: Arb<Coordinates> = Arb.geodeticCoordinates()): Arb<Location> =
    Arb.bind(Arb.kotlinInstant(), coordinates, ::Location)

private fun Arb.Companion.time(): Arb<LocalTime> = Arb.localTime().map { it.toKotlinLocalTime() }

/**
 * Iterations of each property test. Each one creates a ViewModel and collects its state, so the
 * default of 1,000 would make the spec slow.
 */
private const val ITERATIONS = 100
