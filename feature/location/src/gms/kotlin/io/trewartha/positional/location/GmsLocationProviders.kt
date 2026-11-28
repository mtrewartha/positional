package io.trewartha.positional.location

import android.app.Application
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Provides
import io.trewartha.positional.AppScope

/**
 * Provides Google Play services location dependencies to [AppScope].
 */
@ContributesTo(AppScope::class)
public interface GmsLocationProviders {

    /**
     * Returns a [FusedLocationProviderClient] for [application].
     */
    @Provides
    public fun fusedLocationProviderClient(application: Application): FusedLocationProviderClient =
        LocationServices.getFusedLocationProviderClient(application)
}
