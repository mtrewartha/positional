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

class DegreesMinutesSecondsFormatterSpec : DescribeSpec({

    fun sut(locale: Locale) = DegreesMinutesSecondsFormatter(locale)

    describe("formatting for display") {
        context("when the locale's decimal separator is a comma") {
            it("separates decimals with a comma") {
                checkAll(Exhaustive.of(Locale.FRANCE, Locale.GERMANY)) { locale ->
                    val coordinates = GeodeticCoordinates(0.123458.degrees, (-1.234567).degrees)

                    val result = sut(locale).formatForDisplay(coordinates)

                    result.shouldContainExactly("   0°  7' 24,45\"", "  -1° 14' 4,44\"")
                }
            }
        }

        context("when the locale's decimal separator is a period") {
            it("returns padded lines with seconds rounded to two decimal places") {
                val coordinates = GeodeticCoordinates(0.123458.degrees, (-1.234567).degrees)

                val result = sut(Locale.US).formatForDisplay(coordinates)

                result.shouldContainExactly("   0°  7' 24.45\"", "  -1° 14' 4.44\"")
            }
        }
    }

    describe("formatting for copy") {
        context("when the locale's decimal separator is a comma") {
            it("separates decimals with a comma") {
                checkAll(Exhaustive.of(Locale.FRANCE, Locale.GERMANY)) { locale ->
                    val coordinates = GeodeticCoordinates(0.123458.degrees, (-1.234567).degrees)

                    val result = sut(locale).formatForCopy(coordinates)

                    result shouldContain "0° 7' 24,45\""
                    result shouldContain "-1° 14' 4,44\""
                }
            }
        }

        context("when the locale's decimal separator is a period") {
            it("returns the unpadded values with seconds rounded to two decimal places") {
                val coordinates = GeodeticCoordinates(0.123458.degrees, (-1.234567).degrees)

                val result = sut(Locale.US).formatForCopy(coordinates)

                result shouldBe "0° 7' 24.45\", -1° 14' 4.44\""
            }

            context("when rounding the seconds only once would change the last digit") {
                it("rounds the seconds to five decimal places before rounding to two") {
                    val coordinates = GeodeticCoordinates(55.48077639.degrees, 1.39520139.degrees)

                    val result = sut(Locale.US).formatForCopy(coordinates)

                    result shouldBe "55° 28' 50.79\", 1° 23' 42.72\""
                }
            }
        }
    }
})
