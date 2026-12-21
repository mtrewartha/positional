package io.trewartha.positional.location.ui.format

import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import io.trewartha.positional.core.measurement.GeodeticCoordinates
import io.trewartha.positional.core.measurement.MgrsCoordinates
import io.trewartha.positional.core.measurement.degrees
import io.trewartha.positional.core.measurement.meters

class MgrsFormatterTest : DescribeSpec({

    fun sut() = MgrsFormatter()

    describe("formatting for display") {
        context("when there are no coordinates") {
            it("returns three null lines") {
                val result = sut().formatForDisplay(null)

                result.shouldContainExactly(null, null, null)
            }
        }

        context("when the coordinates are MGRS") {
            it("returns the grid zone and square, then the rounded and padded easting and northing") {
                val coordinates = MgrsCoordinates("31N", "AA", 12345.5.meters, 432.4.meters)

                val result = sut().formatForDisplay(coordinates)

                result.shouldContainExactly("31N\u00A0AA", "12346", "00432")
            }
        }

        context("when the coordinates are geodetic") {
            context("when the location is between 80°S and 84°N") {
                it("returns the equivalent MGRS lines") {
                    val coordinates =
                        GeodeticCoordinates(40.689247.degrees, (-74.044502).degrees)

                    val result = sut().formatForDisplay(coordinates)

                    result.shouldContainExactly("18T\u00A0WL", "80736", "04700")
                }
            }

            context("when the location is north of 84°N") {
                it("returns the equivalent polar MGRS lines") {
                    val coordinates = GeodeticCoordinates(85.degrees, 45.degrees)

                    val result = sut().formatForDisplay(coordinates)

                    result.shouldContainExactly("Z\u00A0FD", "92768", "07232")
                }
            }

            context("when the location is south of 80°S") {
                it("returns the equivalent polar MGRS lines") {
                    val coordinates = GeodeticCoordinates((-85).degrees, (-45).degrees)

                    val result = sut().formatForDisplay(coordinates)

                    result.shouldContainExactly("A\u00A0UR", "07232", "92768")
                }
            }
        }
    }

    describe("formatting for copy") {
        context("when the coordinates are MGRS") {
            it("returns the rounded and padded coordinates without spaces") {
                val coordinates = MgrsCoordinates("31N", "AA", 12345.5.meters, 432.4.meters)

                val result = sut().formatForCopy(coordinates)

                result shouldBe "31NAA1234600432"
            }
        }

        context("when the coordinates are geodetic") {
            context("when the location is between 80°S and 84°N") {
                it("returns the equivalent MGRS coordinates") {
                    val coordinates =
                        GeodeticCoordinates(40.689247.degrees, (-74.044502).degrees)

                    val result = sut().formatForCopy(coordinates)

                    result shouldBe "18TWL8073604700"
                }
            }

            context("when the location is north of 84°N") {
                it("returns the equivalent polar MGRS coordinates") {
                    val coordinates = GeodeticCoordinates(85.degrees, 45.degrees)

                    val result = sut().formatForCopy(coordinates)

                    result shouldBe "ZFD9276807232"
                }
            }

            context("when the location is south of 80°S") {
                it("returns the equivalent polar MGRS coordinates") {
                    val coordinates = GeodeticCoordinates((-85).degrees, (-45).degrees)

                    val result = sut().formatForCopy(coordinates)

                    result shouldBe "AUR0723292768"
                }
            }
        }
    }
})
