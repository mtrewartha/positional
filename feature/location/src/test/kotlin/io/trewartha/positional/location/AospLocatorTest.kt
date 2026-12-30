package io.trewartha.positional.location

import android.location.LocationManager
import android.location.LocationManager.FUSED_PROVIDER
import android.location.LocationManager.GPS_PROVIDER
import android.location.LocationRequest.QUALITY_HIGH_ACCURACY
import android.os.Build.VERSION_CODES.R
import android.os.Build.VERSION_CODES.S
import app.cash.turbine.test
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.junit.jupiter.RobolectricExtension
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes
import android.location.Location as AndroidLocation

@ExtendWith(RobolectricExtension::class)
class AospLocatorTest {

    @Nested
    @DisplayName("observing location")
    inner class ObservingLocation {

        @Test
        fun `requests updates at high accuracy`() = runTest {
            val locationManager = locationManager()

            sut(locationManager).location.test {
                val request = shadowOf(locationManager).getLocationRequests(FUSED_PROVIDER).single()

                request.quality shouldBe QUALITY_HIGH_ACCURACY
            }
        }

        @Test
        fun `requests updates every second`() = runTest {
            val locationManager = locationManager()

            sut(locationManager).location.test {
                val request = shadowOf(locationManager).getLocationRequests(FUSED_PROVIDER).single()

                request.intervalMillis shouldBe 1_000L
                request.minUpdateIntervalMillis shouldBe 1_000L
            }
        }

        @Nested
        @DisplayName("when the device runs Android 11 or earlier")
        inner class OnAndroid11OrEarlier {

            @Test
            @Config(sdk = [Config.OLDEST_SDK, R])
            fun `requests updates from the GPS provider`() = runTest {
                val locationManager = locationManager()

                sut(locationManager).location.test {
                    shadowOf(locationManager).getLegacyLocationRequests(GPS_PROVIDER).shouldHaveSize(1)
                }
            }
        }

        @Nested
        @DisplayName("when the device runs Android 12 or later")
        inner class OnAndroid12OrLater {

            @Test
            @Config(sdk = [S, Config.NEWEST_SDK])
            fun `requests updates from the fused provider`() = runTest {
                val locationManager = locationManager()

                sut(locationManager).location.test {
                    shadowOf(locationManager).getLocationRequests(FUSED_PROVIDER).shouldHaveSize(1)
                }
            }
        }

        @Nested
        @DisplayName("when Android reports locations")
        inner class WhenLocationsAreReported {

            @Test
            fun `emits each location`() = runTest {
                val firstLocation = androidLocation(sinceBoot = 1.minutes) {
                    latitude = 47.6062
                    longitude = -122.3321
                    time = 1_800_000_000_000L
                }
                val secondLocation = androidLocation(sinceBoot = 2.minutes) {
                    latitude = -33.8688
                    longitude = 151.2093
                    time = 1_800_000_060_000L
                }
                val locationManager = locationManager()

                sut(locationManager).location.test {
                    shadowOf(locationManager).simulateLocation(firstLocation)
                    awaitItem() shouldBe firstLocation.toLocation()

                    shadowOf(locationManager).simulateLocation(secondLocation)
                    awaitItem() shouldBe secondLocation.toLocation()
                }
            }
        }

        @Nested
        @DisplayName("when Android reports a latitude that isn't a finite number")
        inner class WhenLatitudeIsNotFinite {

            @Test
            fun `drops the location`() {
                for (value in listOf(Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY)) {
                    withClue(value) {
                        runTest {
                            val locationManager = locationManager()

                            sut(locationManager).location.test {
                                shadowOf(locationManager).getLocationRequests(FUSED_PROVIDER).shouldHaveSize(1)

                                shadowOf(locationManager).simulateLocation(
                                    androidLocation(sinceBoot = 1.minutes) { latitude = value }
                                )

                                expectNoEvents()
                            }
                        }
                    }
                }
            }
        }

        @Nested
        @DisplayName("when Android reports a longitude that isn't a finite number")
        inner class WhenLongitudeIsNotFinite {

            @Test
            fun `drops the location`() {
                for (value in listOf(Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY)) {
                    withClue(value) {
                        runTest {
                            val locationManager = locationManager()

                            sut(locationManager).location.test {
                                shadowOf(locationManager).getLocationRequests(FUSED_PROVIDER).shouldHaveSize(1)

                                shadowOf(locationManager).simulateLocation(
                                    androidLocation(sinceBoot = 1.minutes) { longitude = value }
                                )

                                expectNoEvents()
                            }
                        }
                    }
                }
            }
        }

        @Nested
        @DisplayName("when Android has reported a location that can't be converted")
        inner class WhenALocationCannotBeConverted {

            @Test
            fun `emits later locations`() = runTest {
                val laterLocation = androidLocation(sinceBoot = 2.minutes) {
                    latitude = 47.6062
                    time = 1_800_000_000_000L
                }
                val locationManager = locationManager()

                sut(locationManager).location.test {
                    shadowOf(locationManager).simulateLocation(
                        androidLocation(sinceBoot = 1.minutes) { latitude = Double.NaN }
                    )
                    shadowOf(locationManager).simulateLocation(laterLocation)

                    awaitItem() shouldBe laterLocation.toLocation()
                }
            }
        }
    }

    @Nested
    @DisplayName("stopping observing location")
    inner class StoppingObservingLocation {

        @Test
        fun `stops updates`() = runTest {
            val locationManager = locationManager()

            sut(locationManager).location.test {
                shadowOf(locationManager).getLocationRequests(FUSED_PROVIDER).shouldHaveSize(1)

                cancel()

                shadowOf(locationManager).getLocationRequests(FUSED_PROVIDER).shouldBeEmpty()
            }
        }
    }

    private fun locationManager(): LocationManager =
        RuntimeEnvironment.getApplication().getSystemService(LocationManager::class.java)

    @OptIn(ExperimentalCoroutinesApi::class)
    private fun TestScope.sut(locationManager: LocationManager): AospLocator =
        AospLocator(locationManager, UnconfinedTestDispatcher(testScheduler))
}

private fun androidLocation(
    sinceBoot: Duration,
    configure: AndroidLocation.() -> Unit
): AndroidLocation =
    AndroidLocation(FUSED_PROVIDER).apply {
        elapsedRealtimeNanos = sinceBoot.inWholeNanoseconds
        configure()
    }
