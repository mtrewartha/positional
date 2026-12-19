package io.trewartha.positional.settings

import io.kotest.property.Arb
import io.kotest.property.arbitrary.bind
import io.kotest.property.arbitrary.enum
import io.trewartha.positional.core.measurement.Units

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
