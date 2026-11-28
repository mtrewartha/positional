package io.trewartha.positional.compass

import kotlinx.coroutines.flow.Flow

/**
 * Source of the device's heading relative to north.
 */
public interface Compass {

    /**
     * Device's latest [Azimuth], emitted each time it changes.
     */
    public val azimuth: Flow<Azimuth>
}
