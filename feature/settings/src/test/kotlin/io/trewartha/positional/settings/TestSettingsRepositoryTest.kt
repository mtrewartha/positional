package io.trewartha.positional.settings

import app.cash.turbine.test
import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.shouldBe
import io.trewartha.positional.core.measurement.Units
import kotlinx.coroutines.flow.firstOrNull

class TestSettingsRepositoryTest : DescribeSpec({

    fun sut() = TestSettingsRepository()

    describe("the compass mode flow") {
        context("when two different values are set in sequence") {
            it("only the last set value is emitted") {
                val subject = sut()
                subject.setCompassMode(CompassMode.MAGNETIC_NORTH)
                subject.setCompassMode(CompassMode.TRUE_NORTH)
                subject.compassMode.firstOrNull().shouldBe(CompassMode.TRUE_NORTH)
            }
        }

        context("when a value is set") {
            it("emits the set value") {
                val subject = sut()
                subject.compassMode.test {
                    val compassMode = randomCompassMode()
                    subject.setCompassMode(compassMode)
                    awaitItem().shouldBe(compassMode)
                }
            }
        }

        context("when the same value is set twice") {
            it("only emits once") {
                val subject = sut()
                subject.compassMode.test {
                    val compassMode = randomCompassMode()
                    subject.setCompassMode(compassMode)
                    awaitItem().shouldBe(compassMode)
                    subject.setCompassMode(compassMode)
                    expectNoEvents()
                }
            }
        }
    }

    describe("the compass north vibration flow") {
        context("when two different values are set in sequence") {
            it("only the last set value is emitted") {
                val subject = sut()
                subject.setCompassNorthVibration(CompassNorthVibration.NONE)
                subject.setCompassNorthVibration(CompassNorthVibration.SHORT)
                subject.compassNorthVibration.firstOrNull().shouldBe(CompassNorthVibration.SHORT)
            }
        }

        context("when a value is set") {
            it("emits the set value") {
                val subject = sut()
                subject.compassNorthVibration.test {
                    val compassNorthVibration = randomCompassNorthVibration()
                    subject.setCompassNorthVibration(compassNorthVibration)
                    awaitItem().shouldBe(compassNorthVibration)
                }
            }
        }

        context("when the same value is set twice") {
            it("only emits once") {
                val subject = sut()
                subject.compassNorthVibration.test {
                    val compassNorthVibration = randomCompassNorthVibration()
                    subject.setCompassNorthVibration(compassNorthVibration)
                    awaitItem().shouldBe(compassNorthVibration)
                    subject.setCompassNorthVibration(compassNorthVibration)
                    expectNoEvents()
                }
            }
        }
    }

    describe("the coordinates format flow") {
        context("when two different values are set in sequence") {
            it("only the last set value is emitted") {
                val subject = sut()
                subject.setCoordinatesFormat(CoordinatesFormat.DD)
                subject.setCoordinatesFormat(CoordinatesFormat.DDM)
                subject.coordinatesFormat.firstOrNull().shouldBe(CoordinatesFormat.DDM)
            }
        }

        context("when a value is set") {
            it("emits the set value") {
                val subject = sut()
                subject.coordinatesFormat.test {
                    val coordinatesFormat = randomCoordinatesFormat()
                    subject.setCoordinatesFormat(coordinatesFormat)
                    awaitItem().shouldBe(coordinatesFormat)
                }
            }
        }

        context("when the same value is set twice") {
            it("only emits once") {
                val subject = sut()
                subject.coordinatesFormat.test {
                    val coordinatesFormat = randomCoordinatesFormat()
                    subject.setCoordinatesFormat(coordinatesFormat)
                    awaitItem().shouldBe(coordinatesFormat)
                    subject.setCoordinatesFormat(coordinatesFormat)
                    expectNoEvents()
                }
            }
        }
    }

    describe("the location accuracy visibility flow") {
        context("when two different values are set in sequence") {
            it("only the last set value is emitted") {
                val subject = sut()
                subject.setLocationAccuracyVisibility(LocationAccuracyVisibility.SHOW)
                subject.setLocationAccuracyVisibility(LocationAccuracyVisibility.HIDE)
                subject.locationAccuracyVisibility.firstOrNull().shouldBe(LocationAccuracyVisibility.HIDE)
            }
        }

        context("when a value is set") {
            it("emits the set value") {
                val subject = sut()
                subject.locationAccuracyVisibility.test {
                    val visibility = randomLocationAccuracyVisibility()
                    subject.setLocationAccuracyVisibility(visibility)
                    awaitItem().shouldBe(visibility)
                }
            }
        }

        context("when the same value is set twice") {
            it("only emits once") {
                val subject = sut()
                subject.locationAccuracyVisibility.test {
                    val visibility = randomLocationAccuracyVisibility()
                    subject.setLocationAccuracyVisibility(visibility)
                    awaitItem().shouldBe(visibility)
                    subject.setLocationAccuracyVisibility(visibility)
                    expectNoEvents()
                }
            }
        }
    }

    describe("the theme flow") {
        context("when two different values are set in sequence") {
            it("only the last set value is emitted") {
                val subject = sut()
                subject.setTheme(Theme.LIGHT)
                subject.setTheme(Theme.DARK)
                subject.theme.firstOrNull().shouldBe(Theme.DARK)
            }
        }

        context("when a value is set") {
            it("emits the set value") {
                val subject = sut()
                subject.theme.test {
                    val theme = randomTheme()
                    subject.setTheme(theme)
                    awaitItem().shouldBe(theme)
                }
            }
        }

        context("when the same value is set twice") {
            it("only emits once") {
                val subject = sut()
                subject.theme.test {
                    val theme = randomTheme()
                    subject.setTheme(theme)
                    awaitItem().shouldBe(theme)
                    subject.setTheme(theme)
                    expectNoEvents()
                }
            }
        }
    }

    describe("the units flow") {
        context("when two different values are set in sequence") {
            it("only the last set value is emitted") {
                val subject = sut()
                subject.setUnits(Units.METRIC)
                subject.setUnits(Units.IMPERIAL)
                subject.units.firstOrNull().shouldBe(Units.IMPERIAL)
            }
        }

        context("when a value is set") {
            it("emits the set value") {
                val subject = sut()
                subject.units.test {
                    val units = randomUnits()
                    subject.setUnits(units)
                    awaitItem().shouldBe(units)
                }
            }
        }

        context("when the same value is set twice") {
            it("only emits once") {
                val subject = sut()
                subject.units.test {
                    val units = randomUnits()
                    subject.setUnits(units)
                    awaitItem().shouldBe(units)
                    subject.setUnits(units)
                    expectNoEvents()
                }
            }
        }
    }
})
