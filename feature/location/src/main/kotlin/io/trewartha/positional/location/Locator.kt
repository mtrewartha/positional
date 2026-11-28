package io.trewartha.positional.location

import kotlinx.coroutines.flow.Flow

/**
 * Source of the device's location.
 */
public interface Locator {

    /**
     * Device's latest [Location], emitted each time it changes.
     */
    public val location: Flow<Location>
}
