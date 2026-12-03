package io.trewartha.positional.core.measurement

import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.doubles.plusOrMinus
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldEndWith
import io.kotest.matchers.string.shouldNotContain
import io.kotest.property.Arb
import io.kotest.property.arbitrary.choice
import io.kotest.property.arbitrary.double
import io.kotest.property.arbitrary.int
import io.kotest.property.arbitrary.numericDouble
import io.kotest.property.arbitrary.numericFloat
import io.kotest.property.checkAll
import kotlin.math.abs

class SpeedTest : DescribeSpec({

    fun sut(magnitude: Double, unit: Speed.Unit) = Speed(magnitude, unit)

    describe("creating a speed in kilometers per hour") {
        it("returns that many kilometers per hour") {
            checkAll(
                Arb.choice<Number>(Arb.int(), Arb.numericFloat(), Arb.numericDouble())
            ) { number ->
                number.kph.shouldBe(Speed(number.toDouble(), Speed.Unit.KILOMETERS_PER_HOUR))
            }
        }
    }

    describe("creating a speed in meters per second") {
        it("returns that many meters per second") {
            checkAll(
                Arb.choice<Number>(Arb.int(), Arb.numericFloat(), Arb.numericDouble())
            ) { number ->
                number.mps.shouldBe(Speed(number.toDouble(), Speed.Unit.METERS_PER_SECOND))
            }
        }
    }

    describe("creating a speed in miles per hour") {
        it("returns that many miles per hour") {
            checkAll(
                Arb.choice<Number>(Arb.int(), Arb.numericFloat(), Arb.numericDouble())
            ) { number ->
                number.mph.shouldBe(Speed(number.toDouble(), Speed.Unit.MILES_PER_HOUR))
            }
        }
    }

    describe("converting to kilometers per hour") {
        context("when the speed is already in kilometers per hour") {
            it("returns the original speed") {
                checkAll(Arb.double()) { magnitude ->
                    sut(magnitude, Speed.Unit.KILOMETERS_PER_HOUR)
                        .inKilometersPerHour()
                        .shouldBe(magnitude.kph)
                }
            }
        }

        context("when the speed is in meters per second") {
            context("when the magnitude is one") {
                it("returns 3.6 kilometers per hour") {
                    sut(1.0, Speed.Unit.METERS_PER_SECOND)
                        .inKilometersPerHour()
                        .shouldBe(Speed(3.6, Speed.Unit.KILOMETERS_PER_HOUR))
                }
            }

            context("when the magnitude is within ±1e100") {
                it("is reversible") {
                    // Bounded: full-range inputs overflow to Infinity when multiplied by the
                    // conversion factor (3.6). Tolerance floor 1e-290 prevents the relative
                    // tolerance from rounding down to 0.0 for subnormal magnitudes.
                    checkAll(Arb.numericDouble(min = -1e100, max = 1e100)) { magnitude ->
                        val roundTripped = sut(magnitude, Speed.Unit.METERS_PER_SECOND)
                            .inKilometersPerHour()
                            .inMetersPerSecond()
                            .magnitude
                        roundTripped.shouldBe(
                            magnitude plusOrMinus maxOf(abs(magnitude) * 1e-4, 1e-290)
                        )
                    }
                }
            }
        }

        context("when the speed is in miles per hour") {
            context("when the magnitude is one") {
                it("returns 1.60934 kilometers per hour") {
                    sut(1.0, Speed.Unit.MILES_PER_HOUR)
                        .inKilometersPerHour()
                        .shouldBe(Speed(1.60934, Speed.Unit.KILOMETERS_PER_HOUR))
                }
            }

            context("when the magnitude is within ±1e100") {
                it("is reversible") {
                    // Bounded: full-range inputs overflow to Infinity when multiplied by the
                    // conversion factor (1.60934). Tolerance floor 1e-290 prevents the relative
                    // tolerance from rounding down to 0.0 for subnormal magnitudes.
                    checkAll(Arb.numericDouble(min = -1e100, max = 1e100)) { magnitude ->
                        val roundTripped = sut(magnitude, Speed.Unit.MILES_PER_HOUR)
                            .inKilometersPerHour()
                            .inMilesPerHour()
                            .magnitude
                        roundTripped.shouldBe(
                            magnitude plusOrMinus maxOf(abs(magnitude) * 1e-4, 1e-290)
                        )
                    }
                }
            }
        }
    }

    describe("converting to meters per second") {
        context("when the speed is in kilometers per hour") {
            context("when the magnitude is one") {
                it("returns 0.277778 meters per second") {
                    sut(1.0, Speed.Unit.KILOMETERS_PER_HOUR)
                        .inMetersPerSecond()
                        .shouldBe(Speed(0.277778, Speed.Unit.METERS_PER_SECOND))
                }
            }

            context("when the magnitude is within ±1e100") {
                it("is reversible") {
                    // Bounded for consistency with other round-trip tests. Tolerance floor 1e-290
                    // prevents the relative tolerance from rounding down to 0.0 for subnormals.
                    checkAll(Arb.numericDouble(min = -1e100, max = 1e100)) { magnitude ->
                        val roundTripped = sut(magnitude, Speed.Unit.KILOMETERS_PER_HOUR)
                            .inMetersPerSecond()
                            .inKilometersPerHour()
                            .magnitude
                        roundTripped.shouldBe(
                            magnitude plusOrMinus maxOf(abs(magnitude) * 1e-4, 1e-290)
                        )
                    }
                }
            }
        }

        context("when the speed is already in meters per second") {
            it("returns the original speed") {
                checkAll(Arb.double()) { magnitude ->
                    sut(magnitude, Speed.Unit.METERS_PER_SECOND)
                        .inMetersPerSecond()
                        .shouldBe(magnitude.mps)
                }
            }
        }

        context("when the speed is in miles per hour") {
            context("when the magnitude is one") {
                it("returns 0.44704 meters per second") {
                    sut(1.0, Speed.Unit.MILES_PER_HOUR)
                        .inMetersPerSecond()
                        .shouldBe(Speed(0.44704, Speed.Unit.METERS_PER_SECOND))
                }
            }

            context("when the magnitude is within ±1e100") {
                it("is reversible") {
                    // Bounded for consistency with other round-trip tests. Tolerance floor 1e-290
                    // prevents the relative tolerance from rounding down to 0.0 for subnormals.
                    checkAll(Arb.numericDouble(min = -1e100, max = 1e100)) { magnitude ->
                        val roundTripped = sut(magnitude, Speed.Unit.MILES_PER_HOUR)
                            .inMetersPerSecond()
                            .inMilesPerHour()
                            .magnitude
                        roundTripped.shouldBe(
                            magnitude plusOrMinus maxOf(abs(magnitude) * 1e-4, 1e-290)
                        )
                    }
                }
            }
        }
    }

    describe("converting to miles per hour") {
        context("when the speed is in kilometers per hour") {
            context("when the magnitude is one") {
                it("returns 0.621371 miles per hour") {
                    sut(1.0, Speed.Unit.KILOMETERS_PER_HOUR)
                        .inMilesPerHour()
                        .shouldBe(Speed(0.621371, Speed.Unit.MILES_PER_HOUR))
                }
            }

            context("when the magnitude is within ±1e100") {
                it("is reversible") {
                    // Bounded for consistency with other round-trip tests. Tolerance floor 1e-290
                    // prevents the relative tolerance from rounding down to 0.0 for subnormals.
                    checkAll(Arb.numericDouble(min = -1e100, max = 1e100)) { magnitude ->
                        val roundTripped = sut(magnitude, Speed.Unit.KILOMETERS_PER_HOUR)
                            .inMilesPerHour()
                            .inKilometersPerHour()
                            .magnitude
                        roundTripped.shouldBe(
                            magnitude plusOrMinus maxOf(abs(magnitude) * 1e-4, 1e-290)
                        )
                    }
                }
            }
        }

        context("when the speed is in meters per second") {
            context("when the magnitude is one") {
                it("returns 2.236936 miles per hour") {
                    sut(1.0, Speed.Unit.METERS_PER_SECOND)
                        .inMilesPerHour()
                        .shouldBe(Speed(2.236936, Speed.Unit.MILES_PER_HOUR))
                }
            }

            context("when the magnitude is within ±1e100") {
                it("is reversible") {
                    // Bounded: full-range inputs overflow to Infinity when multiplied by the
                    // conversion factor (2.236936). Tolerance floor 1e-290 prevents the relative
                    // tolerance from rounding down to 0.0 for subnormal magnitudes.
                    checkAll(Arb.numericDouble(min = -1e100, max = 1e100)) { magnitude ->
                        val roundTripped = sut(magnitude, Speed.Unit.METERS_PER_SECOND)
                            .inMilesPerHour()
                            .inMetersPerSecond()
                            .magnitude
                        roundTripped.shouldBe(
                            magnitude plusOrMinus maxOf(abs(magnitude) * 1e-4, 1e-290)
                        )
                    }
                }
            }
        }

        context("when the speed is already in miles per hour") {
            it("returns the original speed") {
                checkAll(Arb.double()) { magnitude ->
                    sut(magnitude, Speed.Unit.MILES_PER_HOUR)
                        .inMilesPerHour()
                        .shouldBe(magnitude.mph)
                }
            }
        }
    }

    describe("converting to a string") {
        context("when the speed is in kilometers per hour") {
            it("ends with the unit abbreviation") {
                checkAll(Arb.double()) { magnitude ->
                    sut(magnitude, Speed.Unit.KILOMETERS_PER_HOUR).toString().shouldEndWith(" km/h")
                }
            }

            it("has no whitespace in the numeric portion") {
                checkAll(Arb.double()) { magnitude ->
                    val result = sut(magnitude, Speed.Unit.KILOMETERS_PER_HOUR).toString()
                    result.substringBeforeLast(" ").shouldNotContain(Regex("\\s"))
                }
            }
        }

        context("when the speed is in meters per second") {
            it("ends with the unit abbreviation") {
                checkAll(Arb.double()) { magnitude ->
                    sut(magnitude, Speed.Unit.METERS_PER_SECOND).toString().shouldEndWith(" m/s")
                }
            }

            it("has no whitespace in the numeric portion") {
                checkAll(Arb.double()) { magnitude ->
                    val result = sut(magnitude, Speed.Unit.METERS_PER_SECOND).toString()
                    result.substringBeforeLast(" ").shouldNotContain(Regex("\\s"))
                }
            }
        }

        context("when the speed is in miles per hour") {
            it("ends with the unit abbreviation") {
                checkAll(Arb.double()) { magnitude ->
                    sut(magnitude, Speed.Unit.MILES_PER_HOUR).toString().shouldEndWith(" mi/h")
                }
            }

            it("has no whitespace in the numeric portion") {
                checkAll(Arb.double()) { magnitude ->
                    val result = sut(magnitude, Speed.Unit.MILES_PER_HOUR).toString()
                    result.substringBeforeLast(" ").shouldNotContain(Regex("\\s"))
                }
            }
        }
    }
})
