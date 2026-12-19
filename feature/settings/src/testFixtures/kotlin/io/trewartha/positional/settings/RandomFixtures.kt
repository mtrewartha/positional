package io.trewartha.positional.settings

import io.kotest.property.Arb
import io.kotest.property.arbitrary.bind
import io.kotest.property.arbitrary.enum
import io.kotest.property.arbitrary.next
import io.trewartha.positional.core.measurement.Units
import io.trewartha.positional.core.test.TEST_RANDOM_SOURCE

/**
 * Returns an [Arb] of settings, each with any of its values.
 */
public fun Arb.Companion.settings(): Arb<Settings> =
    Arb.bind(
        Arb.enum<CompassMode>(),
        Arb.enum<CompassNorthVibration>(),
        Arb.enum<CoordinatesFormat>(),
        Arb.enum<LocationAccuracyVisibility>(),
        Arb.enum<Theme>(),
        Arb.enum<Units>(),
        ::Settings,
    )

/**
 * Returns random settings.
 */
public fun randomSettings(): Settings = Arb.settings().next(TEST_RANDOM_SOURCE)
