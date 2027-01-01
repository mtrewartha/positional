package io.trewartha.positional.location.ui.format

import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import io.trewartha.positional.core.measurement.GeodeticCoordinates
import io.trewartha.positional.core.measurement.Hemisphere
import io.trewartha.positional.core.measurement.UtmCoordinates
import io.trewartha.positional.core.measurement.degrees
import io.trewartha.positional.core.measurement.meters
import java.util.Locale

class UtmFormatterSpec : DescribeSpec({

    fun sut() = UtmFormatter(Locale.US)

    describe("formatting for display") {
        context("when there are no coordinates") {
            it("returns three null lines") {
                val result = sut().formatForDisplay(null)

                result.shouldContainExactly(null, null, null)
            }
        }

        context("when the coordinates are in the northern hemisphere") {
            it("returns the zone with N, then the rounded and padded easting and northing") {
                val coordinates =
                    UtmCoordinates(1, Hemisphere.NORTH, 123456.7.meters, 765432.1.meters)

                val result = sut().formatForDisplay(coordinates)

                result.shouldContainExactly("1N", "0123457m\u00A0E", "0765432m\u00A0N")
            }
        }

        context("when the coordinates are in the southern hemisphere") {
            it("returns the zone with S, then the rounded and padded easting and northing") {
                val coordinates =
                    UtmCoordinates(23, Hemisphere.SOUTH, 683477.8.meters, 7460685.5.meters)

                val result = sut().formatForDisplay(coordinates)

                result.shouldContainExactly("23S", "0683478m\u00A0E", "7460686m\u00A0N")
            }
        }

        context("when the coordinates are geodetic") {
            it("returns the equivalent UTM lines") {
                val coordinates = GeodeticCoordinates(40.689247.degrees, (-74.044502).degrees)

                val result = sut().formatForDisplay(coordinates)

                result.shouldContainExactly("18N", "0580736m\u00A0E", "4504700m\u00A0N")
            }
        }
    }

    describe("formatting for copy") {
        context("when the coordinates are in the northern hemisphere") {
            it("returns the display lines joined by non-breaking spaces") {
                val coordinates =
                    UtmCoordinates(1, Hemisphere.NORTH, 123456.7.meters, 765432.1.meters)

                val result = sut().formatForCopy(coordinates)

                result shouldBe "1N\u00A00123457m\u00A0E\u00A00765432m\u00A0N"
            }
        }

        context("when the coordinates are in the southern hemisphere") {
            it("returns the display lines joined by non-breaking spaces") {
                val coordinates =
                    UtmCoordinates(23, Hemisphere.SOUTH, 683477.8.meters, 7460685.5.meters)

                val result = sut().formatForCopy(coordinates)

                result shouldBe "23S\u00A00683478m\u00A0E\u00A07460686m\u00A0N"
            }
        }

        context("when the coordinates are geodetic") {
            it("returns the equivalent UTM coordinates") {
                val coordinates = GeodeticCoordinates(40.689247.degrees, (-74.044502).degrees)

                val result = sut().formatForCopy(coordinates)

                result shouldBe "18N\u00A00580736m\u00A0E\u00A04504700m\u00A0N"
            }
        }
    }
})
