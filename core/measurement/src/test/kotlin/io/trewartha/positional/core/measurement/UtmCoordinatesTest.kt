package io.trewartha.positional.core.measurement

import io.kotest.assertions.throwables.shouldNotThrowAny
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.doubles.shouldBeGreaterThan
import io.kotest.matchers.doubles.plusOrMinus
import io.kotest.matchers.doubles.shouldBeLessThan
import io.kotest.matchers.doubles.shouldBeLessThanOrEqual
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.property.Arb
import io.kotest.property.Exhaustive
import io.kotest.property.arbitrary.choice
import io.kotest.property.arbitrary.enum
import io.kotest.property.arbitrary.int
import io.kotest.property.arbitrary.numericDouble
import io.kotest.property.checkAll
import io.kotest.property.exhaustive.of

class UtmCoordinatesTest : DescribeSpec({

    fun sut(zone: Int, hemisphere: Hemisphere, easting: Distance, northing: Distance) =
        UtmCoordinates(zone, hemisphere, easting, northing)

    describe("creating UTM coordinates") {
        context("when the zone number is less than 1") {
            it("throws an illegal argument exception") {
                checkAll(Arb.zonesBelowOne()) { zone ->
                    shouldThrow<IllegalArgumentException> {
                        sut(
                            zone,
                            Arb.enum<Hemisphere>().bind(),
                            Arb.numericDouble(200_000.0, 800_000.0).bind().meters,
                            Arb.numericDouble(2_000_000.0, 8_000_000.0).bind().meters,
                        )
                    }
                }
            }
        }

        context("when the zone number is 1") {
            it("does not throw an exception") {
                shouldNotThrowAny { sut(1, Hemisphere.NORTH, 500000.meters, 4649776.meters) }
            }
        }

        context("when the zone number is 60") {
            it("does not throw an exception") {
                shouldNotThrowAny { sut(60, Hemisphere.NORTH, 500000.meters, 4649776.meters) }
            }
        }

        context("when the zone number is greater than 60") {
            it("throws an illegal argument exception") {
                checkAll(Arb.zonesAboveSixty()) { zone ->
                    shouldThrow<IllegalArgumentException> {
                        sut(
                            zone,
                            Arb.enum<Hemisphere>().bind(),
                            Arb.numericDouble(200_000.0, 800_000.0).bind().meters,
                            Arb.numericDouble(2_000_000.0, 8_000_000.0).bind().meters,
                        )
                    }
                }
            }
        }

        context("when the easting is non-finite") {
            it("throws an illegal argument exception") {
                checkAll(Exhaustive.of(Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY, Double.NaN)) { easting ->
                    shouldThrow<IllegalArgumentException> {
                        sut(
                            Arb.int(1..60).bind(),
                            Arb.enum<Hemisphere>().bind(),
                            easting.meters,
                            Arb.numericDouble(2_000_000.0, 8_000_000.0).bind().meters,
                        )
                    }
                }
            }
        }

        context("when the easting is negative") {
            it("throws an illegal argument exception") {
                checkAll(Arb.negativeUtmMeters()) { easting ->
                    shouldThrow<IllegalArgumentException> {
                        sut(
                            Arb.int(1..60).bind(),
                            Arb.enum<Hemisphere>().bind(),
                            easting.meters,
                            Arb.numericDouble(2_000_000.0, 8_000_000.0).bind().meters,
                        )
                    }
                }
            }
        }

        context("when the northing is non-finite") {
            it("throws an illegal argument exception") {
                checkAll(Exhaustive.of(Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY, Double.NaN)) { northing ->
                    shouldThrow<IllegalArgumentException> {
                        sut(
                            Arb.int(1..60).bind(),
                            Arb.enum<Hemisphere>().bind(),
                            Arb.numericDouble(200_000.0, 800_000.0).bind().meters,
                            northing.meters,
                        )
                    }
                }
            }
        }

        context("when the northing is negative") {
            it("throws an illegal argument exception") {
                checkAll(Arb.negativeUtmMeters()) { northing ->
                    shouldThrow<IllegalArgumentException> {
                        sut(
                            Arb.int(1..60).bind(),
                            Arb.enum<Hemisphere>().bind(),
                            Arb.numericDouble(200_000.0, 800_000.0).bind().meters,
                            northing.meters,
                        )
                    }
                }
            }
        }
    }

    describe("converting to UTM coordinates") {
        it("returns the same coordinates") {
            val coordinates = sut(1, Hemisphere.NORTH, 12345.6789.meters, 987654.321.meters)
            coordinates.asUtmCoordinates().shouldBe(coordinates)
        }
    }

    describe("converting to geodetic coordinates") {
        // Reference position: the CN Tower, from the worked example in
        // https://en.wikipedia.org/wiki/Universal_Transverse_Mercator_coordinate_system
        context("for the coordinates of a known landmark") {
            it("returns the latitude of the landmark") {
                sut(17, Hemisphere.NORTH, 630084.meters, 4833438.meters)
                    .asGeodeticCoordinates().latitude.inDegrees().magnitude
                    .shouldBe(43.642567 plusOrMinus REFERENCE_TOLERANCE_DEGREES)
            }

            it("returns the longitude of the landmark") {
                sut(17, Hemisphere.NORTH, 630084.meters, 4833438.meters)
                    .asGeodeticCoordinates().longitude.inDegrees().magnitude
                    .shouldBe(-79.387139 plusOrMinus REFERENCE_TOLERANCE_DEGREES)
            }
        }

        context("when the easting is on the central meridian") {
            it("returns the longitude of the zone's central meridian") {
                checkAll(Arb.int(1..60), Arb.enum<Hemisphere>()) { zone, hemisphere ->
                    sut(zone, hemisphere, 500_000.meters, Arb.northingWithinUtm(hemisphere).bind().meters)
                        .asGeodeticCoordinates().longitude.inDegrees().magnitude
                        .shouldBe(centralMeridianDegrees(zone) plusOrMinus TOLERANCE_DEGREES)
                }
            }
        }

        context("when in the northern hemisphere") {
            context("when the northing is zero") {
                it("returns a latitude on the equator") {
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
                it("returns a latitude on the equator") {
                    checkAll(Arb.int(1..60), Arb.eastingWithinZone()) { zone, easting ->
                        sut(zone, Hemisphere.SOUTH, easting.meters, 10_000_000.meters)
                            .asGeodeticCoordinates().latitude.inDegrees().magnitude
                            .shouldBe(0.0 plusOrMinus TOLERANCE_DEGREES)
                    }
                }
            }

            it("returns the latitude that mirrors the northern one the same distance from the equator") {
                checkAll(Arb.int(1..60), Arb.eastingWithinZone(), Arb.metersFromEquator()) { zone, easting, distance ->
                    val north = sut(zone, Hemisphere.NORTH, easting.meters, distance.meters)
                    val south = sut(zone, Hemisphere.SOUTH, easting.meters, (10_000_000 - distance).meters)

                    south.asGeodeticCoordinates().latitude.inDegrees().magnitude.shouldBe(
                        -north.asGeodeticCoordinates().latitude.inDegrees().magnitude plusOrMinus TOLERANCE_DEGREES
                    )
                }
            }
        }

        context("when the easting is east of the central meridian") {
            it("returns a longitude east of the central meridian") {
                checkAll(Arb.int(1..60), Arb.enum<Hemisphere>(), Arb.numericDouble(1_000.0, 300_000.0)) {
                        zone, hemisphere, offset ->
                    val northing = Arb.northingWithinUtm(hemisphere).bind()

                    val longitude = sut(zone, hemisphere, (500_000 + offset).meters, northing.meters)
                        .asGeodeticCoordinates().longitude.inDegrees().magnitude

                    // Zone 60 reaches past 180 degrees, so the difference has to wrap.
                    (longitude - centralMeridianDegrees(zone)).mod(360.0)
                        .shouldBeGreaterThan(TOLERANCE_DEGREES)
                        .shouldBeLessThan(180.0)
                }
            }
        }

        context("for the UTM coordinates of a geodetic position") {
            it("returns the latitude of that position") {
                checkAll(Arb.latitudeWithinUtm(), Arb.int(1..60), Arb.degreesFromCentralMeridian()) {
                        latitude, zone, offset ->
                    val longitude = centralMeridianDegrees(zone) + offset
                    val position = GeodeticCoordinates(latitude.degrees, longitude.degrees)

                    position.asUtmCoordinates().shouldNotBeNull()
                        .asGeodeticCoordinates().latitude.inDegrees().magnitude
                        .shouldBe(latitude plusOrMinus TOLERANCE_DEGREES)
                }
            }

            it("returns the longitude of that position") {
                checkAll(Arb.latitudeWithinUtm(), Arb.int(1..60), Arb.degreesFromCentralMeridian()) {
                        latitude, zone, offset ->
                    val longitude = centralMeridianDegrees(zone) + offset
                    val position = GeodeticCoordinates(latitude.degrees, longitude.degrees)

                    position.asUtmCoordinates().shouldNotBeNull()
                        .asGeodeticCoordinates().longitude.inDegrees().magnitude
                        .shouldBe(longitude plusOrMinus TOLERANCE_DEGREES)
                }
            }
        }
    }

    describe("converting to MGRS coordinates") {
        // The CN Tower's UTM coordinates, rewritten by hand in MGRS: zone 17, latitude band T, and
        // 100 km square PJ.
        context("for the coordinates of a known landmark") {
            it("returns the grid zone designator of the landmark") {
                sut(17, Hemisphere.NORTH, 630084.meters, 4833438.meters)
                    .asMgrsCoordinates().gridZoneDesignator.shouldBe("17T")
            }

            it("returns the grid square ID of the landmark") {
                sut(17, Hemisphere.NORTH, 630084.meters, 4833438.meters)
                    .asMgrsCoordinates().gridSquareID.shouldBe("PJ")
            }
        }

        context("for a position from just north of 80°S to south of the zone exceptions") {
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
        context("when in the northern hemisphere") {
            context("when the zone number has one digit") {
                it("formats the zone, hemisphere, easting, and northing") {
                    sut(1, Hemisphere.NORTH, 12345.6789.meters, 987654.321.meters)
                        .toString()
                        .shouldBe("1N\u00A00012346m\u00A0E\u00A00987654m\u00A0N")
                }
            }
        }

        context("when in the southern hemisphere") {
            context("when the zone number has two digits") {
                it("formats the zone, hemisphere, easting, and northing") {
                    sut(32, Hemisphere.SOUTH, 500000.meters, 5000000.meters)
                        .toString()
                        .shouldBe("32S\u00A00500000m\u00A0E\u00A05000000m\u00A0N")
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

// UTM zones are 6 degrees wide, and zone 1 starts at 180 degrees west.
private fun centralMeridianDegrees(zone: Int): Double = zone * 6.0 - 183.0

// MGRS drops the 100 km digits, so values on either side of a grid square edge are also close.
private fun Distance.shouldBeWithinOneMeterInGridSquare(utmDistance: Distance) {
    val difference = (inMeters().magnitude - utmDistance.inMeters().magnitude).mod(GRID_SQUARE_METERS)
    minOf(difference, GRID_SQUARE_METERS - difference).shouldBeLessThanOrEqual(1.0)
}

private fun Arb.Companion.eastingWithinZone() = numericDouble(200_000.0, 800_000.0)

// Northings from about 80°S to 84°N.
private fun Arb.Companion.northingWithinUtm(hemisphere: Hemisphere) = when (hemisphere) {
    Hemisphere.NORTH -> numericDouble(0.0, 9_300_000.0)
    Hemisphere.SOUTH -> numericDouble(1_200_000.0, 10_000_000.0)
}

// Distances that are valid northings in both hemispheres, measured from the equator.
private fun Arb.Companion.metersFromEquator() = numericDouble(0.0, 8_800_000.0)

private fun Arb.Companion.latitudeWithinUtm() = numericDouble(-80.0, 84.0)

// Stops short of 80°S, where rounding can tip a position into the polar grid, and of 56°N, where
// the Norway and Svalbard zone exceptions start.
private fun Arb.Companion.latitudeWithRegularZones() = numericDouble(-79.9, 55.9)

// Stays clear of the zone edges, where the neighboring zone takes over.
private fun Arb.Companion.degreesFromCentralMeridian() = numericDouble(-2.9, 2.9)

// Half of the samples fall near the valid range, where a bug is likeliest. The rest cover the whole
// domain.
private fun Arb.Companion.zonesBelowOne() = choice(int(-60..0), int(max = -60))

private fun Arb.Companion.zonesAboveSixty() = choice(int(61..120), int(min = 120))

private fun Arb.Companion.negativeUtmMeters() = choice(
    numericDouble(-10_000_000.0, -Double.MIN_VALUE),
    numericDouble(max = -10_000_000.0),
)
