package io.trewartha.positional.settings

import app.cash.turbine.test
import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.shouldBe
import io.kotest.property.Arb
import io.kotest.property.Exhaustive
import io.kotest.property.PropertyContext
import io.kotest.property.checkAll
import io.kotest.property.exhaustive.enum
import io.trewartha.positional.core.measurement.Units
import io.trewartha.positional.core.test.checkExample
import kotlinx.coroutines.flow.first

class TestSettingsRepositoryTest : DescribeSpec({

    fun PropertyContext.sut(
        initialSettings: Settings = Arb.settings().bind(),
    ): SettingsRepository = TestSettingsRepository(initialSettings)

    describe("the settings flow") {
        context("when no initial settings are given") {
            it("emits the default settings") {
                checkExample {
                    TestSettingsRepository().settings.first().shouldBe(
                        Settings(
                            compassMode = CompassMode.TRUE_NORTH,
                            compassNorthVibration = CompassNorthVibration.MEDIUM,
                            coordinatesFormat = CoordinatesFormat.DD,
                            locationAccuracyVisibility = LocationAccuracyVisibility.SHOW,
                            theme = Theme.DEVICE,
                            units = Units.IMPERIAL,
                        )
                    )
                }
            }
        }

        context("when initial settings are given") {
            it("emits the initial settings") {
                checkAll(Arb.settings()) { initialSettings ->
                    sut(initialSettings = initialSettings).settings.first().shouldBe(initialSettings)
                }
            }
        }

        context("when a setting changes") {
            it("emits the new settings") {
                checkExample {
                    val initialSettings = Arb.settings().bind().copy(theme = Theme.LIGHT)
                    val subject = sut(initialSettings = initialSettings)
                    subject.settings.test {
                        awaitItem()

                        subject.setTheme(Theme.DARK)

                        awaitItem().shouldBe(initialSettings.copy(theme = Theme.DARK))
                    }
                }
            }
        }

        context("when a setting is set to its current value") {
            it("doesn't emit again") {
                checkAll(Arb.settings()) { initialSettings ->
                    val subject = sut(initialSettings = initialSettings)
                    subject.settings.test {
                        awaitItem()

                        subject.setTheme(initialSettings.theme)

                        expectNoEvents()
                    }
                }
            }
        }
    }

    describe("setting the compass mode") {
        it("changes only the compass mode") {
            checkAll(Arb.settings(), Exhaustive.enum<CompassMode>()) { initialSettings, compassMode ->
                val subject = sut(initialSettings = initialSettings)

                subject.setCompassMode(compassMode)

                subject.settings.first().shouldBe(initialSettings.copy(compassMode = compassMode))
            }
        }
    }

    describe("setting the compass north vibration") {
        it("changes only the compass north vibration") {
            checkAll(Arb.settings(), Exhaustive.enum<CompassNorthVibration>()) {
                    initialSettings, compassNorthVibration ->
                val subject = sut(initialSettings = initialSettings)

                subject.setCompassNorthVibration(compassNorthVibration)

                subject.settings.first().shouldBe(initialSettings.copy(compassNorthVibration = compassNorthVibration))
            }
        }
    }

    describe("setting the coordinates format") {
        it("changes only the coordinates format") {
            checkAll(Arb.settings(), Exhaustive.enum<CoordinatesFormat>()) { initialSettings, coordinatesFormat ->
                val subject = sut(initialSettings = initialSettings)

                subject.setCoordinatesFormat(coordinatesFormat)

                subject.settings.first().shouldBe(initialSettings.copy(coordinatesFormat = coordinatesFormat))
            }
        }
    }

    describe("setting the location accuracy visibility") {
        it("changes only the location accuracy visibility") {
            checkAll(Arb.settings(), Exhaustive.enum<LocationAccuracyVisibility>()) { initialSettings, visibility ->
                val subject = sut(initialSettings = initialSettings)

                subject.setLocationAccuracyVisibility(visibility)

                subject.settings.first().shouldBe(initialSettings.copy(locationAccuracyVisibility = visibility))
            }
        }
    }

    describe("setting the theme") {
        it("changes only the theme") {
            checkAll(Arb.settings(), Exhaustive.enum<Theme>()) { initialSettings, theme ->
                val subject = sut(initialSettings = initialSettings)

                subject.setTheme(theme)

                subject.settings.first().shouldBe(initialSettings.copy(theme = theme))
            }
        }
    }

    describe("setting the units") {
        it("changes only the units") {
            checkAll(Arb.settings(), Exhaustive.enum<Units>()) { initialSettings, units ->
                val subject = sut(initialSettings = initialSettings)

                subject.setUnits(units)

                subject.settings.first().shouldBe(initialSettings.copy(units = units))
            }
        }
    }
})
