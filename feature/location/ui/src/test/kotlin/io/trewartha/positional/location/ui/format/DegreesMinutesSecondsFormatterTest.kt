package io.trewartha.positional.location.ui.format

import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.trewartha.positional.core.measurement.GeodeticCoordinates
import io.trewartha.positional.core.measurement.degrees
import org.junit.jupiter.api.Disabled
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource
import org.robolectric.RuntimeEnvironment
import org.robolectric.junit.jupiter.RobolectricExtension
import java.util.Locale

@ExtendWith(RobolectricExtension::class)
class DegreesMinutesSecondsFormatterTest {

    @Nested
    @DisplayName("formatting for display")
    inner class FormattingForDisplay {

        @Nested
        @DisplayName("when there are no coordinates")
        inner class WhenThereAreNoCoordinates {

            @Test
            fun `returns two null lines`() {
                val result = sut(Locale.US).formatForDisplay(null)

                result.shouldContainExactly(null, null)
            }
        }

        @Nested
        @DisplayName("when the locale's decimal separator is a comma")
        inner class WhenDecimalSeparatorIsComma {

            @ParameterizedTest
            @ValueSource(strings = ["de-rDE", "fr-rFR"])
            fun `separates decimals with a comma`(qualifiers: String) {
                RuntimeEnvironment.setQualifiers(qualifiers)
                val coordinates = GeodeticCoordinates(0.123458.degrees, (-1.234567).degrees)

                val result = sut(Locale.getDefault()).formatForDisplay(coordinates)

                result.shouldContainExactly("   0°  7' 24,45\"", "  -1° 14' 4,44\"")
            }
        }

        @Nested
        @DisplayName("when the locale's decimal separator is a period")
        inner class WhenDecimalSeparatorIsPeriod {

            @Test
            fun `returns padded lines with seconds rounded to two decimal places`() {
                val coordinates = GeodeticCoordinates(0.123458.degrees, (-1.234567).degrees)

                val result = sut(Locale.US).formatForDisplay(coordinates)

                result.shouldContainExactly("   0°  7' 24.45\"", "  -1° 14' 4.44\"")
            }

            @Nested
            @DisplayName("when the latitude and longitude are between 0° and -1°")
            inner class WhenBetweenZeroAndMinusOneDegree {

                @Test
                @Disabled("POS-129")
                fun `keeps the minus signs`() {
                    val coordinates = GeodeticCoordinates((-0.5).degrees, (-0.1278).degrees)

                    val result = sut(Locale.US).formatForDisplay(coordinates)

                    result.shouldContainExactly("  -0° 30' 0.00\"", "  -0°  7' 40.08\"")
                }
            }

            @Nested
            @DisplayName("when the seconds round up to 60")
            inner class WhenSecondsRoundUpTo60 {

                @Test
                @Disabled("POS-130")
                fun `carries into the minutes`() {
                    val coordinates = GeodeticCoordinates(12.5166666.degrees, (-45.0166666).degrees)

                    val result = sut(Locale.US).formatForDisplay(coordinates)

                    result.shouldContainExactly("  12° 31' 0.00\"", " -45°  1' 0.00\"")
                }
            }

            @Nested
            @DisplayName("when the seconds and then the minutes round up to 60")
            inner class WhenSecondsAndMinutesRoundUpTo60 {

                @Test
                @Disabled("POS-130")
                fun `carries into the degrees`() {
                    val coordinates = GeodeticCoordinates(12.999999.degrees, (-45.9999999).degrees)

                    val result = sut(Locale.US).formatForDisplay(coordinates)

                    result.shouldContainExactly("  13°  0' 0.00\"", " -46°  0' 0.00\"")
                }
            }
        }
    }

    @Nested
    @DisplayName("formatting for copy")
    inner class FormattingForCopy {

        @Nested
        @DisplayName("when the locale's decimal separator is a comma")
        inner class WhenDecimalSeparatorIsComma {

            @ParameterizedTest
            @ValueSource(strings = ["de-rDE", "fr-rFR"])
            fun `separates decimals with a comma`(qualifiers: String) {
                RuntimeEnvironment.setQualifiers(qualifiers)
                val coordinates = GeodeticCoordinates(0.123458.degrees, (-1.234567).degrees)

                val result = sut(Locale.getDefault()).formatForCopy(coordinates)

                result shouldContain "0° 7' 24,45\""
                result shouldContain "-1° 14' 4,44\""
            }
        }

        @Nested
        @DisplayName("when the locale's decimal separator is a period")
        inner class WhenDecimalSeparatorIsPeriod {

            @Test
            fun `returns the unpadded values with seconds rounded to two decimal places`() {
                val coordinates = GeodeticCoordinates(0.123458.degrees, (-1.234567).degrees)

                val result = sut(Locale.US).formatForCopy(coordinates)

                result shouldBe "0° 7' 24.45\", -1° 14' 4.44\""
            }

            @Nested
            @DisplayName("when rounding the seconds only once would change the last digit")
            inner class WhenRoundingOnceWouldChangeTheLastDigit {

                @Test
                fun `rounds the seconds to five decimal places before rounding to two`() {
                    val coordinates = GeodeticCoordinates(55.48077639.degrees, 1.39520139.degrees)

                    val result = sut(Locale.US).formatForCopy(coordinates)

                    result shouldBe "55° 28' 50.79\", 1° 23' 42.72\""
                }
            }

            @Nested
            @DisplayName("when the latitude and longitude are between 0° and -1°")
            inner class WhenBetweenZeroAndMinusOneDegree {

                @Test
                @Disabled("POS-129")
                fun `keeps the minus signs`() {
                    val coordinates = GeodeticCoordinates((-0.5).degrees, (-0.1278).degrees)

                    val result = sut(Locale.US).formatForCopy(coordinates)

                    result shouldBe "-0° 30' 0.00\", -0° 7' 40.08\""
                }
            }

            @Nested
            @DisplayName("when the seconds round up to 60")
            inner class WhenSecondsRoundUpTo60 {

                @Test
                @Disabled("POS-130")
                fun `carries into the minutes`() {
                    val coordinates = GeodeticCoordinates(12.5166666.degrees, (-45.0166666).degrees)

                    val result = sut(Locale.US).formatForCopy(coordinates)

                    result shouldBe "12° 31' 0.00\", -45° 1' 0.00\""
                }
            }

            @Nested
            @DisplayName("when the seconds and then the minutes round up to 60")
            inner class WhenSecondsAndMinutesRoundUpTo60 {

                @Test
                @Disabled("POS-130")
                fun `carries into the degrees`() {
                    val coordinates = GeodeticCoordinates(12.999999.degrees, (-45.9999999).degrees)

                    val result = sut(Locale.US).formatForCopy(coordinates)

                    result shouldBe "13° 0' 0.00\", -46° 0' 0.00\""
                }
            }
        }
    }

    private fun sut(locale: Locale) = DegreesMinutesSecondsFormatter(locale)
}
