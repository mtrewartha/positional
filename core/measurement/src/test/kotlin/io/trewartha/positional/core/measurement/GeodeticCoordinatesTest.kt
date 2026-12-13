package io.trewartha.positional.core.measurement

import earth.worldwind.geom.Angle as WorldWindAngle
import earth.worldwind.geom.coords.MGRSCoord
import earth.worldwind.geom.coords.UTMCoord
import io.kotest.assertions.withClue
import io.kotest.core.annotation.Isolate
import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.doubles.plusOrMinus
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldEndWith
import io.kotest.matchers.string.shouldMatch
import io.kotest.matchers.string.shouldStartWith
import io.kotest.property.Arb
import io.kotest.property.Exhaustive
import io.kotest.property.arbitrary.filter
import io.kotest.property.arbitrary.int
import io.kotest.property.arbitrary.map
import io.kotest.property.arbitrary.numericDouble
import io.kotest.property.arbitrary.string
import io.kotest.property.checkAll
import io.kotest.property.exhaustive.cartesian
import io.kotest.property.exhaustive.collection
import io.kotest.property.exhaustive.ints
import io.trewartha.positional.core.test.checkExample
import java.util.Locale

@Isolate // Some tests change the JVM default locale, which specs running concurrently would observe
class GeodeticCoordinatesTest : DescribeSpec({

    // Many complicated tests would be required to properly verify conversion between coordinates
    // formats. These tests would be difficult to make comprehensive for every location on Earth
    // since there are so many nuances in the various formats. They would also be very error-prone.
    // WorldWind's coordinates conversions are highly trusted, so we verify against them instead.

    fun sut(latitude: Angle, longitude: Angle) = GeodeticCoordinates(latitude, longitude)

    describe("converting to geodetic coordinates") {
        it("returns the original coordinates") {
            checkAll(Exhaustive.geodeticCoordinates()) { coordinates ->
                coordinates.asGeodeticCoordinates().shouldBe(coordinates)
            }
        }
    }

    describe("converting to MGRS") {
        it("matches the WorldWind conversion") {
            checkAll(Exhaustive.geodeticCoordinates()) { coordinates ->
                val result = coordinates.asMgrsCoordinates().toString()
                val worldWindMgrsConversion = coordinates.toWorldWindMgrsString()
                withClue("Unexpected result for $coordinates") {
                    result.filterWordCharacters()
                        .shouldBe(worldWindMgrsConversion.filterWordCharacters().trimStart('0'))
                }
            }
        }
    }

    describe("converting to UTM") {
        context("when the latitude is from -80° to 84°") {
            it("matches the WorldWind conversion") {
                checkAll(Exhaustive.geodeticCoordinates(latitudes = -80..84)) { coordinates ->
                    val result = coordinates.asUtmCoordinates()
                    val worldWindUtmResult = coordinates.toWorldWindUtmCoordinates()
                    withClue("Unexpected result for $coordinates") {
                        result.shouldNotBeNull()
                        result.zone.shouldBe(worldWindUtmResult.zone)
                        result.hemisphere.shouldBe(
                            when (worldWindUtmResult.hemisphere) {
                                earth.worldwind.geom.coords.Hemisphere.N -> Hemisphere.NORTH
                                earth.worldwind.geom.coords.Hemisphere.S -> Hemisphere.SOUTH
                            }
                        )
                        result.easting.shouldBe(worldWindUtmResult.easting.meters)
                        result.northing.shouldBe(worldWindUtmResult.northing.meters)
                    }
                }
            }
        }

        context("when the latitude is north of 84°") {
            it("returns null") {
                checkAll(Exhaustive.geodeticCoordinates(latitudes = 85..90)) { coordinates ->
                    withClue("Unexpected result for $coordinates") {
                        coordinates.asUtmCoordinates().shouldBeNull()
                    }
                }
            }
        }

        context("when the latitude is south of -80°") {
            it("returns null") {
                checkAll(Exhaustive.geodeticCoordinates(latitudes = -90..-81)) { coordinates ->
                    withClue("Unexpected result for $coordinates") {
                        coordinates.asUtmCoordinates().shouldBeNull()
                    }
                }
            }
        }
    }

    describe("converting to a string") {
        it("separates the values with a comma") {
            checkAll(Exhaustive.geodeticCoordinates()) { coordinates ->
                coordinates.toString().shouldContain(", ")
            }
        }

        context("when the latitude has more than five decimal places") {
            it("rounds the latitude to the nearest fifth decimal place") {
                checkAll(Arb.degreesWithSixDecimalPlaces(90)) { latitude ->
                    val longitude = Arb.numericDouble(-180.0, 180.0).bind()
                    sut(latitude.degrees, longitude.degrees)
                        .toString()
                        .substringBefore(", ")
                        .shouldBeRoundedToFiveDecimalPlaces(latitude)
                }
            }
        }

        context("when the longitude has more than five decimal places") {
            it("rounds the longitude to the nearest fifth decimal place") {
                checkAll(Arb.degreesWithSixDecimalPlaces(180)) { longitude ->
                    val latitude = Arb.numericDouble(-90.0, 90.0).bind()
                    sut(latitude.degrees, longitude.degrees)
                        .toString()
                        .substringAfter(", ")
                        .shouldBeRoundedToFiveDecimalPlaces(longitude)
                }
            }
        }

        context("when the latitude differs from the longitude") {
            it("puts the latitude before the longitude") {
                val result = sut(1.degrees, (-2).degrees).toString()
                result.shouldStartWith("1.00000")
                result.shouldEndWith("-2.00000")
            }
        }

        context("when the coordinates are at the origin") {
            it("formats each value with exactly five decimal places") {
                sut(0.degrees, 0.degrees).toString().shouldBe("0.00000, 0.00000")
            }
        }
    }

    describe("conversion to a geo: URI") {
        context("in a locale that uses a period decimal separator") {
            it("uses plain decimal degrees") {
                val examples = Exhaustive.collection(
                    listOf(
                        GeoUriExample(52.52, 13.405, "52.520000,13.405000"),
                        GeoUriExample(-33.8688, 151.2093, "-33.868800,151.209300"),
                        GeoUriExample(1.23456789, -1.23456789, "1.234568,-1.234568"),
                        GeoUriExample(90.0, 180.0, "90.000000,180.000000"),
                        GeoUriExample(-90.0, -180.0, "-90.000000,-180.000000"),
                        GeoUriExample(0.0, 0.0, "0.000000,0.000000"),
                    )
                )
                checkAll(examples) { (latitude, longitude, expected) ->
                    withDefaultLocale(Locale.US) {
                        sut(latitude.degrees, longitude.degrees).toUri(Arb.string().bind())
                    }.shouldStartWith("geo:$expected?q=$expected(")
                }
            }
        }

        context("in a locale that uses a non-period decimal separator") {
            it("uses periods as decimal separators") {
                val examples = Exhaustive.collection(
                    listOf(
                        GeoUriExample(52.52, 13.405, "52.520000,13.405000"),
                        GeoUriExample(-33.8688, 151.2093, "-33.868800,151.209300"),
                        GeoUriExample(0.5, -0.5, "0.500000,-0.500000"),
                    )
                )
                checkAll(examples) { (latitude, longitude, expected) ->
                    withDefaultLocale(Locale.GERMANY) {
                        sut(latitude.degrees, longitude.degrees).toUri(Arb.string().bind())
                    }.shouldStartWith("geo:$expected?q=$expected(")
                }
            }
        }

        context("when a coordinate rounds to zero from below") {
            it("shows zero without a sign") {
                val examples = Exhaustive.collection(
                    listOf(
                        GeoUriExample(-0.0000001, -0.0, "0.000000,0.000000"),
                        GeoUriExample(-0.0000004, 0.0000004, "0.000000,0.000000"),
                        GeoUriExample(-0.0000001, 5.0, "0.000000,5.000000"),
                    )
                )
                checkAll(examples) { (latitude, longitude, expected) ->
                    sut(latitude.degrees, longitude.degrees).toUri(Arb.string().bind())
                        .shouldStartWith("geo:$expected?q=$expected(")
                }
            }
        }

        context("when the label contains spaces, commas, colons, and parentheses") {
            it("percent-encodes the label") {
                checkExample {
                    sut(
                        Arb.numericDouble(-90.0, 90.0).bind().degrees,
                        Arb.numericDouble(-180.0, 180.0).bind().degrees,
                    ).toUri("Nov 18, 2026 (5:30 PM)")
                        .shouldEndWith("(Nov%2018%2C%202026%20%285%3A30%20PM%29)")
                }
            }
        }
    }
})

private fun Exhaustive.Companion.geodeticCoordinates(latitudes: IntRange = -90..90) =
    cartesian(Exhaustive.ints(latitudes), Exhaustive.ints(-180..180)) { lat, lon ->
        GeodeticCoordinates(lat.degrees, lon.degrees)
    }

private fun Arb.Companion.degreesWithSixDecimalPlaces(limit: Int): Arb<Double> =
    int(-limit * 1_000_000..limit * 1_000_000)
        .filter { it % 10 != 0 }
        .map { it / 1_000_000.0 }

private fun String.shouldBeRoundedToFiveDecimalPlaces(original: Double) {
    shouldMatch("""-?\d+\.\d{5}""")
    // Half of the fifth decimal place, plus slack for floating-point error
    toDouble().shouldBe(original plusOrMinus 0.000005 + 1e-12)
}

private fun GeodeticCoordinates.toWorldWindUtmCoordinates() = UTMCoord.fromLatLon(
    WorldWindAngle.fromDegrees(latitude.inDegrees().magnitude),
    WorldWindAngle.fromDegrees(longitude.inDegrees().magnitude)
)

private fun GeodeticCoordinates.toWorldWindMgrsString() = MGRSCoord.fromLatLon(
    WorldWindAngle.fromDegrees(latitude.inDegrees().magnitude),
    WorldWindAngle.fromDegrees(longitude.inDegrees().magnitude)
).toString()

private fun String.filterWordCharacters() = replace(Regex("\\W"), "")

private fun <T> withDefaultLocale(locale: Locale, block: () -> T): T {
    val original = Locale.getDefault()
    Locale.setDefault(locale)
    try {
        return block()
    } finally {
        Locale.setDefault(original)
    }
}

private data class GeoUriExample(
    val latitude: Double,
    val longitude: Double,
    val expectedCoordinates: String,
)
