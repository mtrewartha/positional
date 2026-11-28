package io.trewartha.positional.location

import kotlinx.coroutines.flow.Flow

/**
 * Source of the device's location.
 */
public interface Locator {

    /**
     * Emits the device's latest [Location] each time it changes.
     */
    public val location: Flow<Location>
}
