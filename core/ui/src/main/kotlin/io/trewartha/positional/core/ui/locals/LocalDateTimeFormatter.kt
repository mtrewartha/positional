package io.trewartha.positional.core.ui.locals

import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.staticCompositionLocalOf
import io.trewartha.positional.core.ui.format.DateTimeFormatter
import io.trewartha.positional.core.ui.format.SystemDateTimeFormatter
import java.util.Locale
import kotlin.time.Clock
import kotlinx.datetime.TimeZone

/**
 * [DateTimeFormatter] that composables format dates and times with. It has no default, so reading
 * it without a provided value throws [IllegalStateException].
 */
public val LocalDateTimeFormatter: ProvidableCompositionLocal<DateTimeFormatter> =
    staticCompositionLocalOf { error("No DateTimeFormatter provided") }

/**
 * [DateTimeFormatter] for Compose previews, fixed to the US locale and the America/Chicago time
 * zone.
 */
public val PreviewDateTimeFormatter: DateTimeFormatter =
    SystemDateTimeFormatter(
        clock = Clock.System,
        localeProvider = { Locale.US },
        timeZoneProvider = { TimeZone.of("America/Chicago") },
    )
