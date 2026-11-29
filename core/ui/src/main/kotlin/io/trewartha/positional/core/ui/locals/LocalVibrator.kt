package io.trewartha.positional.core.ui.locals

import android.os.Vibrator
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.staticCompositionLocalOf

/**
 * [Vibrator] that composables vibrate the device with, or `null` for no vibration. It has no
 * default, so reading it outside a provider throws [IllegalStateException].
 */
public val LocalVibrator: ProvidableCompositionLocal<Vibrator?> =
    staticCompositionLocalOf { error("No vibrator has been specified") }
