package io.trewartha.positional.location

import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn
import io.trewartha.positional.AppScope

/**
 * Provides the [Locator] that works without Google Play services to [AppScope].
 */
@ContributesTo(AppScope::class)
public interface AospLocatorBinding {

    /**
     * Returns [aospLocator] as the [Locator] shared by everything in [AppScope].
     */
    @Provides
    @SingleIn(AppScope::class)
    public fun locator(aospLocator: AospLocator): Locator = aospLocator
}
