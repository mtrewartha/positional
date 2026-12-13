package io.trewartha.positional.core.measurement

import io.kotest.assertions.throwables.shouldNotThrowAny
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.doubles.plusOrMinus
import io.kotest.matchers.doubles.shouldBeGreaterThan
import io.kotest.matchers.doubles.shouldBeLessThan
import io.kotest.matchers.doubles.shouldBeLessThanOrEqual
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.property.Arb
import io.kotest.property.Exhaustive
import io.kotest.property.PropertyContext
import io.kotest.property.arbitrary.choice
import io.kotest.property.arbitrary.enum
import io.kotest.property.arbitrary.filter
import io.kotest.property.arbitrary.int
import io.kotest.property.arbitrary.numericDouble
import io.kotest.property.checkAll
import io.kotest.property.exhaustive.of
import io.trewartha.positional.core.test.checkExample

class UtmCoordinatesTest : DescribeSpec({

    fun PropertyContext.sut(
        zone: Int = Arb.int(1..60).bind(),
        hemisphere: Hemisphere = Arb.enum<Hemisphere>().bind(),
        easting: Distance = Arb.eastingWithinZone().bind().meters,
        northing: Distance = Arb.northingWithinUtm(hemisphere).bind().meters,
    ) = UtmCoordinates(zone, hemisphere, easting, northing)

    describe("creating UTM coordinates") {
        context("when the zone number is less than 1") {
            it("throws an illegal argument exception") {
                checkAll(Arb.zonesBelowOne()) { zone ->
                    shouldThrow<IllegalArgumentException> { sut(zone = zone) }
                }
            }
        }

        context("when the zone number is 1") {
            it("does not throw an exception") {
                checkExample { shouldNotThrowAny { sut(zone = 1) } }
            }
        }

        context("when the zone number is 60") {
            it("does not throw an exception") {
                checkExample { shouldNotThrowAny { sut(zone = 60) } }
            }
        }

        context("when the zone number is greater than 60") {
            it("throws an illegal argument exception") {
                checkAll(Arb.zonesAboveSixty()) { zone ->
                    shouldThrow<IllegalArgumentException> { sut(zone = zone) }
                }
            }
        }

        context("when the easting is non-finite") {
            it("throws an illegal argument exception") {
                checkAll(Exhaustive.nonFiniteDoubles()) { easting ->
                    shouldThrow<IllegalArgumentException> { sut(easting = easting.meters) }
                }
            }
        }

        context("when the easting is negative") {
            it("throws an illegal argument exception") {
                checkAll(Arb.negativeUtmMeters()) { easting ->
                    shouldThrow<IllegalArgumentException> { sut(easting = easting.meters) }
                }
            }
        }

        context("when the northing is non-finite") {
            it("throws an illegal argument exception") {
                checkAll(Exhaustive.nonFiniteDoubles()) { northing ->
                    shouldThrow<IllegalArgumentException> { sut(northing = northing.meters) }
                }
            }
        }

        context("when the northing is negative") {
            it("throws an illegal argument exception") {
                checkAll(Arb.negativeUtmMeters()) { northing ->
                    shouldThrow<IllegalArgumentException> { sut(northing = northing.meters) }
                }
            }
        }
    }

    describe("converting to UTM coordinates") {
        it("returns the same coordinates") {
            checkAll(Arb.int(1..60), Arb.enum<Hemisphere>(), Arb.eastingWithinZone()) { zone, hemisphere, easting ->
                val coordinates = sut(zone, hemisphere, easting.meters)

                coordinates.asUtmCoordinates().shouldBe(coordinates)
            }
        }
    }

    describe("converting to geodetic coordinates") {
        // Expected values: the CN Tower, from the worked example in
        // https://en.wikipedia.org/wiki/Universal_Transverse_Mercator_coordinate_system
        it("returns the equivalent geodetic coordinates") {
            checkExample {
                sut(17, Hemisphere.NORTH, 630084.meters, 4833438.meters)
                    .asGeodeticCoordinates()
                    .shouldBeNear(43.642567, -79.387139, REFERENCE_TOLERANCE_DEGREES)
            }
        }

        context("when the easting is on the central meridian") {
            it("returns a position on the zone's central meridian") {
                checkAll(Arb.int(1..60), Arb.enum<Hemisphere>()) { zone, hemisphere ->
                    sut(zone, hemisphere, easting = 500_000.meters)
                        .asGeodeticCoordinates().longitude.inDegrees().magnitude
                        .shouldBe(centralMeridianDegrees(zone) plusOrMinus TOLERANCE_DEGREES)
                }
            }
        }

        context("when the easting is east of the central meridian") {
            it("returns a position east of the central meridian") {
                checkAll(Arb.int(1..60), Arb.enum<Hemisphere>(), Arb.numericDouble(1_000.0, 300_000.0)) {
                        zone, hemisphere, offset ->
                    val longitude = sut(zone, hemisphere, easting = (500_000 + offset).meters)
                        .asGeodeticCoordinates().longitude.inDegrees().magnitude

                    // Zone 60 reaches past 180 degrees, so the difference has to wrap.
                    (longitude - centralMeridianDegrees(zone)).mod(360.0)
                        .shouldBeGreaterThan(TOLERANCE_DEGREES)
                        .shouldBeLessThan(180.0)
                }
            }
        }

        context("when in the northern hemisphere") {
            context("when the northing is zero") {
                it("returns a position on the equator") {
                    checkAll(Arb.int(1..60), Arb.eastingWithinZone()) { zone, easting ->
                        sut(zone, Hemisphere.NORTH, easting.meters, 0.meters)
                            .asGeodeticCoordinates().latitude.inDegrees().magnitude
                            .shouldBe(0.0 plusOrMinus TOLERANCE_DEGREES)
                    }
                }
            }
        }

        context("when in the southern hemisphere") {
            context("when the northing is 10,000 kilometers") {
                it("returns a position on the equator") {
                    checkAll(Arb.int(1..60), Arb.eastingWithinZone()) { zone, easting ->
                        sut(zone, Hemisphere.SOUTH, easting.meters, 10_000_000.meters)
                            .asGeodeticCoordinates().latitude.inDegrees().magnitude
                            .shouldBe(0.0 plusOrMinus TOLERANCE_DEGREES)
                    }
                }
            }

            it("returns the position that mirrors the northern one across the equator") {
                checkAll(Arb.int(1..60), Arb.eastingWithinZone(), Arb.metersFromEquator()) { zone, easting, distance ->
                    val north = sut(zone, Hemisphere.NORTH, easting.meters, distance.meters)
                        .asGeodeticCoordinates()

                    sut(zone, Hemisphere.SOUTH, easting.meters, (10_000_000 - distance).meters)
                        .asGeodeticCoordinates()
                        .shouldBeNear(
                            -north.latitude.inDegrees().magnitude,
                            north.longitude.inDegrees().magnitude,
                            TOLERANCE_DEGREES,
                        )
                }
            }
        }

        it("reverses the conversion from geodetic coordinates") {
            checkAll(Arb.latitudeWithinUtm(), Arb.int(1..60), Arb.degreesFromCentralMeridian()) {
                    latitude, zone, offset ->
                val longitude = centralMeridianDegrees(zone) + offset

                GeodeticCoordinates(latitude.degrees, longitude.degrees)
                    .asUtmCoordinates().shouldNotBeNull()
                    .asGeodeticCoordinates()
                    .shouldBeNear(latitude, longitude, TOLERANCE_DEGREES)
            }
        }
    }

    describe("converting to MGRS coordinates") {
        // Expected values: the CN Tower's UTM coordinates, rewritten by hand in MGRS: zone 17,
        // latitude band T, 100 km square PJ, and the easting and northing within that square.
        it("returns the equivalent MGRS coordinates") {
            checkExample {
                sut(17, Hemisphere.NORTH, 630084.meters, 4833438.meters)
                    .asMgrsCoordinates()
                    .shouldBe(MgrsCoordinates("17T", "PJ", 30084.meters, 33438.meters))
            }
        }

        // Stops short of 80°S, where rounding can tip a position into the polar grid, and of 56°N,
        // where the Norway and Svalbard zone exceptions start.
        context("when the latitude is from 79.9°S to 55.9°N") {
            it("keeps the zone number") {
                checkAll(Arb.latitudeWithRegularZones(), Arb.int(1..60), Arb.degreesFromCentralMeridian()) {
                        latitude, zone, offset ->
                    val subject = GeodeticCoordinates(latitude.degrees, (centralMeridianDegrees(zone) + offset).degrees)
                        .asUtmCoordinates().shouldNotBeNull()

                    subject.asMgrsCoordinates().gridZoneDesignator.dropLast(1).shouldBe("$zone")
                }
            }

            it("keeps the easting within the 100 km grid square") {
                checkAll(Arb.latitudeWithRegularZones(), Arb.int(1..60), Arb.degreesFromCentralMeridian()) {
                        latitude, zone, offset ->
                    val subject = GeodeticCoordinates(latitude.degrees, (centralMeridianDegrees(zone) + offset).degrees)
                        .asUtmCoordinates().shouldNotBeNull()

                    subject.asMgrsCoordinates().easting
                        .shouldBeWithinOneMeterInGridSquare(subject.easting)
                }
            }

            it("keeps the northing within the 100 km grid square") {
                checkAll(Arb.latitudeWithRegularZones(), Arb.int(1..60), Arb.degreesFromCentralMeridian()) {
                        latitude, zone, offset ->
                    val subject = GeodeticCoordinates(latitude.degrees, (centralMeridianDegrees(zone) + offset).degrees)
                        .asUtmCoordinates().shouldNotBeNull()

                    subject.asMgrsCoordinates().northing
                        .shouldBeWithinOneMeterInGridSquare(subject.northing)
                }
            }
        }
    }

    describe("converting to a string") {
        context("when the easting is a whole number of meters") {
            context("when the northing is a whole number of meters") {
                it("formats the zone, hemisphere, and zero-padded easting and northing") {
                    checkAll(Arb.int(1..60), Arb.enum<Hemisphere>(), Arb.wholeEastingMeters()) {
                            zone, hemisphere, easting ->
                        val northing = Arb.wholeNorthingMeters(hemisphere).bind()
                        val hemisphereLetter = when (hemisphere) {
                            Hemisphere.NORTH -> "N"
                            Hemisphere.SOUTH -> "S"
                        }

                        sut(zone, hemisphere, easting.meters, northing.meters).toString().shouldBe(
                            "$zone$hemisphereLetter ${easting.padded()}m E ${northing.padded()}m N"
                        )
                    }
                }
            }
        }

        context("when the easting has a fraction of a meter") {
            it("rounds the easting to the nearest meter") {
                checkAll(Arb.wholeEastingMeters(), Arb.fractionOfAMeter()) { easting, fraction ->
                    val subject = sut(easting = (easting + fraction).meters)
                    val rounded = subject.copy(easting = (if (fraction < 0.5) easting else easting + 1).meters)

                    subject.toString().shouldBe(rounded.toString())
                }
            }
        }

        context("when the northing has a fraction of a meter") {
            it("rounds the northing to the nearest meter") {
                checkAll(Arb.enum<Hemisphere>(), Arb.fractionOfAMeter()) { hemisphere, fraction ->
                    val northing = Arb.wholeNorthingMeters(hemisphere).bind()
                    val subject = sut(hemisphere = hemisphere, northing = (northing + fraction).meters)
                    val rounded = subject.copy(northing = (if (fraction < 0.5) northing else northing + 1).meters)

                    subject.toString().shouldBe(rounded.toString())
                }
            }
        }
    }
})

// About a meter of latitude, since the reference UTM coordinates are rounded to whole meters.
private const val REFERENCE_TOLERANCE_DEGREES = 0.00001

// About 10 centimeters of latitude.
private const val TOLERANCE_DEGREES = 0.000001

private const val GRID_SQUARE_METERS = 100_000.0

private fun GeodeticCoordinates.shouldBeNear(latitude: Double, longitude: Double, tolerance: Double) {
    this.latitude.inDegrees().magnitude.shouldBe(latitude plusOrMinus tolerance)
    this.longitude.inDegrees().magnitude.shouldBe(longitude plusOrMinus tolerance)
}

// UTM zones are 6 degrees wide, and zone 1 starts at 180 degrees west.
private fun centralMeridianDegrees(zone: Int): Double = zone * 6.0 - 183.0

// MGRS drops the 100 km digits, so values on either side of a grid square edge are also close.
private fun Distance.shouldBeWithinOneMeterInGridSquare(utmDistance: Distance) {
    val difference = (inMeters().magnitude - utmDistance.inMeters().magnitude).mod(GRID_SQUARE_METERS)
    minOf(difference, GRID_SQUARE_METERS - difference).shouldBeLessThanOrEqual(1.0)
}

private fun Int.padded() = toString().padStart(7, '0')

private fun Arb.Companion.eastingWithinZone() = numericDouble(200_000.0, 800_000.0)

// Leaves room to round up within the range of eastingWithinZone.
private fun Arb.Companion.wholeEastingMeters() = int(200_000..799_999)

// Leaves room to round up within the range of northingWithinUtm.
private fun Arb.Companion.wholeNorthingMeters(hemisphere: Hemisphere) = when (hemisphere) {
    Hemisphere.NORTH -> int(0..9_299_999)
    Hemisphere.SOUTH -> int(1_200_000..9_999_999)
}

// Excludes exactly half a meter, where the direction of rounding is unspecified.
private fun Arb.Companion.fractionOfAMeter() = numericDouble(0.0, 1.0).filter { it < 1.0 && it != 0.5 }

// Northings from about 80°S to 84°N.
private fun Arb.Companion.northingWithinUtm(hemisphere: Hemisphere) = when (hemisphere) {
    Hemisphere.NORTH -> numericDouble(0.0, 9_300_000.0)
    Hemisphere.SOUTH -> numericDouble(1_200_000.0, 10_000_000.0)
}

// Distances that are valid northings in both hemispheres, measured from the equator.
private fun Arb.Companion.metersFromEquator() = numericDouble(0.0, 8_800_000.0)

private fun Arb.Companion.latitudeWithinUtm() = numericDouble(-80.0, 84.0)

private fun Arb.Companion.latitudeWithRegularZones() = numericDouble(-79.9, 55.9)

// Stays clear of the zone edges, where the neighboring zone takes over.
private fun Arb.Companion.degreesFromCentralMeridian() = numericDouble(-2.9, 2.9)

private fun Exhaustive.Companion.nonFiniteDoubles() =
    Exhaustive.of(Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY, Double.NaN)

// Half of the samples fall near the valid range, where a bug is likeliest. The rest cover the whole
// domain.
private fun Arb.Companion.zonesBelowOne() = choice(int(-60..0), int(max = -60))

private fun Arb.Companion.zonesAboveSixty() = choice(int(61..120), int(min = 120))

private fun Arb.Companion.negativeUtmMeters() = choice(
    numericDouble(-10_000_000.0, -Double.MIN_VALUE),
    numericDouble(max = -10_000_000.0),
)
