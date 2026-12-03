package io.trewartha.positional.core.measurement

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldEndWith
import io.kotest.matchers.string.shouldNotContain
import io.kotest.property.Arb
import io.kotest.property.Exhaustive
import io.kotest.property.arbitrary.enum
import io.kotest.property.arbitrary.numericDouble
import io.kotest.property.checkAll
import io.kotest.property.exhaustive.enum

class AngleTest : DescribeSpec({

    fun sut(magnitude: Double, unit: Angle.Unit) = Angle(magnitude, unit)

    describe("creating an angle") {
        context("with a finite magnitude") {
            it("keeps the given magnitude") {
                checkAll(Arb.numericDouble()) { magnitude ->
                    val angle = sut(magnitude, Arb.enum<Angle.Unit>().bind())
                    angle.magnitude.shouldBe(magnitude)
                }
            }

            it("keeps the given unit") {
                checkAll(Exhaustive.enum<Angle.Unit>()) { unit ->
                    val angle = sut(Arb.numericDouble().bind(), unit)
                    angle.unit.shouldBe(unit)
                }
            }
        }

        context("with a NaN magnitude") {
            it("throws an IllegalArgumentException") {
                shouldThrow<IllegalArgumentException> { sut(Double.NaN, Angle.Unit.DEGREES) }
            }
        }

        context("with a positive infinite magnitude") {
            it("throws an IllegalArgumentException") {
                shouldThrow<IllegalArgumentException> {
                    sut(Double.POSITIVE_INFINITY, Angle.Unit.DEGREES)
                }
            }
        }

        context("with a negative infinite magnitude") {
            it("throws an IllegalArgumentException") {
                shouldThrow<IllegalArgumentException> {
                    sut(Double.NEGATIVE_INFINITY, Angle.Unit.DEGREES)
                }
            }
        }
    }

    describe("converting to degrees") {
        it("returns the original angle") {
            checkAll(Arb.numericDouble()) { magnitude ->
                val angle = sut(magnitude, Angle.Unit.DEGREES)
                angle.inDegrees().shouldBe(angle)
            }
        }
    }

    describe("converting to a string") {
        context("with a finite magnitude") {
            it("has no whitespace") {
                checkAll(Arb.numericDouble()) { magnitude ->
                    val result = sut(magnitude, Angle.Unit.DEGREES).toString()
                    result.shouldNotContain(Regex("\\s"))
                }
            }

            it("ends with the degree symbol") {
                checkAll(Arb.numericDouble()) { magnitude ->
                    val result = sut(magnitude, Angle.Unit.DEGREES).toString()
                    result.shouldEndWith("°")
                }
            }
        }

        context("with a zero magnitude") {
            it("has no whitespace") {
                sut(0.0, Angle.Unit.DEGREES).toString().shouldNotContain(Regex("\\s"))
            }

            it("ends with the degree symbol") {
                sut(0.0, Angle.Unit.DEGREES).toString().shouldEndWith("°")
            }
        }
    }

    describe("adding two angles") {
        context("when the magnitudes are within ±1e15") {
            it("sums the magnitudes in degrees") {
                checkAll(
                    Arb.numericDouble(-1e15, 1e15),
                    Arb.numericDouble(-1e15, 1e15)
                ) { magnitude1, magnitude2 ->
                    val result = sut(magnitude1, Angle.Unit.DEGREES) +
                        sut(magnitude2, Angle.Unit.DEGREES)
                    result.shouldBe((magnitude1 + magnitude2).degrees)
                }
            }
        }
    }
})
