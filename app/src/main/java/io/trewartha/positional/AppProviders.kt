package io.trewartha.positional

import android.app.Application
import android.content.Context
import android.view.WindowManager
import androidx.core.os.LocaleListCompat
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Provides
import java.util.Locale
import kotlin.time.Clock
import kotlinx.datetime.TimeZone

@ContributesTo(AppScope::class)
internal interface AppProviders {

    @Provides
    fun clock(): Clock = Clock.System

    @Provides
    fun context(application: Application): Context = application

    @Provides
    fun locale(): Locale = checkNotNull(LocaleListCompat.getDefault()[0])

    @Provides
    fun timeZone(): TimeZone = TimeZone.currentSystemDefault()

    @Provides
    fun windowManager(application: Application): WindowManager =
        application.getSystemService(WindowManager::class.java)
}
