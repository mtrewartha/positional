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

class DecimalDegreesFormatterSpec : DescribeSpec({

    fun sut(locale: Locale) = DecimalDegreesFormatter(locale)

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
                    val coordinates = GeodeticCoordinates(0.123456.degrees, (-1.234567).degrees)

                    val result = sut(locale).formatForDisplay(coordinates)

                    result.shouldContainExactly("   0,12346", "  -1,23457")
                }
            }
        }

        context("when the locale's decimal separator is a period") {
            it("returns padded lines rounded to five decimal places") {
                val coordinates = GeodeticCoordinates(0.123456.degrees, (-1.234567).degrees)

                val result = sut(Locale.US).formatForDisplay(coordinates)

                result.shouldContainExactly("   0.12346", "  -1.23457")
            }
        }
    }

    describe("formatting for copy") {
        context("when the locale's decimal separator is a comma") {
            it("separates decimals with a comma") {
                checkAll(Exhaustive.of(Locale.FRANCE, Locale.GERMANY)) { locale ->
                    val coordinates = GeodeticCoordinates(0.123456.degrees, (-1.234567).degrees)

                    val result = sut(locale).formatForCopy(coordinates)

                    result shouldContain "0,12346"
                    result shouldContain "-1,23457"
                }
            }
        }

        context("when the locale's decimal separator is a period") {
            it("returns the unpadded values rounded to five decimal places") {
                val coordinates = GeodeticCoordinates(0.123456.degrees, (-1.234567).degrees)

                val result = sut(Locale.US).formatForCopy(coordinates)

                result shouldBe "0.12346, -1.23457"
            }
        }
    }
})
