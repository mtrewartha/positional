package io.trewartha.positional.settings.ui

import app.cash.turbine.test
import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.shouldBe
import io.kotest.property.Arb
import io.kotest.property.Exhaustive
import io.kotest.property.PropertyContext
import io.kotest.property.arbitrary.filter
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
import io.trewartha.positional.settings.settings
import kotlinx.coroutines.flow.dropWhile

class SettingsViewModelTest : DescribeSpec({

    fun PropertyContext.sut(
        settingsRepository: SettingsRepository = TestSettingsRepository(),
    ): SettingsViewModel = SettingsViewModel(settingsRepository)

    describe("the state") {
        context("just after initialization") {
            it("has no settings") {
                checkExample {
                    sut().state.value shouldBe SettingsState()
                }
            }
        }

        context("when the repository has emitted the settings") {
            it("has the repository's settings") {
                checkAll(Arb.settings()) { settings ->
                    val subject = sut(settingsRepository = TestSettingsRepository(settings))

                    subject.state.dropWhile { it == SettingsState() }.test {
                        awaitItem() shouldBe SettingsState(
                            compassMode = settings.compassMode,
                            compassNorthVibration = settings.compassNorthVibration,
                            coordinatesFormat = settings.coordinatesFormat,
                            locationAccuracyVisibility = settings.locationAccuracyVisibility,
                            theme = settings.theme,
                            units = settings.units,
                        )
                    }
                }
            }
        }
    }

    describe("setting the compass mode") {
        it("saves it to the repository") {
            checkAll(Exhaustive.enum<CompassMode>()) { compassMode ->
                val initialSettings = Arb.settings().filter { it.compassMode != compassMode }.bind()
                val settingsRepository = TestSettingsRepository(initialSettings)
                val subject = sut(settingsRepository = settingsRepository)
                settingsRepository.settings.test {
                    awaitItem()

                    subject.onAction(SettingsAction.SetCompassMode(compassMode))

                    awaitItem() shouldBe initialSettings.copy(compassMode = compassMode)
                }
            }
        }
    }

    describe("setting the compass north vibration") {
        it("saves it to the repository") {
            checkAll(Exhaustive.enum<CompassNorthVibration>()) { compassNorthVibration ->
                val initialSettings = Arb.settings().filter { it.compassNorthVibration != compassNorthVibration }.bind()
                val settingsRepository = TestSettingsRepository(initialSettings)
                val subject = sut(settingsRepository = settingsRepository)
                settingsRepository.settings.test {
                    awaitItem()

                    subject.onAction(SettingsAction.SetCompassNorthVibration(compassNorthVibration))

                    awaitItem() shouldBe initialSettings.copy(compassNorthVibration = compassNorthVibration)
                }
            }
        }
    }

    describe("setting the coordinates format") {
        it("saves it to the repository") {
            checkAll(Exhaustive.enum<CoordinatesFormat>()) { coordinatesFormat ->
                val initialSettings = Arb.settings().filter { it.coordinatesFormat != coordinatesFormat }.bind()
                val settingsRepository = TestSettingsRepository(initialSettings)
                val subject = sut(settingsRepository = settingsRepository)
                settingsRepository.settings.test {
                    awaitItem()

                    subject.onAction(SettingsAction.SetCoordinatesFormat(coordinatesFormat))

                    awaitItem() shouldBe initialSettings.copy(coordinatesFormat = coordinatesFormat)
                }
            }
        }
    }

    describe("setting the location accuracy visibility") {
        it("saves it to the repository") {
            checkAll(Exhaustive.enum<LocationAccuracyVisibility>()) { visibility ->
                val initialSettings = Arb.settings().filter { it.locationAccuracyVisibility != visibility }.bind()
                val settingsRepository = TestSettingsRepository(initialSettings)
                val subject = sut(settingsRepository = settingsRepository)
                settingsRepository.settings.test {
                    awaitItem()

                    subject.onAction(SettingsAction.SetLocationAccuracyVisibility(visibility))

                    awaitItem() shouldBe initialSettings.copy(locationAccuracyVisibility = visibility)
                }
            }
        }
    }

    describe("setting the theme") {
        it("saves it to the repository") {
            checkAll(Exhaustive.enum<Theme>()) { theme ->
                val initialSettings = Arb.settings().filter { it.theme != theme }.bind()
                val settingsRepository = TestSettingsRepository(initialSettings)
                val subject = sut(settingsRepository = settingsRepository)
                settingsRepository.settings.test {
                    awaitItem()

                    subject.onAction(SettingsAction.SetTheme(theme))

                    awaitItem() shouldBe initialSettings.copy(theme = theme)
                }
            }
        }
    }

    describe("setting the units") {
        it("saves them to the repository") {
            checkAll(Exhaustive.enum<Units>()) { units ->
                val initialSettings = Arb.settings().filter { it.units != units }.bind()
                val settingsRepository = TestSettingsRepository(initialSettings)
                val subject = sut(settingsRepository = settingsRepository)
                settingsRepository.settings.test {
                    awaitItem()

                    subject.onAction(SettingsAction.SetUnits(units))

                    awaitItem() shouldBe initialSettings.copy(units = units)
                }
            }
        }
    }
})
