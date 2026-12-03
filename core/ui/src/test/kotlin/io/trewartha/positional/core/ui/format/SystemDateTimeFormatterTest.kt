package io.trewartha.positional.core.ui.format

import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.shouldBe
import io.kotest.property.Arb
import io.kotest.property.Exhaustive
import io.kotest.property.arbitrary.long
import io.kotest.property.checkAll
import io.kotest.property.exhaustive.collection
import io.trewartha.positional.core.test.FakeClock
import java.util.Locale
import kotlin.time.Clock
import kotlin.time.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone

// Java 21 CLDR data uses U+202F (narrow no-break space) before AM/PM indicators in en-US locale,
// so expected en-US times contain \u202F.
class SystemDateTimeFormatterTest : DescribeSpec({

    fun sut(
        clock: Clock = FakeClock(),
        localeProvider: () -> Locale,
        timeZoneProvider: () -> TimeZone,
    ): SystemDateTimeFormatter = SystemDateTimeFormatter(clock, localeProvider, timeZoneProvider)

    describe("formatting a date") {
        context("when the locale is US English") {
            it("returns the date in medium format") {
                checkAll(Exhaustive.timeZones()) { timeZone ->
                    sut(localeProvider = { Locale.US }, timeZoneProvider = { timeZone })
                        .formatDate(LocalDate(2024, 1, 15))
                        .shouldBe("Jan 15, 2024")
                }
            }
        }

        context("when the locale is German") {
            it("returns the date in German medium format") {
                sut(localeProvider = { Locale.GERMANY }, timeZoneProvider = { TimeZone.UTC })
                    .formatDate(LocalDate(2024, 1, 15))
                    .shouldBe("15.01.2024")
            }
        }

        context("when the time zone changes after the formatter is created") {
            it("keeps the calendar date") {
                var timeZone: TimeZone = TimeZone.UTC
                val subject = sut(localeProvider = { Locale.US }, timeZoneProvider = { timeZone })

                timeZone = TimeZone.of("Asia/Tokyo")

                subject.formatDate(LocalDate(2024, 1, 15)).shouldBe("Jan 15, 2024")
            }
        }
    }

    describe("formatting a date and time") {
        context("when the locale is US English") {
            context("when the time is before noon") {
                it("returns the date and time in medium date and short time format") {
                    checkAll(Exhaustive.timeZones()) { timeZone ->
                        sut(localeProvider = { Locale.US }, timeZoneProvider = { timeZone })
                            .formatDateTime(LocalDateTime(2024, 1, 15, 11, 22, 0))
                            .shouldBe("Jan 15, 2024, 11:22\u202FAM")
                    }
                }
            }

            context("when the time is after noon") {
                it("returns the date and time in medium date and short time format") {
                    checkAll(Exhaustive.timeZones()) { timeZone ->
                        sut(localeProvider = { Locale.US }, timeZoneProvider = { timeZone })
                            .formatDateTime(LocalDateTime(2024, 1, 15, 23, 59, 0))
                            .shouldBe("Jan 15, 2024, 11:59\u202FPM")
                    }
                }
            }
        }

        context("when the locale is German") {
            it("returns the date and time in German medium date and short time format") {
                sut(localeProvider = { Locale.GERMANY }, timeZoneProvider = { TimeZone.UTC })
                    .formatDateTime(LocalDateTime(2024, 1, 15, 11, 22, 0))
                    .shouldBe("15.01.2024, 11:22")
            }
        }
    }

    describe("formatting the full day of the week") {
        context("when the locale is US English") {
            it("returns the full English name of the day") {
                checkAll(
                    Exhaustive.collection(
                        listOf(
                            LocalDate(2024, 1, 15) to "Monday",
                            LocalDate(2024, 1, 16) to "Tuesday",
                            LocalDate(2024, 1, 17) to "Wednesday",
                            LocalDate(2024, 1, 18) to "Thursday",
                            LocalDate(2024, 1, 19) to "Friday",
                            LocalDate(2024, 1, 20) to "Saturday",
                            LocalDate(2024, 1, 21) to "Sunday",
                        )
                    ),
                    Exhaustive.timeZones(),
                ) { (date, expectedDayName), timeZone ->
                    sut(localeProvider = { Locale.US }, timeZoneProvider = { timeZone })
                        .formatFullDayOfWeek(date)
                        .shouldBe(expectedDayName)
                }
            }
        }

        context("when the locale is German") {
            it("returns the full German name of the day") {
                sut(localeProvider = { Locale.GERMANY }, timeZoneProvider = { TimeZone.UTC })
                    .formatFullDayOfWeek(LocalDate(2024, 1, 15))
                    .shouldBe("Montag")
            }
        }
    }

    describe("formatting a time") {
        context("when the locale is US English") {
            context("when seconds are not requested") {
                it("omits seconds from the result") {
                    sut(
                        clock = FakeClock(Instant.parse("2024-01-15T12:00:00Z")),
                        localeProvider = { Locale.US },
                        timeZoneProvider = { TimeZone.UTC },
                    ).formatTime(LocalTime(11, 22, 33), includeSeconds = false)
                        .shouldBe("11:22\u202FAM")
                }
            }

            context("when the caller doesn't say whether to include seconds") {
                it("omits seconds from the result") {
                    sut(
                        clock = FakeClock(Instant.parse("2024-01-15T12:00:00Z")),
                        localeProvider = { Locale.US },
                        timeZoneProvider = { TimeZone.UTC },
                    ).formatTime(LocalTime(11, 22, 33))
                        .shouldBe("11:22\u202FAM")
                }
            }

            context("when seconds are requested") {
                it("includes seconds in the result") {
                    checkAll(Exhaustive.timeZones()) { timeZone ->
                        // From 1970 up to 2100
                        val now = Arb.long(0L..<4_102_444_800_000L).bind()
                        sut(
                            clock = FakeClock(Instant.fromEpochMilliseconds(now)),
                            localeProvider = { Locale.US },
                            timeZoneProvider = { timeZone },
                        ).formatTime(LocalTime(11, 22, 33), includeSeconds = true)
                            .shouldBe("11:22:33\u202FAM")
                    }
                }

                context("when the time is the last second of the day") {
                    it("formats it as 11:59:59 PM") {
                        sut(
                            clock = FakeClock(Instant.parse("2024-01-15T12:00:00Z")),
                            localeProvider = { Locale.US },
                            timeZoneProvider = { TimeZone.UTC },
                        ).formatTime(LocalTime(23, 59, 59), includeSeconds = true)
                            .shouldBe("11:59:59\u202FPM")
                    }
                }
            }

            context("when the time is midnight") {
                it("formats it as 12 AM") {
                    sut(
                        clock = FakeClock(Instant.parse("2024-01-15T12:00:00Z")),
                        localeProvider = { Locale.US },
                        timeZoneProvider = { TimeZone.UTC },
                    ).formatTime(LocalTime(0, 0, 0)).shouldBe("12:00\u202FAM")
                }
            }

            context("when the time is noon") {
                it("formats it as 12 PM") {
                    sut(
                        clock = FakeClock(Instant.parse("2024-01-15T12:00:00Z")),
                        localeProvider = { Locale.US },
                        timeZoneProvider = { TimeZone.UTC },
                    ).formatTime(LocalTime(12, 0, 0)).shouldBe("12:00\u202FPM")
                }
            }

            context("when the time zone is New York") {
                context("when the clock's date is the spring-forward date") {
                    context("when the time is after the skipped hour") {
                        it("returns the same wall-clock time") {
                            sut(
                                clock = FakeClock(Instant.parse("2024-03-10T12:00:00Z")),
                                localeProvider = { Locale.US },
                                timeZoneProvider = { TimeZone.of("America/New_York") },
                            ).formatTime(LocalTime(11, 22, 33)).shouldBe("11:22\u202FAM")
                        }
                    }

                    context("when the time is inside the skipped hour") {
                        it("shifts the time forward by an hour") {
                            sut(
                                clock = FakeClock(Instant.parse("2024-03-10T12:00:00Z")),
                                localeProvider = { Locale.US },
                                timeZoneProvider = { TimeZone.of("America/New_York") },
                            ).formatTime(LocalTime(2, 30, 0)).shouldBe("3:30\u202FAM")
                        }
                    }
                }

                context("when the clock's date is the fall-back date") {
                    context("when the time is inside the repeated hour") {
                        it("returns the same wall-clock time") {
                            sut(
                                clock = FakeClock(Instant.parse("2024-11-03T12:00:00Z")),
                                localeProvider = { Locale.US },
                                timeZoneProvider = { TimeZone.of("America/New_York") },
                            ).formatTime(LocalTime(1, 30, 0)).shouldBe("1:30\u202FAM")
                        }
                    }
                }
            }
        }

        context("when the locale is German") {
            it("formats the time on a 24-hour clock") {
                sut(
                    clock = FakeClock(Instant.parse("2024-01-15T12:00:00Z")),
                    localeProvider = { Locale.GERMANY },
                    timeZoneProvider = { TimeZone.UTC },
                ).formatTime(LocalTime(15, 22, 33), includeSeconds = true)
                    .shouldBe("15:22:33")
            }
        }

        context("when the time zone changes after the formatter is created") {
            it("applies the new time zone") {
                // 2:30 doesn't exist in New York on this date, so only a formatter that reads the
                // new time zone shifts it to 3:30.
                var timeZone: TimeZone = TimeZone.UTC
                val subject = sut(
                    clock = FakeClock(Instant.parse("2024-03-10T12:00:00Z")),
                    localeProvider = { Locale.US },
                    timeZoneProvider = { timeZone },
                )

                timeZone = TimeZone.of("America/New_York")

                subject.formatTime(LocalTime(2, 30, 0)).shouldBe("3:30\u202FAM")
            }
        }

        context("when the locale changes after the formatter is created") {
            it("applies the new locale") {
                var locale = Locale.US
                val subject = sut(
                    clock = FakeClock(Instant.parse("2024-01-15T12:00:00Z")),
                    localeProvider = { locale },
                    timeZoneProvider = { TimeZone.UTC },
                )

                locale = Locale.GERMANY

                subject.formatTime(LocalTime(15, 22, 33), includeSeconds = true)
                    .shouldBe("15:22:33")
            }
        }
    }
})

private fun Exhaustive.Companion.timeZones() = collection(
    listOf(
        TimeZone.UTC,
        TimeZone.of("Asia/Tokyo"),
        TimeZone.of("America/Los_Angeles"),
        TimeZone.of("Pacific/Kiritimati"),
        TimeZone.of("Pacific/Pago_Pago"),
    )
)
