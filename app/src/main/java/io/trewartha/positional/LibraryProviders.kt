package io.trewartha.positional

import android.content.Context
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn
import io.trewartha.positional.compass.Compass
import io.trewartha.positional.core.ui.format.DateTimeFormatter
import io.trewartha.positional.location.Locator
import io.trewartha.positional.settings.SettingsRepository
import io.trewartha.positional.sun.SolarTimesRepository
import java.util.Locale
import kotlin.time.Clock
import kotlinx.datetime.TimeZone

@ContributesTo(AppScope::class)
internal interface LibraryProviders {

    @Provides
    fun compass(context: Context): Compass? =
        try {
            Compass(context)
        } catch (_: IllegalStateException) {
            null
        }

    @Provides
    fun dateTimeFormatter(
        clock: Clock,
        localeProvider: () -> Locale,
        timeZoneProvider: () -> TimeZone,
    ): DateTimeFormatter = DateTimeFormatter(clock, localeProvider, timeZoneProvider)

    @Provides
    @SingleIn(AppScope::class)
    fun locator(context: Context): Locator = Locator(context)

    @Provides
    @SingleIn(AppScope::class)
    fun settingsRepository(context: Context): SettingsRepository = SettingsRepository(context)

    @Provides
    fun solarTimesRepository(): SolarTimesRepository = SolarTimesRepository()
}
