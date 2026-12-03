package io.trewartha.positional.compass

import io.kotest.assertions.throwables.shouldNotThrow
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.shouldBe
import io.kotest.property.Arb
import io.kotest.property.Exhaustive
import io.kotest.property.PropertyContext
import io.kotest.property.arbitrary.choice
import io.kotest.property.arbitrary.enum
import io.kotest.property.arbitrary.int
import io.kotest.property.arbitrary.numericDouble
import io.kotest.property.arbitrary.orNull
import io.kotest.property.checkAll
import io.kotest.property.exhaustive.enum
import io.trewartha.positional.core.measurement.Angle
import io.trewartha.positional.core.measurement.degrees
import kotlin.math.nextDown
import kotlin.math.nextUp

class AzimuthTest : DescribeSpec({

    fun sut(
        angle: Angle,
        accelerometerAccuracy: Azimuth.Accuracy?,
        magnetometerAccuracy: Azimuth.Accuracy?,
    ) = Azimuth(angle, accelerometerAccuracy, magnetometerAccuracy)

    fun PropertyContext.sut(
        angle: Angle = Arb.numericDouble(0.0, 360.0.nextDown()).bind().degrees,
        accelerometerAccuracy: Azimuth.Accuracy? = Arb.enum<Azimuth.Accuracy>().orNull().bind(),
        magnetometerAccuracy: Azimuth.Accuracy? = Arb.enum<Azimuth.Accuracy>().orNull().bind(),
    ) = Azimuth(angle, accelerometerAccuracy, magnetometerAccuracy)

    describe("creating an azimuth") {
        context("with an angle of exactly zero") {
            it("succeeds") {
                shouldNotThrow<IllegalArgumentException> {
                    sut(0.degrees, accelerometerAccuracy = null, magnetometerAccuracy = null)
                }
            }
        }
        context("with an angle just below 360") {
            it("succeeds") {
                shouldNotThrow<IllegalArgumentException> {
                    sut(359.9999.degrees, accelerometerAccuracy = null, magnetometerAccuracy = null)
                }
            }
        }
        context("with a negative angle") {
            it("throws an IllegalArgumentException") {
                checkAll(Arb.negativeDegrees()) { degrees ->
                    shouldThrow<IllegalArgumentException> { sut(degrees.degrees) }
                }
            }
        }
        context("with an angle of exactly 360") {
            it("throws an IllegalArgumentException") {
                shouldThrow<IllegalArgumentException> {
                    sut(360.degrees, accelerometerAccuracy = null, magnetometerAccuracy = null)
                }
            }
        }
        context("with an angle greater than 360") {
            it("throws an IllegalArgumentException") {
                checkAll(Arb.degreesAbove360()) { degrees ->
                    shouldThrow<IllegalArgumentException> { sut(degrees.degrees) }
                }
            }
        }
    }

    describe("the accelerometer accuracy") {
        context("when specified") {
            it("is the specified accuracy") {
                checkAll(Exhaustive.enum<Azimuth.Accuracy>()) { accuracy ->
                    sut(accelerometerAccuracy = accuracy).accelerometerAccuracy.shouldBe(accuracy)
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
                    sut(magnetometerAccuracy = accuracy).magnetometerAccuracy.shouldBe(accuracy)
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
        context("with whole-degree angles") {
            context("when the sum stays within the valid range") {
                it("returns an azimuth with the sum of the angles") {
                    checkAll(Arb.int(0..359), Arb.int(0..359)) { start, sum ->
                        val result = sut(angle = start.degrees) + (sum - start).degrees
                        result.angle.shouldBe(sum.degrees)
                    }
                }
            }
            context("when the sum would be negative") {
                context("when the sum is above -360") {
                    it("wraps around to a positive angle") {
                        checkAll(Arb.int(0..359), Arb.int(1..359)) { start, wrapped ->
                            val result = sut(angle = start.degrees) + (wrapped - 360 - start).degrees
                            result.angle.shouldBe(wrapped.degrees)
                        }
                    }
                }
            }
            context("when the sum would be 360 or greater") {
                it("wraps around to an angle below 360") {
                    checkAll(
                        Arb.int(0..359),
                        Arb.int(0..359),
                        Arb.int(1..1_000),
                    ) { start, wrapped, turns ->
                        val result = sut(angle = start.degrees) +
                            (wrapped + 360 * turns - start).degrees
                        result.angle.shouldBe(wrapped.degrees)
                    }
                }
            }
        }
    }
})

// Half of the samples fall within a turn of the valid range, where a bug is likeliest. The rest
// cover the whole domain.
private fun Arb.Companion.negativeDegrees() = choice(
    numericDouble(-360.0, -Double.MIN_VALUE),
    numericDouble(max = -360.0),
)

private fun Arb.Companion.degreesAbove360() = choice(
    numericDouble(360.0.nextUp(), 720.0),
    numericDouble(min = 720.0),
)
