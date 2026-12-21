package io.trewartha.positional.location.ui.format

import java.math.RoundingMode

internal const val MINUTES_PER_DEGREE = 60
internal const val SECONDS_PER_MINUTE = 60

internal fun Double.toFloatRoundedToFiveDecimalPlaces(): Float =
    toBigDecimal().setScale(DECIMAL_PLACES, RoundingMode.HALF_EVEN).toFloat()

private const val DECIMAL_PLACES = 5
