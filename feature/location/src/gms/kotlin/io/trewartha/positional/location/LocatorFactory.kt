package io.trewartha.positional.location

import android.content.Context
import android.location.LocationManager
import com.google.android.gms.location.LocationServices

/**
 * Returns a new [Locator] that uses Google Play services, or Android's own location service if Play
 * services rejects the location request, using the application context of [context].
 */
public fun Locator(context: Context): Locator {
    val applicationContext = context.applicationContext
    return GmsLocator(
        LocationServices.getFusedLocationProviderClient(applicationContext),
        AospLocator(applicationContext.getSystemService(LocationManager::class.java)),
    )
}
