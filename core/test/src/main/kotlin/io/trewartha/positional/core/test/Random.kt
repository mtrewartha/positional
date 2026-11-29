package io.trewartha.positional.core.test

import io.kotest.property.RandomSource
import kotlin.random.Random

/**
 * Seed of [TEST_RANDOM], taken from the current time and printed once when initialized.
 *
 * @see TEST_RANDOM
 */
public val TEST_RANDOM_SEED: Long =
    System.currentTimeMillis().also { println("Random test seed: $it") }

/**
 * Seeded [Random] for test fixture data.
 *
 * For a given [TEST_RANDOM_SEED], the same sequence of calls returns the same values, so a run's
 * data can be reproduced from its printed seed.
 *
 * @see TEST_RANDOM_SEED
 */
public val TEST_RANDOM: Random = Random(TEST_RANDOM_SEED)

/**
 * Kotest [RandomSource] backed by [TEST_RANDOM] and [TEST_RANDOM_SEED].
 *
 * @see TEST_RANDOM
 * @see TEST_RANDOM_SEED
 */
public val TEST_RANDOM_SOURCE: RandomSource = RandomSource(TEST_RANDOM, TEST_RANDOM_SEED)
