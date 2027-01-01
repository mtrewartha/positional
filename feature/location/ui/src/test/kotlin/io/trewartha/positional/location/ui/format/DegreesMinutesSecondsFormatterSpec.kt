package io.trewartha.positional.location.ui.format

import io.kotest.core.spec.style.DescribeSpec
import io.kotest.core.test.Enabled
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
        context("when there are no coordinates") {
            it("returns two null lines") {
                val result = sut(Locale.US).formatForDisplay(null)

                result.shouldContainExactly(null, null)
            }
        }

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

            context("when the latitude and longitude are between 0° and -1°") {
                it("keeps the minus signs").config(enabledOrReasonIf = { Enabled.disabled("POS-129") }) {
                    val coordinates = GeodeticCoordinates((-0.5).degrees, (-0.1278).degrees)

                    val result = sut(Locale.US).formatForDisplay(coordinates)

                    result.shouldContainExactly("  -0° 30' 0.00\"", "  -0°  7' 40.08\"")
                }
            }

            context("when the seconds round up to 60") {
                it("carries into the minutes").config(enabledOrReasonIf = { Enabled.disabled("POS-130") }) {
                    val coordinates = GeodeticCoordinates(12.5166666.degrees, (-45.0166666).degrees)

                    val result = sut(Locale.US).formatForDisplay(coordinates)

                    result.shouldContainExactly("  12° 31' 0.00\"", " -45°  1' 0.00\"")
                }
            }

            context("when the seconds and then the minutes round up to 60") {
                it("carries into the degrees").config(enabledOrReasonIf = { Enabled.disabled("POS-130") }) {
                    val coordinates = GeodeticCoordinates(12.999999.degrees, (-45.9999999).degrees)

                    val result = sut(Locale.US).formatForDisplay(coordinates)

                    result.shouldContainExactly("  13°  0' 0.00\"", " -46°  0' 0.00\"")
                }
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

            context("when the latitude and longitude are between 0° and -1°") {
                it("keeps the minus signs").config(enabledOrReasonIf = { Enabled.disabled("POS-129") }) {
                    val coordinates = GeodeticCoordinates((-0.5).degrees, (-0.1278).degrees)

                    val result = sut(Locale.US).formatForCopy(coordinates)

                    result shouldBe "-0° 30' 0.00\", -0° 7' 40.08\""
                }
            }

            context("when the seconds round up to 60") {
                it("carries into the minutes").config(enabledOrReasonIf = { Enabled.disabled("POS-130") }) {
                    val coordinates = GeodeticCoordinates(12.5166666.degrees, (-45.0166666).degrees)

                    val result = sut(Locale.US).formatForCopy(coordinates)

                    result shouldBe "12° 31' 0.00\", -45° 1' 0.00\""
                }
            }

            context("when the seconds and then the minutes round up to 60") {
                it("carries into the degrees").config(enabledOrReasonIf = { Enabled.disabled("POS-130") }) {
                    val coordinates = GeodeticCoordinates(12.999999.degrees, (-45.9999999).degrees)

                    val result = sut(Locale.US).formatForCopy(coordinates)

                    result shouldBe "13° 0' 0.00\", -46° 0' 0.00\""
                }
            }
        }
    }
})
