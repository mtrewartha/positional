package io.trewartha.positional.core.ui.format

import java.util.Locale
import kotlin.time.Clock
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone

/**
 * Formats dates and times for display to the user.
 */
public interface DateTimeFormatter {

    /**
     * Formats [localDate] as a locale-appropriate date.
     */
    public fun formatDate(localDate: LocalDate): String

    /**
     * Formats [localDateTime] as a locale-appropriate date and time.
     */
    public fun formatDateTime(localDateTime: LocalDateTime): String

    /**
     * Formats the day of the week of [localDate] as its full name.
     */
    public fun formatFullDayOfWeek(localDate: LocalDate): String

    /**
     * Formats [localTime] as a locale-appropriate time, with seconds if [includeSeconds] is `true`.
     */
    public fun formatTime(localTime: LocalTime, includeSeconds: Boolean = false): String
}

/**
 * Returns a new [DateTimeFormatter] that calls [localeProvider] and [timeZoneProvider] each time it
 * formats, so its output follows changes to either. The time zone's UTC offset on the current date,
 * read from [clock], applies when it formats a time without a date.
 */
public fun DateTimeFormatter(
    clock: Clock,
    localeProvider: () -> Locale,
    timeZoneProvider: () -> TimeZone,
): DateTimeFormatter = SystemDateTimeFormatter(clock, localeProvider, timeZoneProvider)
