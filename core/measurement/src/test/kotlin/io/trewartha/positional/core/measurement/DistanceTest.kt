package io.trewartha.positional.core.measurement

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.doubles.plusOrMinus
import io.kotest.matchers.shouldBe
import io.kotest.property.Arb
import io.kotest.property.Exhaustive
import io.kotest.property.arbitrary.enum
import io.kotest.property.arbitrary.filter
import io.kotest.property.arbitrary.numericDouble
import io.kotest.property.checkAll
import io.kotest.property.exhaustive.enum
import io.kotest.property.exhaustive.of
import kotlin.math.abs

class DistanceTest : DescribeSpec({

    fun sut(magnitude: Double, unit: Distance.Unit) = Distance(magnitude, unit)

    describe("creating a Distance") {
        context("with a finite magnitude") {
            it("succeeds") {
                checkAll(Arb.numericDouble(), Arb.enum<Distance.Unit>()) { magnitude, unit ->
                    sut(magnitude, unit)
                }
            }
        }

        context("with a NaN magnitude") {
            it("throws IllegalArgumentException") {
                checkAll(Exhaustive.enum<Distance.Unit>()) { unit ->
                    shouldThrow<IllegalArgumentException> { sut(Double.NaN, unit) }
                }
            }
        }

        context("with an infinite magnitude") {
            it("throws IllegalArgumentException") {
                checkAll(
                    Exhaustive.of(Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY),
                    Exhaustive.enum<Distance.Unit>()
                ) { magnitude, unit ->
                    shouldThrow<IllegalArgumentException> { sut(magnitude, unit) }
                }
            }
        }
    }

    describe("creating a distance in feet") {
        it("returns that many feet") {
            checkAll(Arb.numericDouble()) { number ->
                number.feet.shouldBe(Distance(number, Distance.Unit.FEET))
            }
        }
    }

    describe("creating a distance in meters") {
        it("returns that many meters") {
            checkAll(Arb.numericDouble()) { number ->
                number.meters.shouldBe(Distance(number, Distance.Unit.METERS))
            }
        }
    }

    describe("whether the distance is negative") {
        context("when the magnitude is negative") {
            it("returns true") {
                checkAll(
                    Arb.numericDouble().filter { it < 0 },
                    Arb.enum<Distance.Unit>()
                ) { magnitude, unit ->
                    sut(magnitude, unit).isNegative.shouldBeTrue()
                }
            }
        }

        context("when the magnitude is zero") {
            it("returns false") {
                checkAll(Exhaustive.enum<Distance.Unit>()) { unit ->
                    sut(0.0, unit).isNegative.shouldBeFalse()
                }
            }
        }

        context("when the magnitude is positive") {
            it("returns false") {
                checkAll(
                    Arb.numericDouble().filter { it > 0 },
                    Arb.enum<Distance.Unit>()
                ) { magnitude, unit ->
                    sut(magnitude, unit).isNegative.shouldBeFalse()
                }
            }
        }
    }

    describe("whether the distance is positive") {
        context("when the magnitude is negative") {
            it("returns false") {
                checkAll(
                    Arb.numericDouble().filter { it < 0 },
                    Arb.enum<Distance.Unit>()
                ) { magnitude, unit ->
                    sut(magnitude, unit).isPositive.shouldBeFalse()
                }
            }
        }

        context("when the magnitude is zero") {
            it("returns false") {
                checkAll(Exhaustive.enum<Distance.Unit>()) { unit ->
                    sut(0.0, unit).isPositive.shouldBeFalse()
                }
            }
        }

        context("when the magnitude is positive") {
            it("returns true") {
                checkAll(
                    Arb.numericDouble().filter { it > 0 },
                    Arb.enum<Distance.Unit>()
                ) { magnitude, unit ->
                    sut(magnitude, unit).isPositive.shouldBeTrue()
                }
            }
        }
    }

    describe("converting to feet") {
        context("when the distance is already in feet") {
            it("returns the original distance") {
                checkAll(Arb.numericDouble()) { magnitude ->
                    sut(magnitude, Distance.Unit.FEET).inFeet().shouldBe(magnitude.feet)
                }
            }
        }

        context("when the distance is in meters") {
            context("when the magnitude is one") {
                it("returns 3.28084 feet") {
                    sut(1.0, Distance.Unit.METERS)
                        .inFeet()
                        .shouldBe(Distance(3.28084, Distance.Unit.FEET))
                }
            }

            context("when the magnitude is within ±1e100") {
                it("is reversible") {
                    // Bounded: full-range inputs overflow to Infinity when multiplied by the
                    // conversion factor (3.28084). Tolerance floor 1e-290 prevents the relative
                    // tolerance from rounding down to 0.0 for subnormal magnitudes.
                    checkAll(Arb.numericDouble(min = -1e100, max = 1e100)) { magnitude ->
                        val roundTripped = sut(magnitude, Distance.Unit.METERS)
                            .inFeet()
                            .inMeters()
                            .magnitude
                        roundTripped.shouldBe(
                            magnitude plusOrMinus maxOf(abs(magnitude) * 1e-4, 1e-290)
                        )
                    }
                }
            }
        }
    }

    describe("converting to meters") {
        context("when the distance is in feet") {
            context("when the magnitude is one") {
                it("returns 0.3048 meters") {
                    sut(1.0, Distance.Unit.FEET)
                        .inMeters()
                        .shouldBe(Distance(0.3048, Distance.Unit.METERS))
                }
            }

            context("when the magnitude is within ±1e100") {
                it("is reversible") {
                    // Bounded for consistency with the meters→feet round-trip test. Tolerance
                    // floor 1e-290 prevents the relative tolerance from rounding down to 0.0
                    // for subnormal magnitudes.
                    checkAll(Arb.numericDouble(min = -1e100, max = 1e100)) { magnitude ->
                        val roundTripped = sut(magnitude, Distance.Unit.FEET)
                            .inMeters()
                            .inFeet()
                            .magnitude
                        roundTripped.shouldBe(
                            magnitude plusOrMinus maxOf(abs(magnitude) * 1e-4, 1e-290)
                        )
                    }
                }
            }
        }

        context("when the distance is already in meters") {
            it("returns the original distance") {
                checkAll(Arb.numericDouble()) { magnitude ->
                    sut(magnitude, Distance.Unit.METERS).inMeters().shouldBe(magnitude.meters)
                }
            }
        }
    }
})
