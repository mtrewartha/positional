package io.trewartha.positional.location

import android.hardware.GeomagneticField
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.assertions.withClue
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.ranges.shouldBeIn
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.trewartha.positional.core.measurement.GeodeticCoordinates
import io.trewartha.positional.core.measurement.degrees
import io.trewartha.positional.core.measurement.meters
import io.trewartha.positional.core.measurement.mps
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.time.Clock
import kotlin.time.Instant
import android.location.Location as AndroidLocation

@RunWith(RobolectricTestRunner::class)
class LocationConversionTest {

    @Test
    fun `Converting to a location when the coordinates are finite keeps the coordinates`() {
        val result = androidLocation {
            latitude = 47.6062
            longitude = -122.3321
        }.toLocation()

        result.coordinates shouldBe GeodeticCoordinates(47.6062.degrees, (-122.3321).degrees)
    }

    @Test
    fun `Converting to a location when the coordinates are finite includes a magnetic declination`() {
        for (latitudeDegrees in -90..90 step 15) {
            for (longitudeDegrees in -180..180 step 30) {
                val result = androidLocation {
                    latitude = latitudeDegrees.toDouble()
                    longitude = longitudeDegrees.toDouble()
                }.toLocation()

                withClue("$latitudeDegrees, $longitudeDegrees") {
                    result.magneticDeclination.shouldNotBeNull()
                }
            }
        }
    }

    @Test
    fun `Converting to a location when the latitude isn't a finite number rejects the Android location`() {
        for (value in listOf(Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY)) {
            withClue(value) {
                shouldThrow<IllegalArgumentException> {
                    androidLocation { latitude = value }.toLocation()
                }
            }
        }
    }

    @Test
    fun `Converting to a location when the longitude isn't a finite number rejects the Android location`() {
        for (value in listOf(Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY)) {
            withClue(value) {
                shouldThrow<IllegalArgumentException> {
                    androidLocation { longitude = value }.toLocation()
                }
            }
        }
    }

    @Test
    fun `Converting to a location when the timestamp is positive keeps the timestamp`() {
        val result = androidLocation { time = 1L }.toLocation()

        result.timestamp shouldBe Instant.fromEpochMilliseconds(1L)
    }

    @Test
    fun `Converting to a location when the timestamp is zero stamps the location with the current time`() {
        val before = Clock.System.now()

        val result = androidLocation { time = 0L }.toLocation()

        result.timestamp shouldBeIn before..Clock.System.now()
    }

    @Test
    fun `Converting to a location when the timestamp is negative stamps the location with the current time`() {
        val before = Clock.System.now()

        val result = androidLocation { time = -1L }.toLocation()

        result.timestamp shouldBeIn before..Clock.System.now()
    }

    @Test
    fun `Converting to a location when the accuracy is reported uses it as the horizontal accuracy`() {
        val result = androidLocation { accuracy = 12.5f }.toLocation()

        result.horizontalAccuracy shouldBe 12.5.meters
    }

    @Test
    fun `Converting to a location when the accuracy is unreported leaves the horizontal accuracy absent`() {
        val result = androidLocation().toLocation()

        result.horizontalAccuracy.shouldBeNull()
    }

    @Test
    fun `Converting to a location when the altitude is reported keeps the altitude`() {
        val result = androidLocation { altitude = -42.5 }.toLocation()

        result.altitude shouldBe (-42.5).meters
    }

    @Test
    fun `Converting to a location when the altitude is reported computes the magnetic declination at that altitude`() {
        val result = androidLocation {
            latitude = 64.0
            longitude = -122.0
            altitude = 1_000_000.0
            time = 1_800_000_000_000L
        }.toLocation()

        result.magneticDeclination shouldBe
            GeomagneticField(64f, -122f, 1_000_000f, 1_800_000_000_000L).declination.degrees
    }

    @Test
    fun `Converting to a location when the altitude is unreported leaves the altitude absent`() {
        val result = androidLocation().toLocation()

        result.altitude.shouldBeNull()
    }

    @Test
    fun `Converting to a location when the altitude is unreported computes the magnetic declination at 0 meters`() {
        // A removed altitude leaves its old value behind, which must not reach the calculation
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

    @Test
    fun `Converting to a location when the vertical accuracy is positive uses it as the altitude accuracy`() {
        val result = androidLocation { verticalAccuracyMeters = 3.5f }.toLocation()

        result.altitudeAccuracy shouldBe 3.5.meters
    }

    @Test
    fun `Converting to a location when the vertical accuracy is zero uses it as the altitude accuracy`() {
        val result = androidLocation { verticalAccuracyMeters = 0f }.toLocation()

        result.altitudeAccuracy shouldBe 0.meters
    }

    @Test
    fun `Converting to a location when the vertical accuracy is negative leaves the altitude accuracy absent`() {
        val result = androidLocation { verticalAccuracyMeters = -1f }.toLocation()

        result.altitudeAccuracy.shouldBeNull()
    }

    @Test
    fun `Converting to a location when the vertical accuracy is unreported leaves the altitude accuracy absent`() {
        val result = androidLocation().toLocation()

        result.altitudeAccuracy.shouldBeNull()
    }

    @Test
    fun `Converting to a location when the speed is exactly 0_3 meters per second keeps the speed`() {
        val result = androidLocation { speed = 0.3f }.toLocation()

        result.speed shouldBe 0.3f.mps
    }

    @Test
    fun `Converting to a location when the speed is exactly 0_3 meters per second keeps the bearing`() {
        val result = androidLocation {
            speed = 0.3f
            bearing = 271.5f
        }.toLocation()

        result.bearing shouldBe 271.5.degrees
    }

    @Test
    fun `Converting to a location when the speed is exactly 0_3 meters per second keeps the bearing accuracy`() {
        val result = androidLocation {
            speed = 0.3f
            bearingAccuracyDegrees = 4.5f
        }.toLocation()

        result.bearingAccuracy shouldBe 4.5.degrees
    }

    @Test
    fun `Converting to a location when the speed is below 0_3 meters per second leaves the speed absent`() {
        val result = androidLocation { speed = Math.nextDown(0.3f) }.toLocation()

        result.speed.shouldBeNull()
    }

    @Test
    fun `Converting to a location when the speed is below 0_3 meters per second leaves the bearing absent`() {
        val result = androidLocation {
            speed = Math.nextDown(0.3f)
            bearing = 271.5f
        }.toLocation()

        result.bearing.shouldBeNull()
    }

    @Test
    fun `Converting to a location when the speed is below 0_3 meters per second leaves the bearing accuracy absent`() {
        val result = androidLocation {
            speed = Math.nextDown(0.3f)
            bearingAccuracyDegrees = 4.5f
        }.toLocation()

        result.bearingAccuracy.shouldBeNull()
    }

    @Test
    fun `Converting to a location when the speed is unreported leaves the speed absent`() {
        val result = androidLocation().toLocation()

        result.speed.shouldBeNull()
    }

    @Test
    fun `Converting to a location when the speed is unreported leaves the bearing absent`() {
        val result = androidLocation { bearing = 271.5f }.toLocation()

        result.bearing.shouldBeNull()
    }

    @Test
    fun `Converting to a location when the speed is unreported leaves the bearing accuracy absent`() {
        val result = androidLocation { bearingAccuracyDegrees = 4.5f }.toLocation()

        result.bearingAccuracy.shouldBeNull()
    }

    @Test
    fun `Converting to a location when the bearing is unreported leaves the bearing absent`() {
        val result = androidLocation { speed = 5f }.toLocation()

        result.bearing.shouldBeNull()
    }

    @Test
    fun `Converting to a location when the bearing accuracy is unreported leaves the bearing accuracy absent`() {
        val result = androidLocation { speed = 5f }.toLocation()

        result.bearingAccuracy.shouldBeNull()
    }

    @Test
    fun `Converting to a location when the speed accuracy is positive keeps the speed accuracy`() {
        val result = androidLocation {
            speed = 5f
            speedAccuracyMetersPerSecond = 1.5f
        }.toLocation()

        result.speedAccuracy shouldBe 1.5f.mps
    }

    @Test
    fun `Converting to a location when the speed accuracy is zero leaves the speed accuracy absent`() {
        val result = androidLocation {
            speed = 5f
            speedAccuracyMetersPerSecond = 0f
        }.toLocation()

        result.speedAccuracy.shouldBeNull()
    }

    @Test
    fun `Converting to a location when the speed accuracy is unreported leaves the speed accuracy absent`() {
        val result = androidLocation { speed = 5f }.toLocation()

        result.speedAccuracy.shouldBeNull()
    }
}

private fun androidLocation(configure: AndroidLocation.() -> Unit = {}): AndroidLocation =
    AndroidLocation("test").apply(configure)
