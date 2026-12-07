package io.trewartha.positional.sun

import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import io.trewartha.positional.core.measurement.GeodeticCoordinates
import io.trewartha.positional.core.measurement.Hemisphere
import io.trewartha.positional.core.measurement.UtmCoordinates
import io.trewartha.positional.core.measurement.degrees
import io.trewartha.positional.core.measurement.meters
import java.util.TimeZone
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.Month

class MainSolarTimesRepositoryTest : DescribeSpec({

    fun sut() = MainSolarTimesRepository()

    describe("getting astronomical dawn") {
        context("for a location near the equator") {
            context("on the December solstice") {
                it("returns the correct time") {
                    val mitadDelMundo = GeodeticCoordinates((-0.00217).degrees, (-78.45581).degrees)
                    val winterSolstice2023 = LocalDate(2023, Month.DECEMBER, 21)
                    withDefaultTimeZone("America/Guayaquil") {
                        sut().getAstronomicalDawn(mitadDelMundo, winterSolstice2023).shouldBe(LocalTime(4, 53))
                    }
                }
            }
        }

        context("for a location near the north pole") {
            context("on the December solstice") {
                it("returns null") {
                    val northOfLongyearbyen = GeodeticCoordinates(89.degrees, 15.490.degrees)
                    val winterSolstice2023 = LocalDate(2023, Month.DECEMBER, 21)
                    withDefaultTimeZone("Europe/Oslo") {
                        sut().getAstronomicalDawn(northOfLongyearbyen, winterSolstice2023).shouldBeNull()
                    }
                }
            }
        }

        context("for a mid-latitude location") {
            context("on the June solstice") {
                it("returns null") {
                    val coordinates = GeodeticCoordinates(51.4779.degrees, 0.degrees)
                    val date = LocalDate(2023, Month.JUNE, 21)
                    withDefaultTimeZone("Europe/London") {
                        sut().getAstronomicalDawn(coordinates, date).shouldBeNull()
                    }
                }
            }
        }
    }

    describe("getting nautical dawn") {
        context("for a location near the equator") {
            context("on the December solstice") {
                it("returns the correct time") {
                    val mitadDelMundo = GeodeticCoordinates((-0.00217).degrees, (-78.45581).degrees)
                    val winterSolstice2023 = LocalDate(2023, Month.DECEMBER, 21)
                    withDefaultTimeZone("America/Guayaquil") {
                        sut().getNauticalDawn(mitadDelMundo, winterSolstice2023).shouldBe(LocalTime(5, 19))
                    }
                }
            }
        }

        context("for a location near the north pole") {
            context("on the December solstice") {
                it("returns null") {
                    val northOfLongyearbyen = GeodeticCoordinates(89.degrees, 15.490.degrees)
                    val winterSolstice2023 = LocalDate(2023, Month.DECEMBER, 21)
                    withDefaultTimeZone("Europe/Oslo") {
                        sut().getNauticalDawn(northOfLongyearbyen, winterSolstice2023).shouldBeNull()
                    }
                }
            }
        }
    }

    describe("getting civil dawn") {
        context("for a location near the equator") {
            context("on the December solstice") {
                it("returns the correct time") {
                    val mitadDelMundo = GeodeticCoordinates((-0.00217).degrees, (-78.45581).degrees)
                    val winterSolstice2023 = LocalDate(2023, Month.DECEMBER, 21)
                    withDefaultTimeZone("America/Guayaquil") {
                        sut().getCivilDawn(mitadDelMundo, winterSolstice2023).shouldBe(LocalTime(5, 46))
                    }
                }
            }
        }

        context("for a location near the north pole") {
            context("on the December solstice") {
                it("returns null") {
                    val northOfLongyearbyen = GeodeticCoordinates(89.degrees, 15.490.degrees)
                    val winterSolstice2023 = LocalDate(2023, Month.DECEMBER, 21)
                    withDefaultTimeZone("Europe/Oslo") {
                        sut().getCivilDawn(northOfLongyearbyen, winterSolstice2023).shouldBeNull()
                    }
                }
            }
        }
    }

    describe("getting sunrise") {
        context("for a location near the equator") {
            context("on the December solstice") {
                it("returns the correct time") {
                    val mitadDelMundo = GeodeticCoordinates((-0.00217).degrees, (-78.45581).degrees)
                    val winterSolstice2023 = LocalDate(2023, Month.DECEMBER, 21)
                    withDefaultTimeZone("America/Guayaquil") {
                        sut().getSunrise(mitadDelMundo, winterSolstice2023).shouldBe(LocalTime(6, 8))
                    }
                }

                context("when the device's time zone is far ahead of the location's") {
                    it("returns the time in the device's time zone") {
                        val coordinates = GeodeticCoordinates((-0.00217).degrees, (-78.45581).degrees)
                        val date = LocalDate(2023, Month.DECEMBER, 21)
                        withDefaultTimeZone("Asia/Tokyo") {
                            sut().getSunrise(coordinates, date).shouldBe(LocalTime(20, 8))
                        }
                    }
                }
            }
        }

        context("for a location near the north pole") {
            context("on the December solstice") {
                it("returns null") {
                    val northOfLongyearbyen = GeodeticCoordinates(89.degrees, 15.490.degrees)
                    val winterSolstice2023 = LocalDate(2023, Month.DECEMBER, 21)
                    withDefaultTimeZone("Europe/Oslo") {
                        sut().getSunrise(northOfLongyearbyen, winterSolstice2023).shouldBeNull()
                    }
                }
            }

            context("on the June solstice") {
                it("returns null") {
                    val coordinates = GeodeticCoordinates(89.degrees, 15.490.degrees)
                    val date = LocalDate(2023, Month.JUNE, 21)
                    withDefaultTimeZone("Europe/Oslo") {
                        sut().getSunrise(coordinates, date).shouldBeNull()
                    }
                }
            }
        }

        context("for a location in the southern hemisphere") {
            context("on the December solstice") {
                it("returns the correct time") {
                    val coordinates = GeodeticCoordinates((-33.8688).degrees, 151.2093.degrees)
                    val date = LocalDate(2023, Month.DECEMBER, 21)
                    withDefaultTimeZone("Australia/Sydney") {
                        sut().getSunrise(coordinates, date).shouldBe(LocalTime(5, 41))
                    }
                }

                context("given as UTM coordinates") {
                    it("returns the correct time") {
                        val coordinates = UtmCoordinates(
                            zone = 56,
                            hemisphere = Hemisphere.SOUTH,
                            easting = 334_369.meters,
                            northing = 6_250_948.meters
                        )
                        val date = LocalDate(2023, Month.DECEMBER, 21)
                        withDefaultTimeZone("Australia/Sydney") {
                            sut().getSunrise(coordinates, date).shouldBe(LocalTime(5, 41))
                        }
                    }
                }
            }

            context("on the June solstice") {
                it("returns the correct time") {
                    val coordinates = GeodeticCoordinates((-33.8688).degrees, 151.2093.degrees)
                    val date = LocalDate(2023, Month.JUNE, 21)
                    withDefaultTimeZone("Australia/Sydney") {
                        sut().getSunrise(coordinates, date).shouldBe(LocalTime(7, 0))
                    }
                }
            }
        }

        context("for a mid-latitude location") {
            context("on March 13 before daylight saving time starts") {
                it("returns the correct time") {
                    val coordinates = GeodeticCoordinates(40.7128.degrees, (-74.006).degrees)
                    val date = LocalDate(2021, Month.MARCH, 13)
                    withDefaultTimeZone("America/New_York") {
                        sut().getSunrise(coordinates, date).shouldBe(LocalTime(6, 11))
                    }
                }
            }

            context("on March 13 after daylight saving time starts") {
                it("returns the correct time") {
                    val coordinates = GeodeticCoordinates(40.7128.degrees, (-74.006).degrees)
                    val date = LocalDate(2023, Month.MARCH, 13)
                    withDefaultTimeZone("America/New_York") {
                        sut().getSunrise(coordinates, date).shouldBe(LocalTime(7, 11))
                    }
                }
            }
        }
    }

    describe("getting sunset") {
        context("for a location near the equator") {
            context("on the December solstice") {
                it("returns the correct time") {
                    val mitadDelMundo = GeodeticCoordinates((-0.00217).degrees, (-78.45581).degrees)
                    val winterSolstice2023 = LocalDate(2023, Month.DECEMBER, 21)
                    withDefaultTimeZone("America/Guayaquil") {
                        sut().getSunset(mitadDelMundo, winterSolstice2023).shouldBe(LocalTime(18, 16))
                    }
                }

                context("when the device's time zone is far ahead of the location's") {
                    it("returns the time in the device's time zone") {
                        val coordinates = GeodeticCoordinates((-0.00217).degrees, (-78.45581).degrees)
                        val date = LocalDate(2023, Month.DECEMBER, 21)
                        withDefaultTimeZone("Asia/Tokyo") {
                            sut().getSunset(coordinates, date).shouldBe(LocalTime(8, 16))
                        }
                    }
                }
            }
        }

        context("for a location near the north pole") {
            context("on the December solstice") {
                it("returns null") {
                    val northOfLongyearbyen = GeodeticCoordinates(89.degrees, 15.490.degrees)
                    val winterSolstice2023 = LocalDate(2023, Month.DECEMBER, 21)
                    withDefaultTimeZone("Europe/Oslo") {
                        sut().getSunset(northOfLongyearbyen, winterSolstice2023).shouldBeNull()
                    }
                }
            }

            context("on the June solstice") {
                it("returns null") {
                    val coordinates = GeodeticCoordinates(89.degrees, 15.490.degrees)
                    val date = LocalDate(2023, Month.JUNE, 21)
                    withDefaultTimeZone("Europe/Oslo") {
                        sut().getSunset(coordinates, date).shouldBeNull()
                    }
                }
            }
        }

        context("for a location in the southern hemisphere") {
            context("on the December solstice") {
                it("returns the correct time") {
                    val coordinates = GeodeticCoordinates((-33.8688).degrees, 151.2093.degrees)
                    val date = LocalDate(2023, Month.DECEMBER, 21)
                    withDefaultTimeZone("Australia/Sydney") {
                        sut().getSunset(coordinates, date).shouldBe(LocalTime(20, 5))
                    }
                }

                context("given as UTM coordinates") {
                    it("returns the correct time") {
                        val coordinates = UtmCoordinates(
                            zone = 56,
                            hemisphere = Hemisphere.SOUTH,
                            easting = 334_369.meters,
                            northing = 6_250_948.meters
                        )
                        val date = LocalDate(2023, Month.DECEMBER, 21)
                        withDefaultTimeZone("Australia/Sydney") {
                            sut().getSunset(coordinates, date).shouldBe(LocalTime(20, 5))
                        }
                    }
                }
            }

            context("on the June solstice") {
                it("returns the correct time") {
                    val coordinates = GeodeticCoordinates((-33.8688).degrees, 151.2093.degrees)
                    val date = LocalDate(2023, Month.JUNE, 21)
                    withDefaultTimeZone("Australia/Sydney") {
                        sut().getSunset(coordinates, date).shouldBe(LocalTime(16, 54))
                    }
                }
            }
        }

        context("for a mid-latitude location") {
            context("on March 13 before daylight saving time starts") {
                it("returns the correct time") {
                    val coordinates = GeodeticCoordinates(40.7128.degrees, (-74.006).degrees)
                    val date = LocalDate(2021, Month.MARCH, 13)
                    withDefaultTimeZone("America/New_York") {
                        sut().getSunset(coordinates, date).shouldBe(LocalTime(18, 0))
                    }
                }
            }

            context("on March 13 after daylight saving time starts") {
                it("returns the correct time") {
                    val coordinates = GeodeticCoordinates(40.7128.degrees, (-74.006).degrees)
                    val date = LocalDate(2023, Month.MARCH, 13)
                    withDefaultTimeZone("America/New_York") {
                        sut().getSunset(coordinates, date).shouldBe(LocalTime(19, 0))
                    }
                }
            }
        }
    }

    describe("getting civil dusk") {
        context("for a location near the equator") {
            context("on the December solstice") {
                it("returns the correct time") {
                    val mitadDelMundo = GeodeticCoordinates((-0.00217).degrees, (-78.45581).degrees)
                    val winterSolstice2023 = LocalDate(2023, Month.DECEMBER, 21)
                    withDefaultTimeZone("America/Guayaquil") {
                        sut().getCivilDusk(mitadDelMundo, winterSolstice2023).shouldBe(LocalTime(18, 38))
                    }
                }
            }
        }

        context("for a location near the north pole") {
            context("on the December solstice") {
                it("returns null") {
                    val northOfLongyearbyen = GeodeticCoordinates(89.degrees, 15.490.degrees)
                    val winterSolstice2023 = LocalDate(2023, Month.DECEMBER, 21)
                    withDefaultTimeZone("Europe/Oslo") {
                        sut().getCivilDusk(northOfLongyearbyen, winterSolstice2023).shouldBeNull()
                    }
                }
            }
        }
    }

    describe("getting nautical dusk") {
        context("for a location near the equator") {
            context("on the December solstice") {
                it("returns the correct time") {
                    val mitadDelMundo = GeodeticCoordinates((-0.00217).degrees, (-78.45581).degrees)
                    val winterSolstice2023 = LocalDate(2023, Month.DECEMBER, 21)
                    withDefaultTimeZone("America/Guayaquil") {
                        sut().getNauticalDusk(mitadDelMundo, winterSolstice2023).shouldBe(LocalTime(19, 4))
                    }
                }
            }
        }

        context("for a location near the north pole") {
            context("on the December solstice") {
                it("returns null") {
                    val northOfLongyearbyen = GeodeticCoordinates(89.degrees, 15.490.degrees)
                    val winterSolstice2023 = LocalDate(2023, Month.DECEMBER, 21)
                    withDefaultTimeZone("Europe/Oslo") {
                        sut().getNauticalDusk(northOfLongyearbyen, winterSolstice2023).shouldBeNull()
                    }
                }
            }
        }
    }

    describe("getting astronomical dusk") {
        context("for a location near the equator") {
            context("on the December solstice") {
                it("returns the correct time") {
                    val mitadDelMundo = GeodeticCoordinates((-0.00217).degrees, (-78.45581).degrees)
                    val winterSolstice2023 = LocalDate(2023, Month.DECEMBER, 21)
                    withDefaultTimeZone("America/Guayaquil") {
                        sut().getAstronomicalDusk(mitadDelMundo, winterSolstice2023).shouldBe(LocalTime(19, 31))
                    }
                }
            }
        }

        context("for a location near the north pole") {
            context("on the December solstice") {
                it("returns null") {
                    val northOfLongyearbyen = GeodeticCoordinates(89.degrees, 15.490.degrees)
                    val winterSolstice2023 = LocalDate(2023, Month.DECEMBER, 21)
                    withDefaultTimeZone("Europe/Oslo") {
                        sut().getAstronomicalDusk(northOfLongyearbyen, winterSolstice2023).shouldBeNull()
                    }
                }
            }
        }

        context("for a mid-latitude location") {
            context("on the June solstice") {
                it("returns null") {
                    val coordinates = GeodeticCoordinates(51.4779.degrees, 0.degrees)
                    val date = LocalDate(2023, Month.JUNE, 21)
                    withDefaultTimeZone("Europe/London") {
                        sut().getAstronomicalDusk(coordinates, date).shouldBeNull()
                    }
                }
            }
        }
    }
})

private fun withDefaultTimeZone(zoneId: String, block: () -> Unit) {
    val originalTimeZone = TimeZone.getDefault()
    TimeZone.setDefault(TimeZone.getTimeZone(zoneId))
    try {
        block()
    } finally {
        TimeZone.setDefault(originalTimeZone)
    }
}
