package io.trewartha.positional.settings

import androidx.datastore.core.DataStoreFactory
import io.kotest.core.spec.style.DescribeSpec
import io.kotest.core.test.TestScope
import io.kotest.engine.coroutines.backgroundScope
import io.kotest.engine.spec.tempdir
import io.kotest.matchers.shouldBe
import io.kotest.property.Exhaustive
import io.kotest.property.checkAll
import io.kotest.property.exhaustive.enum
import io.trewartha.positional.core.measurement.Units
import kotlinx.coroutines.flow.first

class DataStoreSettingsRepositoryTest : DescribeSpec({

    fun TestScope.sut(): SettingsRepository =
        DataStoreSettingsRepository(
            DataStoreFactory.create(serializer = SettingsSerializer, scope = backgroundScope) {
                tempdir().resolve("settings.proto")
            }
        )

    describe("the compass mode flow") {
        context("when no value has been set") {
            it("emits true north") {
                sut().compassMode.first().shouldBe(CompassMode.TRUE_NORTH)
            }
        }

        context("when a value is set") {
            it("emits the set value") {
                checkAll(Exhaustive.enum<CompassMode>()) { compassMode ->
                    val subject = sut()
                    subject.setCompassMode(compassMode)
                    subject.compassMode.first().shouldBe(compassMode)
                }
            }
        }
    }

    describe("the compass north vibration flow") {
        context("when no value has been set") {
            it("emits medium") {
                sut().compassNorthVibration.first().shouldBe(CompassNorthVibration.MEDIUM)
            }
        }

        context("when a value is set") {
            it("emits the set value") {
                checkAll(Exhaustive.enum<CompassNorthVibration>()) { compassNorthVibration ->
                    val subject = sut()
                    subject.setCompassNorthVibration(compassNorthVibration)
                    subject.compassNorthVibration.first().shouldBe(compassNorthVibration)
                }
            }
        }
    }

    describe("the coordinates format flow") {
        context("when no value has been set") {
            it("emits decimal degrees") {
                sut().coordinatesFormat.first().shouldBe(CoordinatesFormat.DD)
            }
        }

        context("when a value is set") {
            it("emits the set value") {
                checkAll(Exhaustive.enum<CoordinatesFormat>()) { coordinatesFormat ->
                    val subject = sut()
                    subject.setCoordinatesFormat(coordinatesFormat)
                    subject.coordinatesFormat.first().shouldBe(coordinatesFormat)
                }
            }
        }
    }

    describe("the location accuracy visibility flow") {
        context("when no value has been set") {
            it("emits show") {
                sut().locationAccuracyVisibility.first().shouldBe(LocationAccuracyVisibility.SHOW)
            }
        }

        context("when a value is set") {
            it("emits the set value") {
                checkAll(Exhaustive.enum<LocationAccuracyVisibility>()) { visibility ->
                    val subject = sut()
                    subject.setLocationAccuracyVisibility(visibility)
                    subject.locationAccuracyVisibility.first().shouldBe(visibility)
                }
            }
        }
    }

    describe("the theme flow") {
        context("when no value has been set") {
            it("emits device") {
                sut().theme.first().shouldBe(Theme.DEVICE)
            }
        }

        context("when a value is set") {
            it("emits the set value") {
                checkAll(Exhaustive.enum<Theme>()) { theme ->
                    val subject = sut()
                    subject.setTheme(theme)
                    subject.theme.first().shouldBe(theme)
                }
            }
        }
    }

    describe("the units flow") {
        context("when no value has been set") {
            it("emits imperial") {
                sut().units.first().shouldBe(Units.IMPERIAL)
            }
        }

        context("when a value is set") {
            it("emits the set value") {
                checkAll(Exhaustive.enum<Units>()) { units ->
                    val subject = sut()
                    subject.setUnits(units)
                    subject.units.first().shouldBe(units)
                }
            }
        }
    }
})
