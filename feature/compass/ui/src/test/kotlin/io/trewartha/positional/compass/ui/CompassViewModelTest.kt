package io.trewartha.positional.compass.ui

import app.cash.turbine.test
import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import io.kotest.property.Arb
import io.kotest.property.Exhaustive
import io.kotest.property.checkAll
import io.kotest.property.exhaustive.enum
import io.trewartha.positional.compass.Azimuth
import io.trewartha.positional.compass.TestCompass
import io.trewartha.positional.compass.randomAzimuth
import io.trewartha.positional.core.measurement.degrees
import io.trewartha.positional.core.test.checkExample
import io.trewartha.positional.core.ui.State
import io.trewartha.positional.location.TestLocator
import io.trewartha.positional.location.randomLocation
import io.trewartha.positional.settings.CompassMode
import io.trewartha.positional.settings.CompassNorthVibration
import io.trewartha.positional.settings.TestSettingsRepository
import io.trewartha.positional.settings.settings

class CompassViewModelTest : DescribeSpec({

    fun sut(
        compass: TestCompass? = TestCompass(),
        locator: TestLocator = TestLocator(),
        settingsRepository: TestSettingsRepository = TestSettingsRepository(),
    ): CompassViewModel = CompassViewModel(compass, locator, settingsRepository)

    describe("the state") {
        context("when compass hardware is missing") {
            it("reflects sensors missing") {
                sut(compass = null).state.value
                    .shouldBeInstanceOf<State.Failure<CompassError.SensorsMissing>>()
            }
        }

        context("when compass hardware is present") {
            context("just after initialization") {
                it("is loading") {
                    sut().state.value.shouldBeInstanceOf<State.Loading>()
                }
            }

            context("when every required input has emitted") {
                it("is loaded with the emitted values") {
                    checkAll(
                        Exhaustive.enum<CompassMode>(),
                        Exhaustive.enum<CompassNorthVibration>(),
                    ) { compassMode, compassNorthVibration ->
                        val compass = TestCompass()
                        val settings = Arb.settings().bind().copy(
                            compassMode = compassMode,
                            compassNorthVibration = compassNorthVibration,
                        )
                        val subject = sut(compass = compass, settingsRepository = TestSettingsRepository(settings))
                        val expectedAzimuth = randomAzimuth()
                        subject.state.test {
                            awaitItem().shouldBe(State.Loading)

                            compass.setAzimuth(expectedAzimuth)

                            val state = awaitItem()
                            state.shouldBeInstanceOf<State.Loaded<CompassData>>()
                            with(state.data) {
                                azimuth.shouldBe(expectedAzimuth)
                                mode.shouldBe(compassMode)
                                northVibration.shouldBe(compassNorthVibration)
                            }
                        }
                    }
                }

                context("when no location has been emitted") {
                    it("has no declination") {
                        val compass = TestCompass()
                        val subject = sut(compass = compass)
                        subject.state.test {
                            awaitItem().shouldBe(State.Loading)

                            compass.setAzimuth(Azimuth(angle = 1.degrees))

                            val result = awaitItem()
                            result.shouldBeInstanceOf<State.Loaded<CompassData>>()
                            result.data.declination.shouldBeNull()
                        }
                    }
                }

                context("when the azimuth changes") {
                    it("emits updated data with the new azimuth") {
                        val compass = TestCompass()
                        val subject = sut(compass = compass)
                        val initialAzimuth = Azimuth(angle = 1.degrees)
                        val expectedAzimuth = Azimuth(angle = 2.degrees)
                        subject.state.test {
                            awaitItem().shouldBe(State.Loading)
                            compass.setAzimuth(initialAzimuth)
                            awaitItem()

                            compass.setAzimuth(expectedAzimuth)

                            val result = awaitItem()
                            result.shouldBeInstanceOf<State.Loaded<CompassData>>()
                            result.data.azimuth.shouldBe(expectedAzimuth)
                        }
                    }
                }

                context("when the declination changes") {
                    it("emits updated data with the new declination") {
                        val compass = TestCompass()
                        val locator = TestLocator()
                        val subject = sut(compass = compass, locator = locator)
                        val expectedDeclination = 1.degrees
                        subject.state.test {
                            awaitItem().shouldBe(State.Loading)
                            compass.setAzimuth(randomAzimuth())
                            awaitItem()

                            locator.setLocation(randomLocation().copy(magneticDeclination = expectedDeclination))

                            val result = awaitItem()
                            result.shouldBeInstanceOf<State.Loaded<CompassData>>()
                            result.data.declination.shouldBe(expectedDeclination)
                        }
                    }
                }

                context("when the compass mode changes") {
                    it("emits updated data with the new mode") {
                        checkExample {
                            val compass = TestCompass()
                            val settingsRepository = TestSettingsRepository(
                                Arb.settings().bind().copy(compassMode = CompassMode.MAGNETIC_NORTH)
                            )
                            val subject = sut(compass = compass, settingsRepository = settingsRepository)
                            val expectedMode = CompassMode.TRUE_NORTH
                            subject.state.test {
                                awaitItem().shouldBe(State.Loading)
                                compass.setAzimuth(randomAzimuth())
                                awaitItem()

                                settingsRepository.setCompassMode(expectedMode)

                                val result = awaitItem()
                                result.shouldBeInstanceOf<State.Loaded<CompassData>>()
                                result.data.mode.shouldBe(expectedMode)
                            }
                        }
                    }
                }

                context("when the compass north vibration changes") {
                    it("emits updated data with the new vibration setting") {
                        checkExample {
                            val compass = TestCompass()
                            val settingsRepository = TestSettingsRepository(
                                Arb.settings().bind().copy(compassNorthVibration = CompassNorthVibration.NONE)
                            )
                            val subject = sut(compass = compass, settingsRepository = settingsRepository)
                            val expectedVibration = CompassNorthVibration.SHORT
                            subject.state.test {
                                awaitItem().shouldBe(State.Loading)
                                compass.setAzimuth(randomAzimuth())
                                awaitItem()

                                settingsRepository.setCompassNorthVibration(expectedVibration)

                                val result = awaitItem()
                                result.shouldBeInstanceOf<State.Loaded<CompassData>>()
                                result.data.northVibration.shouldBe(expectedVibration)
                            }
                        }
                    }
                }

                context("when a location with declination has been emitted") {
                    context("when a location without declination follows") {
                        it("emits updated data with null declination") {
                            val compass = TestCompass()
                            val locator = TestLocator()
                            val subject = sut(compass = compass, locator = locator)
                            subject.state.test {
                                awaitItem().shouldBe(State.Loading)
                                compass.setAzimuth(randomAzimuth())
                                awaitItem()

                                locator.setLocation(randomLocation().copy(magneticDeclination = 5.degrees))
                                awaitItem()

                                locator.setLocation(randomLocation().copy(magneticDeclination = null))

                                val result = awaitItem()
                                result.shouldBeInstanceOf<State.Loaded<CompassData>>()
                                result.data.declination.shouldBeNull()
                            }
                        }
                    }
                }
            }
        }
    }
})
