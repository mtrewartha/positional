package io.trewartha.positional.settings

import androidx.datastore.core.DataStoreFactory
import io.kotest.core.spec.style.DescribeSpec
import io.kotest.core.test.TestScope
import io.kotest.engine.coroutines.backgroundScope
import io.kotest.engine.spec.tempdir
import io.kotest.matchers.shouldBe
import io.kotest.property.Arb
import io.kotest.property.Exhaustive
import io.kotest.property.PropertyContext
import io.kotest.property.arbitrary.bind
import io.kotest.property.arbitrary.enum
import io.kotest.property.checkAll
import io.kotest.property.exhaustive.enum
import io.trewartha.positional.core.measurement.Units
import io.trewartha.positional.core.test.checkExample
import io.trewartha.positional.settings.proto.CompassMode as WireCompassMode
import io.trewartha.positional.settings.proto.CompassNorthVibration as WireCompassNorthVibration
import io.trewartha.positional.settings.proto.CoordinatesFormat as WireCoordinatesFormat
import io.trewartha.positional.settings.proto.LocationAccuracyVisibility as WireLocationAccuracyVisibility
import io.trewartha.positional.settings.proto.Settings as WireSettings
import io.trewartha.positional.settings.proto.Theme as WireTheme
import io.trewartha.positional.settings.proto.Units as WireUnits
import kotlinx.coroutines.flow.first

class DataStoreSettingsRepositoryTest : DescribeSpec({

    context(testScope: TestScope)
    suspend fun PropertyContext.sut(
        savedSettings: WireSettings = Arb.wireSettings().bind(),
    ): SettingsRepository {
        val dataStore = DataStoreFactory.create(SettingsSerializer, scope = testScope.backgroundScope) {
            tempdir().resolve("settings.proto")
        }
        dataStore.updateData { savedSettings }
        return DataStoreSettingsRepository(dataStore)
    }

    describe("the settings flow") {
        context("when no setting has been set") {
            it("emits the default settings") {
                checkExample {
                    sut(savedSettings = WireSettings()).settings.first().shouldBe(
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
    }

    describe("setting the compass mode") {
        it("changes only the compass mode") {
            checkAll(Arb.wireSettings(), Exhaustive.enum<CompassMode>()) { savedSettings, compassMode ->
                val subject = sut(savedSettings = savedSettings)
                val initialSettings = subject.settings.first()

                subject.setCompassMode(compassMode)

                subject.settings.first().shouldBe(initialSettings.copy(compassMode = compassMode))
            }
        }
    }

    describe("setting the compass north vibration") {
        it("changes only the compass north vibration") {
            checkAll(Arb.wireSettings(), Exhaustive.enum<CompassNorthVibration>()) {
                    savedSettings, compassNorthVibration ->
                val subject = sut(savedSettings = savedSettings)
                val initialSettings = subject.settings.first()

                subject.setCompassNorthVibration(compassNorthVibration)

                subject.settings.first().shouldBe(initialSettings.copy(compassNorthVibration = compassNorthVibration))
            }
        }
    }

    describe("setting the coordinates format") {
        it("changes only the coordinates format") {
            checkAll(Arb.wireSettings(), Exhaustive.enum<CoordinatesFormat>()) { savedSettings, coordinatesFormat ->
                val subject = sut(savedSettings = savedSettings)
                val initialSettings = subject.settings.first()

                subject.setCoordinatesFormat(coordinatesFormat)

                subject.settings.first().shouldBe(initialSettings.copy(coordinatesFormat = coordinatesFormat))
            }
        }
    }

    describe("setting the location accuracy visibility") {
        it("changes only the location accuracy visibility") {
            checkAll(Arb.wireSettings(), Exhaustive.enum<LocationAccuracyVisibility>()) { savedSettings, visibility ->
                val subject = sut(savedSettings = savedSettings)
                val initialSettings = subject.settings.first()

                subject.setLocationAccuracyVisibility(visibility)

                subject.settings.first().shouldBe(initialSettings.copy(locationAccuracyVisibility = visibility))
            }
        }
    }

    describe("setting the theme") {
        it("changes only the theme") {
            checkAll(Arb.wireSettings(), Exhaustive.enum<Theme>()) { savedSettings, theme ->
                val subject = sut(savedSettings = savedSettings)
                val initialSettings = subject.settings.first()

                subject.setTheme(theme)

                subject.settings.first().shouldBe(initialSettings.copy(theme = theme))
            }
        }
    }

    describe("setting the units") {
        it("changes only the units") {
            checkAll(Arb.wireSettings(), Exhaustive.enum<Units>()) { savedSettings, units ->
                val subject = sut(savedSettings = savedSettings)
                val initialSettings = subject.settings.first()

                subject.setUnits(units)

                subject.settings.first().shouldBe(initialSettings.copy(units = units))
            }
        }
    }
})

private fun Arb.Companion.wireSettings(): Arb<WireSettings> =
    Arb.bind(
        Arb.enum<WireCompassMode>(),
        Arb.enum<WireCompassNorthVibration>(),
        Arb.enum<WireCoordinatesFormat>(),
        Arb.enum<WireLocationAccuracyVisibility>(),
        Arb.enum<WireTheme>(),
        Arb.enum<WireUnits>(),
    ) { compassMode, compassNorthVibration, coordinatesFormat, locationAccuracyVisibility, theme, units ->
        WireSettings(
            compass_mode = compassMode,
            compass_north_vibration = compassNorthVibration,
            coordinates_format = coordinatesFormat,
            location_accuracy_visibility = locationAccuracyVisibility,
            theme = theme,
            units = units,
        )
    }
