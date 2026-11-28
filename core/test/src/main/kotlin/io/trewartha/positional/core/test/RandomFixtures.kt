package io.trewartha.positional.core.test

import io.kotest.property.Arb
import io.kotest.property.arbitrary.boolean
import io.kotest.property.arbitrary.int
import io.kotest.property.arbitrary.long
import io.kotest.property.arbitrary.next
import kotlin.time.Instant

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
