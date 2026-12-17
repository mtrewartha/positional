package io.trewartha.positional.core.test

import io.kotest.property.Arb
import io.kotest.property.arbitrary.boolean
import io.kotest.property.arbitrary.int
import io.kotest.property.arbitrary.localDate
import io.kotest.property.arbitrary.localTime
import io.kotest.property.arbitrary.long
import io.kotest.property.arbitrary.map
import io.kotest.property.arbitrary.next
import io.kotest.property.arbitrary.zoneId
import kotlin.time.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toKotlinLocalDate
import kotlinx.datetime.toKotlinLocalTime
import kotlinx.datetime.toKotlinTimeZone

/**
 * Returns an [Arb] of dates from 1900 through 2100.
 */
public fun Arb.Companion.date(): Arb<LocalDate> =
    Arb.localDate(java.time.LocalDate.of(1900, 1, 1), java.time.LocalDate.of(2100, 12, 31))
        .map { it.toKotlinLocalDate() }

/**
 * Returns an [Arb] of times of day.
 */
public fun Arb.Companion.time(): Arb<LocalTime> = Arb.localTime().map { it.toKotlinLocalTime() }

/**
 * Returns an [Arb] of time zones: regions, such as `America/Chicago`, and fixed UTC offsets from
 * -18:00 to +18:00.
 */
public fun Arb.Companion.timeZone(): Arb<TimeZone> = Arb.zoneId().map { it.toKotlinTimeZone() }

/**
 * Returns a random [Boolean].
 */
public fun randomBoolean(): Boolean = Arb.boolean().next(TEST_RANDOM_SOURCE)

/**
 * Returns a random [Instant] at or after the Unix epoch.
 */
public fun randomInstant(): Instant =
    Instant.fromEpochMilliseconds(Arb.long(0L..Long.MAX_VALUE).next(TEST_RANDOM_SOURCE))

/**
 * Returns a random [Int] in [range].
 */
public fun randomInt(range: IntRange = Int.MIN_VALUE..Int.MAX_VALUE): Int =
    Arb.int(range).next(TEST_RANDOM_SOURCE)

/**
 * Returns this value or `null`, chosen at random.
 */
public fun <T : Any> T.orNull(): T? = if (randomBoolean()) this else null
