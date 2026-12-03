package io.trewartha.positional.compass

import io.kotest.assertions.throwables.shouldNotThrow
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.shouldBe
import io.kotest.property.Arb
import io.kotest.property.Exhaustive
import io.kotest.property.arbitrary.numericDouble
import io.kotest.property.checkAll
import io.kotest.property.exhaustive.enum
import io.trewartha.positional.core.measurement.Angle
import io.trewartha.positional.core.measurement.degrees
import kotlin.math.nextUp

class AzimuthTest : DescribeSpec({

    fun sut(angle: Angle) = Azimuth(angle)

    describe("creating an azimuth") {
        context("with an angle of exactly zero") {
            it("succeeds") {
                shouldNotThrow<IllegalArgumentException> { sut(0.degrees) }
            }
        }
        context("with an angle just below 360") {
            it("succeeds") {
                shouldNotThrow<IllegalArgumentException> { sut(359.9999.degrees) }
            }
        }
        context("with a negative angle") {
            it("throws an IllegalArgumentException") {
                checkAll(Arb.numericDouble(max = -Double.MIN_VALUE)) { degrees ->
                    shouldThrow<IllegalArgumentException> { sut(degrees.degrees) }
                }
            }
        }
        context("with an angle of exactly 360") {
            it("throws an IllegalArgumentException") {
                shouldThrow<IllegalArgumentException> { sut(360.degrees) }
            }
        }
        context("with an angle greater than 360") {
            it("throws an IllegalArgumentException") {
                checkAll(Arb.numericDouble(min = 360.0.nextUp())) { degrees ->
                    shouldThrow<IllegalArgumentException> { sut(degrees.degrees) }
                }
            }
        }
    }

    describe("the accelerometer accuracy") {
        context("when specified") {
            it("is the specified accuracy") {
                checkAll(Exhaustive.enum<Azimuth.Accuracy>()) { accuracy ->
                    val azimuth = Azimuth(
                        angle = Arb.numericDouble(0.0, 359.9999).bind().degrees,
                        accelerometerAccuracy = accuracy,
                    )
                    azimuth.accelerometerAccuracy.shouldBe(accuracy)
                }
            }
        }
        context("when not specified") {
            it("is null") {
                Azimuth(angle = 0.degrees).accelerometerAccuracy.shouldBe(null)
            }
        }
    }

    describe("the magnetometer accuracy") {
        context("when specified") {
            it("is the specified accuracy") {
                checkAll(Exhaustive.enum<Azimuth.Accuracy>()) { accuracy ->
                    val azimuth = Azimuth(
                        angle = Arb.numericDouble(0.0, 359.9999).bind().degrees,
                        magnetometerAccuracy = accuracy,
                    )
                    azimuth.magnetometerAccuracy.shouldBe(accuracy)
                }
            }
        }
        context("when not specified") {
            it("is null") {
                Azimuth(angle = 0.degrees).magnetometerAccuracy.shouldBe(null)
            }
        }
    }

    describe("adding an angle") {
        context("when the sum stays within the valid range") {
            it("returns an azimuth with the sum of the angles") {
                val result = sut(45.degrees) + (-5).degrees
                result.shouldBe(Azimuth(40.degrees))
            }
        }
        context("when the sum would be negative") {
            it("wraps around to a positive angle") {
                val result = sut(1.degrees) + (-2).degrees
                result.shouldBe(Azimuth(359.degrees))
            }
        }
        context("when the sum would be 360 or greater") {
            it("wraps around to an angle below 360") {
                val result = sut(359.degrees) + 2.degrees
                result.shouldBe(Azimuth(1.degrees))
            }
        }
    }
})
