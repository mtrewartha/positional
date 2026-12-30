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
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes
import android.location.Location as AndroidLocation

@RunWith(RobolectricTestRunner::class)
class AospLocatorTest {

    @Test
    @Config(sdk = [Config.OLDEST_SDK, R])
    fun `Observing location when the device runs Android 11 or earlier requests updates from the GPS provider`() =
        runTest {
            val locationManager = locationManager()

            sut(locationManager).location.test {
                shadowOf(locationManager).getLegacyLocationRequests(GPS_PROVIDER).shouldHaveSize(1)
            }
        }

    @Test
    @Config(sdk = [S, Config.NEWEST_SDK])
    fun `Observing location when the device runs Android 12 or later requests updates from the fused provider`() =
        runTest {
            val locationManager = locationManager()

            sut(locationManager).location.test {
                shadowOf(locationManager).getLocationRequests(FUSED_PROVIDER).shouldHaveSize(1)
            }
        }

    @Test
    fun `Observing location requests updates at high accuracy`() = runTest {
        val locationManager = locationManager()

        sut(locationManager).location.test {
            val request = shadowOf(locationManager).getLocationRequests(FUSED_PROVIDER).single()

            request.quality shouldBe QUALITY_HIGH_ACCURACY
        }
    }

    @Test
    fun `Observing location requests updates every second`() = runTest {
        val locationManager = locationManager()

        sut(locationManager).location.test {
            val request = shadowOf(locationManager).getLocationRequests(FUSED_PROVIDER).single()

            request.intervalMillis shouldBe 1_000L
            request.minUpdateIntervalMillis shouldBe 1_000L
        }
    }

    @Test
    fun `Observing location when Android reports locations emits each location`() = runTest {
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

    @Test
    fun `Observing location when Android reports a latitude that isn't a finite number drops the location`() {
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

    @Test
    fun `Observing location when Android reports a longitude that isn't a finite number drops the location`() {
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

    @Test
    fun `Observing location when Android has reported a location that can't be converted emits later locations`() =
        runTest {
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

    @Test
    fun `Stopping observing location stops updates`() = runTest {
        val locationManager = locationManager()

        sut(locationManager).location.test {
            shadowOf(locationManager).getLocationRequests(FUSED_PROVIDER).shouldHaveSize(1)

            cancel()

            shadowOf(locationManager).getLocationRequests(FUSED_PROVIDER).shouldBeEmpty()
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
