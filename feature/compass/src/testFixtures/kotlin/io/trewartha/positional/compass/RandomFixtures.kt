package io.trewartha.positional.compass

import io.kotest.property.Arb
import io.kotest.property.arbitrary.enum
import io.kotest.property.arbitrary.next
import io.trewartha.positional.core.measurement.randomAngle
import io.trewartha.positional.core.test.TEST_RANDOM_SOURCE
import io.trewartha.positional.core.test.orNull

/**
 * Returns a random azimuth with an angle from 0 up to, but excluding, 360 degrees. Each sensor
 * accuracy is independently either random or null.
 */
public fun randomAzimuth(): Azimuth =
    Azimuth(
        angle = randomAngle(),
        accelerometerAccuracy = randomAzimuthAccuracy().orNull(),
        magnetometerAccuracy = randomAzimuthAccuracy().orNull(),
    )

/**
 * Returns a random azimuth accuracy.
 */
public fun randomAzimuthAccuracy(): Azimuth.Accuracy =
    Arb.enum<Azimuth.Accuracy>().next(TEST_RANDOM_SOURCE)
