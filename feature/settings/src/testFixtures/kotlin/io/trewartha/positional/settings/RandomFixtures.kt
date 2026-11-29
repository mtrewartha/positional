package io.trewartha.positional.settings

import io.kotest.property.Arb
import io.kotest.property.arbitrary.enum
import io.kotest.property.arbitrary.next
import io.trewartha.positional.core.measurement.Units
import io.trewartha.positional.core.test.TEST_RANDOM_SOURCE

/**
 * Returns a random compass mode.
 */
public fun randomCompassMode(): CompassMode =
    Arb.enum<CompassMode>().next(TEST_RANDOM_SOURCE)

/**
 * Returns a random compass north vibration setting.
 */
public fun randomCompassNorthVibration(): CompassNorthVibration =
    Arb.enum<CompassNorthVibration>().next(TEST_RANDOM_SOURCE)

/**
 * Returns a random coordinates format.
 */
public fun randomCoordinatesFormat(): CoordinatesFormat =
    Arb.enum<CoordinatesFormat>().next(TEST_RANDOM_SOURCE)

/**
 * Returns a random location accuracy visibility.
 */
public fun randomLocationAccuracyVisibility(): LocationAccuracyVisibility =
    Arb.enum<LocationAccuracyVisibility>().next(TEST_RANDOM_SOURCE)

/**
 * Returns a random theme.
 */
public fun randomTheme(): Theme =
    Arb.enum<Theme>().next(TEST_RANDOM_SOURCE)

/**
 * Returns a random system of units.
 */
public fun randomUnits(): Units =
    Arb.enum<Units>().next(TEST_RANDOM_SOURCE)
