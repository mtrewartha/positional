package io.trewartha.positional.location.ui.locals

import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.staticCompositionLocalOf
import io.trewartha.positional.location.ui.format.CoordinatesFormatter

/**
 * [CoordinatesFormatter] that composables format coordinates with. It has no default, so reading
 * it without a provided value throws [IllegalStateException].
 */
public val LocalCoordinatesFormatter: ProvidableCompositionLocal<CoordinatesFormatter> =
    staticCompositionLocalOf { error("No coordinates formatter has been specified") }
