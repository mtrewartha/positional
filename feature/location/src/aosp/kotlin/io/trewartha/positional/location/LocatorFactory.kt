package io.trewartha.positional.location

import android.content.Context
import android.location.LocationManager

/**
 * Returns a new [Locator] that works without Google Play services, using the application context of
 * [context].
 */
public fun Locator(context: Context): Locator =
    AospLocator(context.applicationContext.getSystemService(LocationManager::class.java))
