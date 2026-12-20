package io.trewartha.positional.location.ui

import app.cash.turbine.ReceiveTurbine
import app.cash.turbine.test
import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import io.kotest.property.Arb
import io.kotest.property.Exhaustive
import io.kotest.property.checkAll
import io.kotest.property.exhaustive.enum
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
        settingsRepository: TestSettingsRepository = TestSettingsRepository(),
    ): LocationViewModel = LocationViewModel(locator, settingsRepository)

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
                checkAll(
                    Exhaustive.enum<CoordinatesFormat>(),
                    Exhaustive.enum<Units>(),
                    Exhaustive.enum<LocationAccuracyVisibility>(),
                ) { coordinatesFormat, units, accuracyVisibility ->
                    val settings = Arb.settings().bind().copy(
                        coordinatesFormat = coordinatesFormat,
                        units = units,
                        locationAccuracyVisibility = accuracyVisibility,
                    )

                    sut(settingsRepository = TestSettingsRepository(settings)).settings.test {
                        awaitLoaded().shouldBe(
                            Settings(coordinatesFormat, units, accuracyVisibility)
                        )
                    }
                }
            }

            context("when the coordinates format changes") {
                it("is updated with the new coordinates format") {
                    checkExample {
                        val settingsRepository = TestSettingsRepository(
                            Arb.settings().bind().copy(coordinatesFormat = CoordinatesFormat.DD)
                        )
                        sut(settingsRepository = settingsRepository).settings.test {
                            awaitLoaded()

                            settingsRepository.setCoordinatesFormat(CoordinatesFormat.DDM)

                            awaitLoaded().coordinatesFormat.shouldBe(CoordinatesFormat.DDM)
                        }
                    }
                }
            }

            context("when the units change") {
                it("is updated with the new units") {
                    checkExample {
                        val settingsRepository = TestSettingsRepository(
                            Arb.settings().bind().copy(units = Units.METRIC)
                        )
                        sut(settingsRepository = settingsRepository).settings.test {
                            awaitLoaded()

                            settingsRepository.setUnits(Units.IMPERIAL)

                            awaitLoaded().units.shouldBe(Units.IMPERIAL)
                        }
                    }
                }
            }

            context("when the location accuracy visibility changes") {
                it("is updated with the new visibility") {
                    checkExample {
                        val settingsRepository = TestSettingsRepository(
                            Arb.settings().bind().copy(locationAccuracyVisibility = LocationAccuracyVisibility.SHOW)
                        )
                        sut(settingsRepository = settingsRepository).settings.test {
                            awaitLoaded()

                            settingsRepository.setLocationAccuracyVisibility(LocationAccuracyVisibility.HIDE)

                            awaitLoaded().accuracyVisibility.shouldBe(LocationAccuracyVisibility.HIDE)
                        }
                    }
                }
            }
        }
    }
})

private suspend fun ReceiveTurbine<State<Settings, Unit>>.awaitLoaded(): Settings =
    awaitItem().dataOrNull ?: awaitLoaded()
