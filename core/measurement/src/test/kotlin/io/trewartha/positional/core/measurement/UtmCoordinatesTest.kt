package io.trewartha.positional.core.measurement

import io.kotest.assertions.throwables.shouldNotThrowAny
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.doubles.shouldBeGreaterThan
import io.kotest.matchers.doubles.shouldBeLessThan
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldNotBeEmpty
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
        context("when in the northern hemisphere") {
            // Northing 5000000m north of the equator is approximately 45°N.
            it("returns a positive latitude") {
                sut(32, Hemisphere.NORTH, 500000.meters, 5000000.meters)
                    .asGeodeticCoordinates().latitude.inDegrees().magnitude.shouldBeGreaterThan(0.0)
            }
        }

        context("when in the southern hemisphere") {
            // Zone 32S, easting 500000m, northing 5000000m is in the southern hemisphere
            it("returns a negative latitude") {
                sut(32, Hemisphere.SOUTH, 500000.meters, 5000000.meters)
                    .asGeodeticCoordinates().latitude.inDegrees().magnitude.shouldBeLessThan(0.0)
            }
        }

        context("when the zone is east of the prime meridian") {
            // Zone 32, easting 500000m is at 9°E.
            it("returns a positive longitude") {
                sut(32, Hemisphere.NORTH, 500000.meters, 5000000.meters)
                    .asGeodeticCoordinates().longitude.inDegrees().magnitude.shouldBeGreaterThan(0.0)
            }
        }
    }

    describe("converting to MGRS coordinates") {
        context("when in the northern hemisphere") {
            it("returns coordinates with a non-empty grid zone designator") {
                sut(32, Hemisphere.NORTH, 500000.meters, 5000000.meters)
                    .asMgrsCoordinates().gridZoneDesignator.shouldNotBeEmpty()
            }
        }

        context("when in the southern hemisphere") {
            it("returns coordinates with a non-empty grid zone designator") {
                sut(32, Hemisphere.SOUTH, 500000.meters, 5000000.meters)
                    .asMgrsCoordinates().gridZoneDesignator.shouldNotBeEmpty()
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

// Half of the samples fall near the valid range, where a bug is likeliest. The rest cover the whole
// domain.
private fun Arb.Companion.zonesBelowOne() = choice(int(-60..0), int(max = -60))

private fun Arb.Companion.zonesAboveSixty() = choice(int(61..120), int(min = 120))

private fun Arb.Companion.negativeUtmMeters() = choice(
    numericDouble(-10_000_000.0, -Double.MIN_VALUE),
    numericDouble(max = -10_000_000.0),
)
