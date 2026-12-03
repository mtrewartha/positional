package io.trewartha.positional.core.measurement

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.doubles.shouldBeGreaterThan
import io.kotest.matchers.doubles.shouldBeLessThan
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldEndWith
import io.kotest.matchers.string.shouldStartWith
import io.kotest.property.Arb
import io.kotest.property.Exhaustive
import io.kotest.property.arbitrary.choice
import io.kotest.property.arbitrary.int
import io.kotest.property.arbitrary.numericDouble
import io.kotest.property.checkAll
import io.kotest.property.exhaustive.of
import kotlin.math.roundToInt

class MgrsCoordinatesTest : DescribeSpec({

    fun sut(gridZoneDesignator: String, gridSquareID: String, easting: Distance, northing: Distance) =
        MgrsCoordinates(gridZoneDesignator, gridSquareID, easting, northing)

    describe("construction") {
        context("with an empty grid zone designator") {
            it("throws an IllegalArgumentException") {
                shouldThrow<IllegalArgumentException> { sut("", "AA", 0.meters, 0.meters) }
            }
        }

        context("with a one-letter grid square ID") {
            it("throws an IllegalArgumentException") {
                shouldThrow<IllegalArgumentException> { sut("1C", "A", 0.meters, 0.meters) }
            }
        }

        context("with a non-finite easting") {
            it("throws an IllegalArgumentException") {
                checkAll(
                    Exhaustive.of(Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY, Double.NaN)
                ) { easting ->
                    shouldThrow<IllegalArgumentException> {
                        sut("1C", "AA", easting.meters, Arb.int(0..99_999).bind().meters)
                    }
                }
            }
        }

        context("with a negative easting") {
            it("throws an IllegalArgumentException") {
                checkAll(Arb.negativeGridMeters()) { easting ->
                    shouldThrow<IllegalArgumentException> {
                        sut("1C", "AA", easting.meters, Arb.int(0..99_999).bind().meters)
                    }
                }
            }
        }

        context("with an easting that exceeds the 100 km grid square") {
            it("throws an IllegalArgumentException") {
                checkAll(Arb.metersBeyondGridSquare()) { easting ->
                    shouldThrow<IllegalArgumentException> {
                        sut("1C", "AA", easting.meters, Arb.int(0..99_999).bind().meters)
                    }
                }
            }
        }

        context("with a non-finite northing") {
            it("throws an IllegalArgumentException") {
                checkAll(
                    Exhaustive.of(Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY, Double.NaN)
                ) { northing ->
                    shouldThrow<IllegalArgumentException> {
                        sut("1C", "AA", Arb.int(0..99_999).bind().meters, northing.meters)
                    }
                }
            }
        }

        context("with a negative northing") {
            it("throws an IllegalArgumentException") {
                checkAll(Arb.negativeGridMeters()) { northing ->
                    shouldThrow<IllegalArgumentException> {
                        sut("1C", "AA", Arb.int(0..99_999).bind().meters, northing.meters)
                    }
                }
            }
        }

        context("with a northing that exceeds the 100 km grid square") {
            it("throws an IllegalArgumentException") {
                checkAll(Arb.metersBeyondGridSquare()) { northing ->
                    shouldThrow<IllegalArgumentException> {
                        sut("1C", "AA", Arb.int(0..99_999).bind().meters, northing.meters)
                    }
                }
            }
        }
    }

    describe("converting to a string") {
        context("when the easting is at least 10,000 meters") {
            context("when the northing is at least 10,000 meters") {
                it("concatenates the GZD, grid square ID, rounded easting, and rounded northing") {
                    sut("31N", "AA", 12345.6.meters, 65432.1.meters)
                        .toString()
                        .shouldBe("31NAA1234665432")
                }
            }
        }

        context("when the easting is less than 10,000 meters") {
            context("when the easting is a whole number of meters") {
                it("zero-pads the easting to five digits") {
                    checkAll(Arb.int(0..9_999)) { easting ->
                        sut("31N", "AA", easting.meters, Arb.int(0..99_999).bind().meters)
                            .toString()
                            .shouldStartWith("31NAA" + "$easting".padStart(5, '0'))
                    }
                }
            }
        }

        context("when the northing is less than 10,000 meters") {
            context("when the northing is a whole number of meters") {
                it("zero-pads the northing to five digits") {
                    checkAll(Arb.int(0..9_999)) { northing ->
                        sut("31N", "AA", Arb.int(0..99_999).bind().meters, northing.meters)
                            .toString()
                            .shouldEndWith("$northing".padStart(5, '0'))
                    }
                }
            }
        }

        context("with a polar grid zone designator") {
            it("concatenates the single-letter GZD, grid square ID, rounded easting, and rounded northing") {
                val polar = GeodeticCoordinates(85.0.degrees, 0.0.degrees).asMgrsCoordinates()
                polar.toString().shouldBe(
                    "${polar.gridZoneDesignator}${polar.gridSquareID}" +
                        "${polar.easting.inRoundedAndPaddedMeters()}${polar.northing.inRoundedAndPaddedMeters()}"
                )
            }
        }
    }

    describe("converting to MGRS coordinates") {
        it("returns the same coordinates") {
            val coordinates = sut("31N", "AA", 12345.6.meters, 65432.1.meters)
            coordinates.asMgrsCoordinates().shouldBe(coordinates)
        }
    }

    describe("converting to geodetic coordinates") {
        context("in a northern hemisphere zone") {
            it("returns geodetic coordinates with a positive latitude") {
                sut("31N", "AA", 50000.0.meters, 50000.0.meters)
                    .asGeodeticCoordinates()
                    .latitude
                    .inDegrees()
                    .magnitude
                    .shouldBeGreaterThan(0.0)
            }
        }

        context("in a southern hemisphere zone") {
            it("returns geodetic coordinates with a negative latitude") {
                GeodeticCoordinates((-35.0).degrees, 3.0.degrees)
                    .asMgrsCoordinates()
                    .asGeodeticCoordinates()
                    .latitude
                    .inDegrees()
                    .magnitude
                    .shouldBeLessThan(0.0)
            }
        }

        context("in an eastern hemisphere zone") {
            it("returns geodetic coordinates with a positive longitude") {
                GeodeticCoordinates(35.0.degrees, 3.0.degrees)
                    .asMgrsCoordinates()
                    .asGeodeticCoordinates()
                    .longitude
                    .inDegrees()
                    .magnitude
                    .shouldBeGreaterThan(0.0)
            }
        }

        context("in a western hemisphere zone") {
            it("returns geodetic coordinates with a negative longitude") {
                GeodeticCoordinates(40.0.degrees, (-70.0).degrees)
                    .asMgrsCoordinates()
                    .asGeodeticCoordinates()
                    .longitude
                    .inDegrees()
                    .magnitude
                    .shouldBeLessThan(0.0)
            }
        }

        context("in a polar zone") {
            context("in the northern hemisphere") {
                it("returns geodetic coordinates with a latitude above 84 degrees") {
                    GeodeticCoordinates(85.0.degrees, 0.0.degrees)
                        .asMgrsCoordinates()
                        .asGeodeticCoordinates()
                        .latitude
                        .inDegrees()
                        .magnitude
                        .shouldBeGreaterThan(84.0)
                }
            }
        }
    }

    describe("converting to UTM coordinates") {
        context("in a non-polar zone") {
            context("in the northern hemisphere") {
                it("returns non-null UTM coordinates") {
                    sut("31N", "AA", 50000.0.meters, 50000.0.meters)
                        .asUtmCoordinates()
                        .shouldNotBeNull()
                }
            }

            context("in the southern hemisphere") {
                it("returns non-null UTM coordinates") {
                    GeodeticCoordinates((-35.0).degrees, 3.0.degrees)
                        .asMgrsCoordinates()
                        .asUtmCoordinates()
                        .shouldNotBeNull()
                }
            }
        }

        context("in a polar zone") {
            context("in the northern hemisphere") {
                it("returns null") {
                    GeodeticCoordinates(85.0.degrees, 0.0.degrees)
                        .asMgrsCoordinates()
                        .asUtmCoordinates()
                        .shouldBeNull()
                }
            }

            context("in the southern hemisphere") {
                it("returns null") {
                    GeodeticCoordinates((-85.0).degrees, 0.0.degrees)
                        .asMgrsCoordinates()
                        .asUtmCoordinates()
                        .shouldBeNull()
                }
            }
        }
    }
})

private fun Distance.inRoundedAndPaddedMeters(): String =
    inMeters().magnitude.roundToInt().toString().padStart(
        MgrsCoordinates.EASTING_NORTHING_LENGTH,
        MgrsCoordinates.EASTING_NORTHING_PAD_CHAR
    )

// Half of the samples fall within a grid square of the valid range, where a bug is likeliest. The
// rest cover the whole domain.
private fun Arb.Companion.negativeGridMeters() = choice(
    numericDouble(-100_000.0, -Double.MIN_VALUE),
    numericDouble(max = -100_000.0),
)

private fun Arb.Companion.metersBeyondGridSquare() = choice(
    numericDouble(100_000.0, 200_000.0),
    numericDouble(min = 200_000.0),
)
