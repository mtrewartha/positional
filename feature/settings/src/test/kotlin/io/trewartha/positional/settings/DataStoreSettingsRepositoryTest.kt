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

    describe("the settings flow") {
        context("when no setting has been set") {
            it("emits the default settings") {
                sut().settings.first().shouldBe(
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

    describe("setting the compass mode") {
        it("changes only the compass mode") {
            checkAll(Exhaustive.enum<CompassMode>()) { compassMode ->
                val subject = sut()
                val initialSettings = subject.settings.first()

                subject.setCompassMode(compassMode)

                subject.settings.first().shouldBe(initialSettings.copy(compassMode = compassMode))
            }
        }
    }

    describe("setting the compass north vibration") {
        it("changes only the compass north vibration") {
            checkAll(Exhaustive.enum<CompassNorthVibration>()) { compassNorthVibration ->
                val subject = sut()
                val initialSettings = subject.settings.first()

                subject.setCompassNorthVibration(compassNorthVibration)

                subject.settings.first().shouldBe(initialSettings.copy(compassNorthVibration = compassNorthVibration))
            }
        }
    }

    describe("setting the coordinates format") {
        it("changes only the coordinates format") {
            checkAll(Exhaustive.enum<CoordinatesFormat>()) { coordinatesFormat ->
                val subject = sut()
                val initialSettings = subject.settings.first()

                subject.setCoordinatesFormat(coordinatesFormat)

                subject.settings.first().shouldBe(initialSettings.copy(coordinatesFormat = coordinatesFormat))
            }
        }
    }

    describe("setting the location accuracy visibility") {
        it("changes only the location accuracy visibility") {
            checkAll(Exhaustive.enum<LocationAccuracyVisibility>()) { visibility ->
                val subject = sut()
                val initialSettings = subject.settings.first()

                subject.setLocationAccuracyVisibility(visibility)

                subject.settings.first().shouldBe(initialSettings.copy(locationAccuracyVisibility = visibility))
            }
        }
    }

    describe("setting the theme") {
        it("changes only the theme") {
            checkAll(Exhaustive.enum<Theme>()) { theme ->
                val subject = sut()
                val initialSettings = subject.settings.first()

                subject.setTheme(theme)

                subject.settings.first().shouldBe(initialSettings.copy(theme = theme))
            }
        }
    }

    describe("setting the units") {
        it("changes only the units") {
            checkAll(Exhaustive.enum<Units>()) { units ->
                val subject = sut()
                val initialSettings = subject.settings.first()

                subject.setUnits(units)

                subject.settings.first().shouldBe(initialSettings.copy(units = units))
            }
        }
    }
})
