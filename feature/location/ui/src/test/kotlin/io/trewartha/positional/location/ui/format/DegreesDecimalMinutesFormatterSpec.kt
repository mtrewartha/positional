package io.trewartha.positional.location.ui.format

import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.property.Exhaustive
import io.kotest.property.checkAll
import io.kotest.property.exhaustive.of
import io.trewartha.positional.core.measurement.GeodeticCoordinates
import io.trewartha.positional.core.measurement.degrees
import java.util.Locale

class DegreesDecimalMinutesFormatterSpec : DescribeSpec({

    fun sut(locale: Locale) = DegreesDecimalMinutesFormatter(locale)

    describe("formatting for display") {
        context("when the locale's decimal separator is a comma") {
            it("separates decimals with a comma") {
                checkAll(Exhaustive.of(Locale.FRANCE, Locale.GERMANY)) { locale ->
                    val coordinates = GeodeticCoordinates(0.123456.degrees, (-1.234567).degrees)

                    val result = sut(locale).formatForDisplay(coordinates)

                    result.shouldContainExactly("   0° 07,407'", "  -1° 14,074'")
                }
            }
        }

        context("when the locale's decimal separator is a period") {
            it("returns padded lines with minutes rounded to three decimal places") {
                val coordinates = GeodeticCoordinates(0.123456.degrees, (-1.234567).degrees)

                val result = sut(Locale.US).formatForDisplay(coordinates)

                result.shouldContainExactly("   0° 07.407'", "  -1° 14.074'")
            }
        }
    }

    describe("formatting for copy") {
        context("when the locale's decimal separator is a comma") {
            it("separates decimals with a comma") {
                checkAll(Exhaustive.of(Locale.FRANCE, Locale.GERMANY)) { locale ->
                    val coordinates = GeodeticCoordinates(0.123456.degrees, (-1.234567).degrees)

                    val result = sut(locale).formatForCopy(coordinates)

                    result shouldContain "0° 7,407'"
                    result shouldContain "-1° 14,074'"
                }
            }
        }

        context("when the locale's decimal separator is a period") {
            it("returns the unpadded values with minutes rounded to three decimal places") {
                val coordinates = GeodeticCoordinates(0.123456.degrees, (-1.234567).degrees)

                val result = sut(Locale.US).formatForCopy(coordinates)

                result shouldBe "0° 7.407', -1° 14.074'"
            }

            context("when rounding the minutes only once would change the last digit") {
                it("rounds the minutes to five decimal places before rounding to three") {
                    val coordinates = GeodeticCoordinates(45.7209917.degrees, 5.04284174.degrees)

                    val result = sut(Locale.US).formatForCopy(coordinates)

                    result shouldBe "45° 43.259', 5° 2.570'"
                }
            }
        }
    }
})
