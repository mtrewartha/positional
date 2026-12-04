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
    fun `Conversion keeps the reported coordinates`() {
        val result = androidLocation {
            latitude = 47.6062
            longitude = -122.3321
        }.toLocation()

        result.coordinates shouldBe GeodeticCoordinates(47.6062.degrees, (-122.3321).degrees)
    }

    @Test
    fun `Conversion rejects a latitude that isn't a finite number`() {
        for (value in listOf(Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY)) {
            withClue(value) {
                shouldThrow<IllegalArgumentException> {
                    androidLocation { latitude = value }.toLocation()
                }
            }
        }
    }

    @Test
    fun `Conversion rejects a longitude that isn't a finite number`() {
        for (value in listOf(Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY)) {
            withClue(value) {
                shouldThrow<IllegalArgumentException> {
                    androidLocation { longitude = value }.toLocation()
                }
            }
        }
    }

    @Test
    fun `Conversion keeps a positive timestamp`() {
        val result = androidLocation { time = 1L }.toLocation()

        result.timestamp shouldBe Instant.fromEpochMilliseconds(1L)
    }

    @Test
    fun `Conversion stamps a location with a zero timestamp with the current time`() {
        val before = Clock.System.now()

        val result = androidLocation { time = 0L }.toLocation()

        result.timestamp shouldBeIn before..Clock.System.now()
    }

    @Test
    fun `Conversion stamps a location with a negative timestamp with the current time`() {
        val before = Clock.System.now()

        val result = androidLocation { time = -1L }.toLocation()

        result.timestamp shouldBeIn before..Clock.System.now()
    }

    @Test
    fun `Horizontal accuracy is the reported accuracy`() {
        val result = androidLocation { accuracy = 12.5f }.toLocation()

        result.horizontalAccuracy shouldBe 12.5.meters
    }

    @Test
    fun `Horizontal accuracy is absent when unreported`() {
        val result = androidLocation().toLocation()

        result.horizontalAccuracy.shouldBeNull()
    }

    @Test
    fun `Altitude is the reported altitude`() {
        val result = androidLocation { altitude = -42.5 }.toLocation()

        result.altitude shouldBe (-42.5).meters
    }

    @Test
    fun `Altitude is absent when unreported`() {
        val result = androidLocation().toLocation()

        result.altitude.shouldBeNull()
    }

    @Test
    fun `Altitude accuracy is the reported vertical accuracy`() {
        val result = androidLocation { verticalAccuracyMeters = 3.5f }.toLocation()

        result.altitudeAccuracy shouldBe 3.5.meters
    }

    @Test
    fun `Altitude accuracy keeps a reported vertical accuracy of zero`() {
        val result = androidLocation { verticalAccuracyMeters = 0f }.toLocation()

        result.altitudeAccuracy shouldBe 0.meters
    }

    @Test
    fun `Altitude accuracy is absent when the reported vertical accuracy is negative`() {
        val result = androidLocation { verticalAccuracyMeters = -1f }.toLocation()

        result.altitudeAccuracy.shouldBeNull()
    }

    @Test
    fun `Altitude accuracy is absent when unreported`() {
        val result = androidLocation().toLocation()

        result.altitudeAccuracy.shouldBeNull()
    }

    @Test
    fun `Speed is the reported speed at the 0_3 meters per second threshold`() {
        val result = androidLocation { speed = 0.3f }.toLocation()

        result.speed shouldBe 0.3f.mps
    }

    @Test
    fun `Speed is absent below 0_3 meters per second`() {
        val result = androidLocation { speed = Math.nextDown(0.3f) }.toLocation()

        result.speed.shouldBeNull()
    }

    @Test
    fun `Speed is absent when unreported`() {
        val result = androidLocation().toLocation()

        result.speed.shouldBeNull()
    }

    @Test
    fun `Speed accuracy is the reported speed accuracy`() {
        val result = androidLocation {
            speed = 5f
            speedAccuracyMetersPerSecond = 1.5f
        }.toLocation()

        result.speedAccuracy shouldBe 1.5f.mps
    }

    @Test
    fun `Speed accuracy is absent when the reported speed accuracy is zero`() {
        val result = androidLocation {
            speed = 5f
            speedAccuracyMetersPerSecond = 0f
        }.toLocation()

        result.speedAccuracy.shouldBeNull()
    }

    @Test
    fun `Speed accuracy is absent when unreported`() {
        val result = androidLocation { speed = 5f }.toLocation()

        result.speedAccuracy.shouldBeNull()
    }

    @Test
    fun `Bearing is the reported bearing at the 0_3 meters per second threshold`() {
        val result = androidLocation {
            speed = 0.3f
            bearing = 271.5f
        }.toLocation()

        result.bearing shouldBe 271.5.degrees
    }

    @Test
    fun `Bearing is absent below 0_3 meters per second`() {
        val result = androidLocation {
            speed = Math.nextDown(0.3f)
            bearing = 271.5f
        }.toLocation()

        result.bearing.shouldBeNull()
    }

    @Test
    fun `Bearing is absent when speed is unreported`() {
        val result = androidLocation { bearing = 271.5f }.toLocation()

        result.bearing.shouldBeNull()
    }

    @Test
    fun `Bearing is absent when unreported`() {
        val result = androidLocation { speed = 5f }.toLocation()

        result.bearing.shouldBeNull()
    }

    @Test
    fun `Bearing accuracy is the reported bearing accuracy at the 0_3 meters per second threshold`() {
        val result = androidLocation {
            speed = 0.3f
            bearingAccuracyDegrees = 4.5f
        }.toLocation()

        result.bearingAccuracy shouldBe 4.5.degrees
    }

    @Test
    fun `Bearing accuracy is absent below 0_3 meters per second`() {
        val result = androidLocation {
            speed = Math.nextDown(0.3f)
            bearingAccuracyDegrees = 4.5f
        }.toLocation()

        result.bearingAccuracy.shouldBeNull()
    }

    @Test
    fun `Bearing accuracy is absent when speed is unreported`() {
        val result = androidLocation { bearingAccuracyDegrees = 4.5f }.toLocation()

        result.bearingAccuracy.shouldBeNull()
    }

    @Test
    fun `Bearing accuracy is absent when unreported`() {
        val result = androidLocation { speed = 5f }.toLocation()

        result.bearingAccuracy.shouldBeNull()
    }

    @Test
    fun `Magnetic declination is present for finite coordinates across the globe`() {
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
    fun `Magnetic declination is computed from the coordinates, altitude, and timestamp`() {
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
    fun `Magnetic declination is computed with an altitude of 0 when altitude is unknown`() {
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
}

private fun androidLocation(configure: AndroidLocation.() -> Unit = {}): AndroidLocation =
    AndroidLocation("test").apply(configure)
