package io.trewartha.positional.location.ui

import app.cash.turbine.ReceiveTurbine
import app.cash.turbine.test
import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import io.kotest.property.Arb
import io.kotest.property.checkAll
import io.trewartha.positional.core.measurement.Units
import io.trewartha.positional.core.test.checkExample
import io.trewartha.positional.core.ui.State
import io.trewartha.positional.location.Location
import io.trewartha.positional.location.TestLocator
import io.trewartha.positional.location.randomLocation
import io.trewartha.positional.settings.CoordinatesFormat
import io.trewartha.positional.settings.LocationAccuracyVisibility
import io.trewartha.positional.settings.TestSettingsRepository
import io.trewartha.positional.settings.settings

class LocationViewModelTest : DescribeSpec({

    fun sut(
        locator: TestLocator = TestLocator(),
        settings: TestSettingsRepository = TestSettingsRepository(),
    ): LocationViewModel = LocationViewModel(locator, settings)

    describe("the location state") {
        context("just after initialization") {
            it("is loading") {
                sut().location.value.shouldBe(State.Loading)
            }
        }

        context("when the locator emits a location") {
            it("becomes loaded with the emitted location") {
                val locator = TestLocator()
                val expectedLocation = randomLocation()
                sut(locator = locator).location.test {
                    awaitItem().shouldBe(State.Loading)

                    locator.setLocation(expectedLocation)

                    val state = awaitItem()
                    state.shouldBeInstanceOf<State.Loaded<Location>>()
                    state.data.shouldBe(expectedLocation)
                }
            }

            context("when the location changes") {
                it("is updated with the new location") {
                    val locator = TestLocator()
                    val subject = sut(locator = locator)
                    val expectedLocation = randomLocation()
                    subject.location.test {
                        awaitItem().shouldBe(State.Loading)
                        locator.setLocation(randomLocation())
                        awaitItem()

                        locator.setLocation(expectedLocation)

                        val state = awaitItem()
                        state.shouldBeInstanceOf<State.Loaded<Location>>()
                        state.data.shouldBe(expectedLocation)
                    }
                }
            }
        }
    }

    describe("the settings state") {
        context("just after initialization") {
            it("is loading") {
                sut().settings.value.shouldBe(State.Loading)
            }
        }

        context("when the repository has emitted the settings") {
            it("becomes loaded with the correct values") {
                checkAll(ITERATIONS, Arb.settings()) { settings ->
                    sut(settings = TestSettingsRepository(settings)).settings.test {
                        awaitLoaded().shouldBe(
                            Settings(
                                coordinatesFormat = settings.coordinatesFormat,
                                units = settings.units,
                                accuracyVisibility = settings.locationAccuracyVisibility,
                            )
                        )
                    }
                }
            }

            context("when the coordinates format changes") {
                it("is updated with the new coordinates format") {
                    checkExample {
                        val settings = TestSettingsRepository(
                            Arb.settings().bind().copy(coordinatesFormat = CoordinatesFormat.DD)
                        )
                        sut(settings = settings).settings.test {
                            awaitLoaded()

                            settings.setCoordinatesFormat(CoordinatesFormat.DDM)

                            awaitLoaded().coordinatesFormat.shouldBe(CoordinatesFormat.DDM)
                        }
                    }
                }
            }

            context("when the units change") {
                it("is updated with the new units") {
                    checkExample {
                        val settings = TestSettingsRepository(
                            Arb.settings().bind().copy(units = Units.METRIC)
                        )
                        sut(settings = settings).settings.test {
                            awaitLoaded()

                            settings.setUnits(Units.IMPERIAL)

                            awaitLoaded().units.shouldBe(Units.IMPERIAL)
                        }
                    }
                }
            }

            context("when the location accuracy visibility changes") {
                it("is updated with the new visibility") {
                    checkExample {
                        val settings = TestSettingsRepository(
                            Arb.settings().bind().copy(locationAccuracyVisibility = LocationAccuracyVisibility.SHOW)
                        )
                        sut(settings = settings).settings.test {
                            awaitLoaded()

                            settings.setLocationAccuracyVisibility(LocationAccuracyVisibility.HIDE)

                            awaitLoaded().accuracyVisibility.shouldBe(LocationAccuracyVisibility.HIDE)
                        }
                    }
                }
            }
        }
    }
})

private const val ITERATIONS = 100

private suspend fun ReceiveTurbine<State<Settings, Unit>>.awaitLoaded(): Settings =
    awaitItem().dataOrNull ?: awaitLoaded()
