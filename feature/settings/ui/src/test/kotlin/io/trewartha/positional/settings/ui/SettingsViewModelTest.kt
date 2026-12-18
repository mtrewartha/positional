package io.trewartha.positional.settings.ui

import app.cash.turbine.test
import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.shouldBe
import io.kotest.property.Arb
import io.kotest.property.Exhaustive
import io.kotest.property.PropertyContext
import io.kotest.property.arbitrary.arbitrary
import io.kotest.property.arbitrary.enum
import io.kotest.property.checkAll
import io.kotest.property.exhaustive.enum
import io.trewartha.positional.core.measurement.Units
import io.trewartha.positional.core.test.checkExample
import io.trewartha.positional.settings.CompassMode
import io.trewartha.positional.settings.CompassNorthVibration
import io.trewartha.positional.settings.CoordinatesFormat
import io.trewartha.positional.settings.LocationAccuracyVisibility
import io.trewartha.positional.settings.SettingsRepository
import io.trewartha.positional.settings.TestSettingsRepository
import io.trewartha.positional.settings.Theme

class SettingsViewModelTest : DescribeSpec({

    fun PropertyContext.sut(
        settingsRepository: SettingsRepository = TestSettingsRepository(),
    ): SettingsViewModel = SettingsViewModel(settingsRepository)

    describe("the state") {
        context("when the repository hasn't emitted the settings") {
            it("has no settings") {
                checkExample {
                    sut().state.test {
                        awaitItem() shouldBe SettingsState()
                    }
                }
            }
        }

        context("when the repository has emitted the settings") {
            it("has the repository's settings") {
                checkAll(Arb.loadedSettingsState()) { settings ->
                    val settingsRepository = TestSettingsRepository()
                    sut(settingsRepository = settingsRepository).state.test {
                        awaitItem()

                        settingsRepository.setAll(settings)

                        awaitItem() shouldBe settings
                    }
                }
            }
        }
    }

    describe("setting the compass mode") {
        it("saves it to the repository") {
            checkAll(Exhaustive.enum<CompassMode>()) { compassMode ->
                val settingsRepository = TestSettingsRepository()

                sut(settingsRepository = settingsRepository)
                    .onAction(SettingsAction.SetCompassMode(compassMode))

                settingsRepository.compassMode.test { awaitItem() shouldBe compassMode }
            }
        }
    }

    describe("setting the compass north vibration") {
        it("saves it to the repository") {
            checkAll(Exhaustive.enum<CompassNorthVibration>()) { compassNorthVibration ->
                val settingsRepository = TestSettingsRepository()

                sut(settingsRepository = settingsRepository)
                    .onAction(SettingsAction.SetCompassNorthVibration(compassNorthVibration))

                settingsRepository.compassNorthVibration.test {
                    awaitItem() shouldBe compassNorthVibration
                }
            }
        }
    }

    describe("setting the coordinates format") {
        it("saves it to the repository") {
            checkAll(Exhaustive.enum<CoordinatesFormat>()) { coordinatesFormat ->
                val settingsRepository = TestSettingsRepository()

                sut(settingsRepository = settingsRepository)
                    .onAction(SettingsAction.SetCoordinatesFormat(coordinatesFormat))

                settingsRepository.coordinatesFormat.test { awaitItem() shouldBe coordinatesFormat }
            }
        }
    }

    describe("setting the location accuracy visibility") {
        it("saves it to the repository") {
            checkAll(Exhaustive.enum<LocationAccuracyVisibility>()) { visibility ->
                val settingsRepository = TestSettingsRepository()

                sut(settingsRepository = settingsRepository)
                    .onAction(SettingsAction.SetLocationAccuracyVisibility(visibility))

                settingsRepository.locationAccuracyVisibility.test { awaitItem() shouldBe visibility }
            }
        }
    }

    describe("setting the theme") {
        it("saves it to the repository") {
            checkAll(Exhaustive.enum<Theme>()) { theme ->
                val settingsRepository = TestSettingsRepository()

                sut(settingsRepository = settingsRepository).onAction(SettingsAction.SetTheme(theme))

                settingsRepository.theme.test { awaitItem() shouldBe theme }
            }
        }
    }

    describe("setting the units") {
        it("saves them to the repository") {
            checkAll(Exhaustive.enum<Units>()) { units ->
                val settingsRepository = TestSettingsRepository()

                sut(settingsRepository = settingsRepository).onAction(SettingsAction.SetUnits(units))

                settingsRepository.units.test { awaitItem() shouldBe units }
            }
        }
    }
})

private fun Arb.Companion.loadedSettingsState(): Arb<SettingsState> =
    arbitrary {
        SettingsState(
            compassMode = Arb.enum<CompassMode>().bind(),
            compassNorthVibration = Arb.enum<CompassNorthVibration>().bind(),
            coordinatesFormat = Arb.enum<CoordinatesFormat>().bind(),
            locationAccuracyVisibility = Arb.enum<LocationAccuracyVisibility>().bind(),
            theme = Arb.enum<Theme>().bind(),
            units = Arb.enum<Units>().bind(),
        )
    }

private suspend fun TestSettingsRepository.setAll(settings: SettingsState) {
    setCompassMode(checkNotNull(settings.compassMode))
    setCompassNorthVibration(checkNotNull(settings.compassNorthVibration))
    setCoordinatesFormat(checkNotNull(settings.coordinatesFormat))
    setLocationAccuracyVisibility(checkNotNull(settings.locationAccuracyVisibility))
    setTheme(checkNotNull(settings.theme))
    setUnits(checkNotNull(settings.units))
}
