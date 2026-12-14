package io.trewartha.positional.sun

import io.kotest.core.annotation.Isolate
import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.comparables.shouldBeBetween
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.trewartha.positional.core.measurement.GeodeticCoordinates
import io.trewartha.positional.core.measurement.Hemisphere
import io.trewartha.positional.core.measurement.UtmCoordinates
import io.trewartha.positional.core.measurement.degrees
import io.trewartha.positional.core.measurement.meters
import java.util.TimeZone
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.Month

// Expected times come from the NOAA Solar Calculator (https://gml.noaa.gov/grad/solcalc/), rounded
// to the minute. The repository uses a simpler algorithm, so each time may be a minute off.
@Isolate // Tests change the JVM default time zone, which specs running concurrently would observe
class MainSolarTimesRepositoryTest : DescribeSpec({

    fun sut() = MainSolarTimesRepository()

    describe("getting astronomical dawn") {
        it("returns the time the sun rises to 18° below the horizon") {
            val mitadDelMundo = GeodeticCoordinates((-0.00217).degrees, (-78.45581).degrees)
            val date = LocalDate(2023, Month.DECEMBER, 21)
            withDefaultTimeZone("America/Guayaquil") {
                sut().getAstronomicalDawn(mitadDelMundo, date) shouldBeWithinAMinuteOf LocalTime(4, 53)
            }
        }

        context("when the sun stays more than 18° below the horizon all day") {
            it("returns null") {
                val northOfLongyearbyen = GeodeticCoordinates(89.degrees, 15.49.degrees)
                val date = LocalDate(2023, Month.DECEMBER, 21)
                withDefaultTimeZone("Europe/Oslo") {
                    sut().getAstronomicalDawn(northOfLongyearbyen, date).shouldBeNull()
                }
            }
        }

        context("when the sun stays less than 18° below the horizon all night") {
            it("returns null") {
                val greenwich = GeodeticCoordinates(51.4779.degrees, 0.degrees)
                val date = LocalDate(2023, Month.JUNE, 21)
                withDefaultTimeZone("Europe/London") {
                    sut().getAstronomicalDawn(greenwich, date).shouldBeNull()
                }
            }
        }
    }

    describe("getting nautical dawn") {
        it("returns the time the sun rises to 12° below the horizon") {
            val mitadDelMundo = GeodeticCoordinates((-0.00217).degrees, (-78.45581).degrees)
            val date = LocalDate(2023, Month.DECEMBER, 21)
            withDefaultTimeZone("America/Guayaquil") {
                sut().getNauticalDawn(mitadDelMundo, date) shouldBeWithinAMinuteOf LocalTime(5, 19)
            }
        }

        context("when the sun stays more than 12° below the horizon all day") {
            it("returns null") {
                val northOfLongyearbyen = GeodeticCoordinates(89.degrees, 15.49.degrees)
                val date = LocalDate(2023, Month.DECEMBER, 21)
                withDefaultTimeZone("Europe/Oslo") {
                    sut().getNauticalDawn(northOfLongyearbyen, date).shouldBeNull()
                }
            }
        }
    }

    describe("getting civil dawn") {
        it("returns the time the sun rises to 6° below the horizon") {
            val mitadDelMundo = GeodeticCoordinates((-0.00217).degrees, (-78.45581).degrees)
            val date = LocalDate(2023, Month.DECEMBER, 21)
            withDefaultTimeZone("America/Guayaquil") {
                sut().getCivilDawn(mitadDelMundo, date) shouldBeWithinAMinuteOf LocalTime(5, 46)
            }
        }

        context("when the sun stays more than 6° below the horizon all day") {
            it("returns null") {
                val northOfLongyearbyen = GeodeticCoordinates(89.degrees, 15.49.degrees)
                val date = LocalDate(2023, Month.DECEMBER, 21)
                withDefaultTimeZone("Europe/Oslo") {
                    sut().getCivilDawn(northOfLongyearbyen, date).shouldBeNull()
                }
            }
        }
    }

    describe("getting sunrise") {
        it("returns the time the sun rises above the horizon") {
            val mitadDelMundo = GeodeticCoordinates((-0.00217).degrees, (-78.45581).degrees)
            val date = LocalDate(2023, Month.DECEMBER, 21)
            withDefaultTimeZone("America/Guayaquil") {
                sut().getSunrise(mitadDelMundo, date) shouldBeWithinAMinuteOf LocalTime(6, 8)
            }
        }

        context("when the location is in the southern hemisphere") {
            context("when the date is the December solstice") {
                it("returns the early sunrise of the southern summer") {
                    val sydney = GeodeticCoordinates((-33.8688).degrees, 151.2093.degrees)
                    val date = LocalDate(2023, Month.DECEMBER, 21)
                    withDefaultTimeZone("Australia/Sydney") {
                        sut().getSunrise(sydney, date) shouldBeWithinAMinuteOf LocalTime(5, 41)
                    }
                }
            }

            context("when the date is the June solstice") {
                it("returns the late sunrise of the southern winter") {
                    val sydney = GeodeticCoordinates((-33.8688).degrees, 151.2093.degrees)
                    val date = LocalDate(2023, Month.JUNE, 21)
                    withDefaultTimeZone("Australia/Sydney") {
                        sut().getSunrise(sydney, date) shouldBeWithinAMinuteOf LocalTime(7, 0)
                    }
                }
            }
        }

        // March 13 is the 72nd day of both 2021 and 2023, so the sun rises at nearly the same
        // instant. US daylight saving time started on March 14, 2021 and March 12, 2023.
        context("when daylight saving time is not in effect on the date") {
            it("returns the time in standard time") {
                val newYork = GeodeticCoordinates(40.7128.degrees, (-74.006).degrees)
                val date = LocalDate(2021, Month.MARCH, 13)
                withDefaultTimeZone("America/New_York") {
                    sut().getSunrise(newYork, date) shouldBeWithinAMinuteOf LocalTime(6, 10)
                }
            }
        }

        context("when daylight saving time is in effect on the date") {
            it("returns the time in daylight saving time") {
                val newYork = GeodeticCoordinates(40.7128.degrees, (-74.006).degrees)
                val date = LocalDate(2023, Month.MARCH, 13)
                withDefaultTimeZone("America/New_York") {
                    sut().getSunrise(newYork, date) shouldBeWithinAMinuteOf LocalTime(7, 11)
                }
            }
        }

        // Near the equinox, sunrise in Helsinki moves about 3 minutes a day, so a date one day
        // off, for example from a day of the year counted as if the year had no February 29,
        // fails.
        context("when the date is after February 29 in a leap year") {
            it("returns the time of sunrise on that date") {
                val helsinki = GeodeticCoordinates(60.1699.degrees, 24.9384.degrees)
                val date = LocalDate(2024, Month.MARCH, 20)
                withDefaultTimeZone("Europe/Helsinki") {
                    sut().getSunrise(helsinki, date) shouldBeWithinAMinuteOf LocalTime(6, 21)
                }
            }
        }

        context("when the device's time zone is ahead of the location's") {
            it("returns the time in the device's time zone") {
                val mitadDelMundo = GeodeticCoordinates((-0.00217).degrees, (-78.45581).degrees)
                val date = LocalDate(2023, Month.DECEMBER, 21)
                withDefaultTimeZone("Asia/Tokyo") {
                    sut().getSunrise(mitadDelMundo, date) shouldBeWithinAMinuteOf LocalTime(20, 8)
                }
            }
        }

        context("when the device's time zone is behind the location's") {
            it("returns the time in the device's time zone") {
                val sydney = GeodeticCoordinates((-33.8688).degrees, 151.2093.degrees)
                val date = LocalDate(2023, Month.DECEMBER, 21)
                withDefaultTimeZone("America/Los_Angeles") {
                    // 10:41 on December 20 in Los Angeles
                    sut().getSunrise(sydney, date) shouldBeWithinAMinuteOf LocalTime(10, 41)
                }
            }
        }

        context("when the coordinates are UTM coordinates") {
            it("returns the time for the equivalent geodetic coordinates") {
                val sydney = UtmCoordinates(
                    zone = 56,
                    hemisphere = Hemisphere.SOUTH,
                    easting = 334_369.meters,
                    northing = 6_250_948.meters
                )
                val date = LocalDate(2023, Month.DECEMBER, 21)
                withDefaultTimeZone("Australia/Sydney") {
                    sut().getSunrise(sydney, date) shouldBeWithinAMinuteOf LocalTime(5, 41)
                }
            }
        }

        context("when the sun stays below the horizon all day") {
            it("returns null") {
                val northOfLongyearbyen = GeodeticCoordinates(89.degrees, 15.49.degrees)
                val date = LocalDate(2023, Month.DECEMBER, 21)
                withDefaultTimeZone("Europe/Oslo") {
                    sut().getSunrise(northOfLongyearbyen, date).shouldBeNull()
                }
            }
        }

        context("when the sun stays above the horizon all day") {
            it("returns null") {
                val northOfLongyearbyen = GeodeticCoordinates(89.degrees, 15.49.degrees)
                val date = LocalDate(2023, Month.JUNE, 21)
                withDefaultTimeZone("Europe/Oslo") {
                    sut().getSunrise(northOfLongyearbyen, date).shouldBeNull()
                }
            }
        }
    }

    describe("getting sunset") {
        it("returns the time the sun sets below the horizon") {
            val mitadDelMundo = GeodeticCoordinates((-0.00217).degrees, (-78.45581).degrees)
            val date = LocalDate(2023, Month.DECEMBER, 21)
            withDefaultTimeZone("America/Guayaquil") {
                sut().getSunset(mitadDelMundo, date) shouldBeWithinAMinuteOf LocalTime(18, 16)
            }
        }

        context("when the location is in the southern hemisphere") {
            context("when the date is the December solstice") {
                it("returns the late sunset of the southern summer") {
                    val sydney = GeodeticCoordinates((-33.8688).degrees, 151.2093.degrees)
                    val date = LocalDate(2023, Month.DECEMBER, 21)
                    withDefaultTimeZone("Australia/Sydney") {
                        sut().getSunset(sydney, date) shouldBeWithinAMinuteOf LocalTime(20, 5)
                    }
                }
            }

            context("when the date is the June solstice") {
                it("returns the early sunset of the southern winter") {
                    val sydney = GeodeticCoordinates((-33.8688).degrees, 151.2093.degrees)
                    val date = LocalDate(2023, Month.JUNE, 21)
                    withDefaultTimeZone("Australia/Sydney") {
                        sut().getSunset(sydney, date) shouldBeWithinAMinuteOf LocalTime(16, 54)
                    }
                }
            }
        }

        // March 13 is the 72nd day of both 2021 and 2023, so the sun sets at nearly the same
        // instant. US daylight saving time started on March 14, 2021 and March 12, 2023.
        context("when daylight saving time is not in effect on the date") {
            it("returns the time in standard time") {
                val newYork = GeodeticCoordinates(40.7128.degrees, (-74.006).degrees)
                val date = LocalDate(2021, Month.MARCH, 13)
                withDefaultTimeZone("America/New_York") {
                    sut().getSunset(newYork, date) shouldBeWithinAMinuteOf LocalTime(18, 1)
                }
            }
        }

        context("when daylight saving time is in effect on the date") {
            it("returns the time in daylight saving time") {
                val newYork = GeodeticCoordinates(40.7128.degrees, (-74.006).degrees)
                val date = LocalDate(2023, Month.MARCH, 13)
                withDefaultTimeZone("America/New_York") {
                    sut().getSunset(newYork, date) shouldBeWithinAMinuteOf LocalTime(19, 0)
                }
            }
        }

        context("when the device's time zone is ahead of the location's") {
            it("returns the time in the device's time zone") {
                val mitadDelMundo = GeodeticCoordinates((-0.00217).degrees, (-78.45581).degrees)
                val date = LocalDate(2023, Month.DECEMBER, 21)
                withDefaultTimeZone("Asia/Tokyo") {
                    // 08:16 on December 22 in Tokyo
                    sut().getSunset(mitadDelMundo, date) shouldBeWithinAMinuteOf LocalTime(8, 16)
                }
            }
        }

        context("when the device's time zone is behind the location's") {
            it("returns the time in the device's time zone") {
                val sydney = GeodeticCoordinates((-33.8688).degrees, 151.2093.degrees)
                val date = LocalDate(2023, Month.DECEMBER, 21)
                withDefaultTimeZone("America/Los_Angeles") {
                    sut().getSunset(sydney, date) shouldBeWithinAMinuteOf LocalTime(1, 5)
                }
            }
        }

        context("when the coordinates are UTM coordinates") {
            it("returns the time for the equivalent geodetic coordinates") {
                val sydney = UtmCoordinates(
                    zone = 56,
                    hemisphere = Hemisphere.SOUTH,
                    easting = 334_369.meters,
                    northing = 6_250_948.meters
                )
                val date = LocalDate(2023, Month.DECEMBER, 21)
                withDefaultTimeZone("Australia/Sydney") {
                    sut().getSunset(sydney, date) shouldBeWithinAMinuteOf LocalTime(20, 5)
                }
            }
        }

        context("when the sun stays below the horizon all day") {
            it("returns null") {
                val northOfLongyearbyen = GeodeticCoordinates(89.degrees, 15.49.degrees)
                val date = LocalDate(2023, Month.DECEMBER, 21)
                withDefaultTimeZone("Europe/Oslo") {
                    sut().getSunset(northOfLongyearbyen, date).shouldBeNull()
                }
            }
        }

        context("when the sun stays above the horizon all day") {
            it("returns null") {
                val northOfLongyearbyen = GeodeticCoordinates(89.degrees, 15.49.degrees)
                val date = LocalDate(2023, Month.JUNE, 21)
                withDefaultTimeZone("Europe/Oslo") {
                    sut().getSunset(northOfLongyearbyen, date).shouldBeNull()
                }
            }
        }
    }

    describe("getting civil dusk") {
        it("returns the time the sun sets to 6° below the horizon") {
            val mitadDelMundo = GeodeticCoordinates((-0.00217).degrees, (-78.45581).degrees)
            val date = LocalDate(2023, Month.DECEMBER, 21)
            withDefaultTimeZone("America/Guayaquil") {
                sut().getCivilDusk(mitadDelMundo, date) shouldBeWithinAMinuteOf LocalTime(18, 38)
            }
        }

        context("when the sun stays more than 6° below the horizon all day") {
            it("returns null") {
                val northOfLongyearbyen = GeodeticCoordinates(89.degrees, 15.49.degrees)
                val date = LocalDate(2023, Month.DECEMBER, 21)
                withDefaultTimeZone("Europe/Oslo") {
                    sut().getCivilDusk(northOfLongyearbyen, date).shouldBeNull()
                }
            }
        }
    }

    describe("getting nautical dusk") {
        it("returns the time the sun sets to 12° below the horizon") {
            val mitadDelMundo = GeodeticCoordinates((-0.00217).degrees, (-78.45581).degrees)
            val date = LocalDate(2023, Month.DECEMBER, 21)
            withDefaultTimeZone("America/Guayaquil") {
                sut().getNauticalDusk(mitadDelMundo, date) shouldBeWithinAMinuteOf LocalTime(19, 4)
            }
        }

        context("when the sun stays more than 12° below the horizon all day") {
            it("returns null") {
                val northOfLongyearbyen = GeodeticCoordinates(89.degrees, 15.49.degrees)
                val date = LocalDate(2023, Month.DECEMBER, 21)
                withDefaultTimeZone("Europe/Oslo") {
                    sut().getNauticalDusk(northOfLongyearbyen, date).shouldBeNull()
                }
            }
        }
    }

    describe("getting astronomical dusk") {
        it("returns the time the sun sets to 18° below the horizon") {
            val mitadDelMundo = GeodeticCoordinates((-0.00217).degrees, (-78.45581).degrees)
            val date = LocalDate(2023, Month.DECEMBER, 21)
            withDefaultTimeZone("America/Guayaquil") {
                sut().getAstronomicalDusk(mitadDelMundo, date) shouldBeWithinAMinuteOf LocalTime(19, 31)
            }
        }

        context("when the sun stays more than 18° below the horizon all day") {
            it("returns null") {
                val northOfLongyearbyen = GeodeticCoordinates(89.degrees, 15.49.degrees)
                val date = LocalDate(2023, Month.DECEMBER, 21)
                withDefaultTimeZone("Europe/Oslo") {
                    sut().getAstronomicalDusk(northOfLongyearbyen, date).shouldBeNull()
                }
            }
        }

        context("when the sun stays less than 18° below the horizon all night") {
            it("returns null") {
                val greenwich = GeodeticCoordinates(51.4779.degrees, 0.degrees)
                val date = LocalDate(2023, Month.JUNE, 21)
                withDefaultTimeZone("Europe/London") {
                    sut().getAstronomicalDusk(greenwich, date).shouldBeNull()
                }
            }
        }
    }
})

/**
 * Asserts that this time is within a minute of [expected], so a reference time rounded to the
 * minute matches a calculation that differs by a few seconds.
 */
private infix fun LocalTime?.shouldBeWithinAMinuteOf(expected: LocalTime) {
    val expectedSecond = expected.toSecondOfDay()
    shouldNotBeNull().shouldBeBetween(
        LocalTime.fromSecondOfDay(expectedSecond - SECONDS_PER_MINUTE),
        LocalTime.fromSecondOfDay(expectedSecond + SECONDS_PER_MINUTE)
    )
}

private fun withDefaultTimeZone(zoneId: String, block: () -> Unit) {
    val originalTimeZone = TimeZone.getDefault()
    TimeZone.setDefault(TimeZone.getTimeZone(zoneId))
    try {
        block()
    } finally {
        TimeZone.setDefault(originalTimeZone)
    }
}

private const val SECONDS_PER_MINUTE = 60
