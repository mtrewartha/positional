package io.trewartha.positional.core.measurement

import io.kotest.property.Arb
import io.kotest.property.arbitrary.numericDouble
import kotlin.math.abs

private const val MAX_ROUND_TRIP_MAGNITUDE = 1e100
private const val ROUND_TRIP_RELATIVE_TOLERANCE = 1e-4
private const val ROUND_TRIP_MIN_ABSOLUTE_TOLERANCE = 1e-290

internal fun Arb.Companion.roundTripMagnitude(): Arb<Double> =
    numericDouble(min = -MAX_ROUND_TRIP_MAGNITUDE, max = MAX_ROUND_TRIP_MAGNITUDE)

internal fun roundTripTolerance(magnitude: Double): Double =
    maxOf(abs(magnitude) * ROUND_TRIP_RELATIVE_TOLERANCE, ROUND_TRIP_MIN_ABSOLUTE_TOLERANCE)
