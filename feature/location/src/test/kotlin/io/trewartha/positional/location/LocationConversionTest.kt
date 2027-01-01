package io.trewartha.positional.location

import android.hardware.GeomagneticField
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.ranges.shouldBeIn
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.property.Arb
import io.kotest.property.checkAll
import io.trewartha.positional.core.measurement.GeodeticCoordinates
import io.trewartha.positional.core.measurement.degrees
import io.trewartha.positional.core.measurement.latitude
import io.trewartha.positional.core.measurement.longitude
import io.trewartha.positional.core.measurement.meters
import io.trewartha.positional.core.measurement.mps
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource
import org.robolectric.junit.jupiter.RobolectricExtension
import kotlin.time.Clock
import kotlin.time.Instant
import android.location.Location as AndroidLocation

@ExtendWith(RobolectricExtension::class)
class LocationConversionTest {

    @Nested
    @DisplayName("converting an Android location")
    inner class ConvertingAnAndroidLocation {

        @Nested
        @DisplayName("when the coordinates are finite")
        inner class WhenCoordinatesAreFinite {

            @Test
            fun `keeps the coordinates`() = runTest {
                checkAll(Arb.latitude(), Arb.longitude()) { latitude, longitude ->
                    val androidLocation = androidLocation {
                        this.latitude = latitude.inDegrees().magnitude
                        this.longitude = longitude.inDegrees().magnitude
                    }

                    val result = androidLocation.toLocation()

                    result.coordinates shouldBe GeodeticCoordinates(latitude, longitude)
                }
            }

            @Test
            fun `includes a magnetic declination`() = runTest {
                checkAll(Arb.latitude(), Arb.longitude()) { latitude, longitude ->
                    val androidLocation = androidLocation {
                        this.latitude = latitude.inDegrees().magnitude
                        this.longitude = longitude.inDegrees().magnitude
                    }

                    val result = androidLocation.toLocation()

                    result.magneticDeclination.shouldNotBeNull()
                }
            }
        }

        @Nested
        @DisplayName("when the latitude isn't a finite number")
        inner class WhenLatitudeIsNotFinite {

            @ParameterizedTest
            @ValueSource(doubles = [Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY])
            fun `rejects the Android location`(latitude: Double) {
                val androidLocation = androidLocation { this.latitude = latitude }

                shouldThrow<IllegalArgumentException> { androidLocation.toLocation() }
            }
        }

        @Nested
        @DisplayName("when the longitude isn't a finite number")
        inner class WhenLongitudeIsNotFinite {

            @ParameterizedTest
            @ValueSource(doubles = [Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY])
            fun `rejects the Android location`(longitude: Double) {
                val androidLocation = androidLocation { this.longitude = longitude }

                shouldThrow<IllegalArgumentException> { androidLocation.toLocation() }
            }
        }

        @Nested
        @DisplayName("when the timestamp is positive")
        inner class WhenTimestampIsPositive {

            @Test
            fun `keeps the timestamp`() {
                val result = androidLocation { time = 1L }.toLocation()

                result.timestamp shouldBe Instant.fromEpochMilliseconds(1L)
            }
        }

        @Nested
        @DisplayName("when the timestamp isn't positive")
        inner class WhenTimestampIsNotPositive {

            @ParameterizedTest
            @ValueSource(longs = [0L, -1L])
            fun `stamps the location with the current time`(timestamp: Long) {
                val before = Clock.System.now()

                val result = androidLocation { time = timestamp }.toLocation()

                result.timestamp shouldBeIn before..Clock.System.now()
            }
        }

        @Nested
        @DisplayName("when the accuracy is reported")
        inner class WhenAccuracyIsReported {

            @Test
            fun `uses it as the horizontal accuracy`() {
                val result = androidLocation { accuracy = 12.5f }.toLocation()

                result.horizontalAccuracy shouldBe 12.5.meters
            }
        }

        @Nested
        @DisplayName("when the accuracy is unreported")
        inner class WhenAccuracyIsUnreported {

            @Test
            fun `leaves the horizontal accuracy absent`() {
                val result = androidLocation().toLocation()

                result.horizontalAccuracy.shouldBeNull()
            }
        }

        @Nested
        @DisplayName("when the altitude is reported")
        inner class WhenAltitudeIsReported {

            @Test
            fun `keeps the altitude`() {
                val result = androidLocation { altitude = -42.5 }.toLocation()

                result.altitude shouldBe (-42.5).meters
            }

            @Test
            fun `computes the magnetic declination at that altitude`() {
                val result = androidLocation {
                    latitude = 64.0
                    longitude = -122.0
                    altitude = 1_000_000.0
                    time = 1_800_000_000_000L
                }.toLocation()

                result.magneticDeclination shouldBe
                    GeomagneticField(64f, -122f, 1_000_000f, 1_800_000_000_000L).declination.degrees
            }
        }

        @Nested
        @DisplayName("when the altitude is unreported")
        inner class WhenAltitudeIsUnreported {

            @Test
            fun `leaves the altitude absent`() {
                val result = androidLocation().toLocation()

                result.altitude.shouldBeNull()
            }

            @Test
            fun `computes the magnetic declination at 0 meters`() {
                val androidLocation = androidLocation {
                    latitude = 64.0
                    longitude = -122.0
                    altitude = 1_000_000.0
                    removeAltitude()
                    time = 1_800_000_000_000L
                }
                val declinationAtStaleAltitude =
                    GeomagneticField(64f, -122f, 1_000_000f, 1_800_000_000_000L).declination.degrees

                val result = androidLocation.toLocation()

                result.magneticDeclination shouldBe
                    GeomagneticField(64f, -122f, 0f, 1_800_000_000_000L).declination.degrees
                result.magneticDeclination shouldNotBe declinationAtStaleAltitude
            }
        }

        @Nested
        @DisplayName("when the vertical accuracy isn't negative")
        inner class WhenVerticalAccuracyIsNotNegative {

            @ParameterizedTest
            @ValueSource(floats = [0f, 3.5f])
            fun `uses it as the altitude accuracy`(verticalAccuracy: Float) {
                val result = androidLocation { verticalAccuracyMeters = verticalAccuracy }.toLocation()

                result.altitudeAccuracy shouldBe verticalAccuracy.meters
            }
        }

        @Nested
        @DisplayName("when the vertical accuracy is negative")
        inner class WhenVerticalAccuracyIsNegative {

            @Test
            fun `leaves the altitude accuracy absent`() {
                val result = androidLocation { verticalAccuracyMeters = -1f }.toLocation()

                result.altitudeAccuracy.shouldBeNull()
            }
        }

        @Nested
        @DisplayName("when the vertical accuracy is unreported")
        inner class WhenVerticalAccuracyIsUnreported {

            @Test
            fun `leaves the altitude accuracy absent`() {
                val result = androidLocation().toLocation()

                result.altitudeAccuracy.shouldBeNull()
            }
        }

        @Nested
        @DisplayName("when the speed is exactly 0.3 meters per second")
        inner class WhenSpeedIsAtThreshold {

            @Test
            fun `keeps the speed`() {
                val result = androidLocation { speed = 0.3f }.toLocation()

                result.speed shouldBe 0.3f.mps
            }

            @Test
            fun `keeps the bearing`() {
                val result = androidLocation {
                    speed = 0.3f
                    bearing = 271.5f
                }.toLocation()

                result.bearing shouldBe 271.5.degrees
            }

            @Test
            fun `keeps the bearing accuracy`() {
                val result = androidLocation {
                    speed = 0.3f
                    bearingAccuracyDegrees = 4.5f
                }.toLocation()

                result.bearingAccuracy shouldBe 4.5.degrees
            }
        }

        @Nested
        @DisplayName("when the speed is below 0.3 meters per second")
        inner class WhenSpeedIsBelowThreshold {

            @Test
            fun `leaves the speed absent`() {
                val result = androidLocation { speed = Math.nextDown(0.3f) }.toLocation()

                result.speed.shouldBeNull()
            }

            @Test
            fun `leaves the bearing absent`() {
                val result = androidLocation {
                    speed = Math.nextDown(0.3f)
                    bearing = 271.5f
                }.toLocation()

                result.bearing.shouldBeNull()
            }

            @Test
            fun `leaves the bearing accuracy absent`() {
                val result = androidLocation {
                    speed = Math.nextDown(0.3f)
                    bearingAccuracyDegrees = 4.5f
                }.toLocation()

                result.bearingAccuracy.shouldBeNull()
            }
        }

        @Nested
        @DisplayName("when the speed is unreported")
        inner class WhenSpeedIsUnreported {

            @Test
            fun `leaves the speed absent`() {
                val result = androidLocation().toLocation()

                result.speed.shouldBeNull()
            }

            @Test
            fun `leaves the bearing absent`() {
                val result = androidLocation { bearing = 271.5f }.toLocation()

                result.bearing.shouldBeNull()
            }

            @Test
            fun `leaves the bearing accuracy absent`() {
                val result = androidLocation { bearingAccuracyDegrees = 4.5f }.toLocation()

                result.bearingAccuracy.shouldBeNull()
            }
        }

        @Nested
        @DisplayName("when the bearing is unreported")
        inner class WhenBearingIsUnreported {

            @Test
            fun `leaves the bearing absent`() {
                val result = androidLocation { speed = 5f }.toLocation()

                result.bearing.shouldBeNull()
            }
        }

        @Nested
        @DisplayName("when the bearing accuracy is unreported")
        inner class WhenBearingAccuracyIsUnreported {

            @Test
            fun `leaves the bearing accuracy absent`() {
                val result = androidLocation { speed = 5f }.toLocation()

                result.bearingAccuracy.shouldBeNull()
            }
        }

        @Nested
        @DisplayName("when the speed accuracy is positive")
        inner class WhenSpeedAccuracyIsPositive {

            @Test
            fun `keeps the speed accuracy`() {
                val result = androidLocation {
                    speed = 5f
                    speedAccuracyMetersPerSecond = 1.5f
                }.toLocation()

                result.speedAccuracy shouldBe 1.5f.mps
            }
        }

        @Nested
        @DisplayName("when the speed accuracy is zero")
        inner class WhenSpeedAccuracyIsZero {

            @Test
            fun `leaves the speed accuracy absent`() {
                val result = androidLocation {
                    speed = 5f
                    speedAccuracyMetersPerSecond = 0f
                }.toLocation()

                result.speedAccuracy.shouldBeNull()
            }
        }

        @Nested
        @DisplayName("when the speed accuracy is unreported")
        inner class WhenSpeedAccuracyIsUnreported {

            @Test
            fun `leaves the speed accuracy absent`() {
                val result = androidLocation { speed = 5f }.toLocation()

                result.speedAccuracy.shouldBeNull()
            }
        }
    }
}

private fun androidLocation(configure: AndroidLocation.() -> Unit = {}): AndroidLocation =
    AndroidLocation("test").apply(configure)
