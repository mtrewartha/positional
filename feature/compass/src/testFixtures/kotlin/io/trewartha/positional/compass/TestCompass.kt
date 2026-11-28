package io.trewartha.positional.compass

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.distinctUntilChanged

/**
 * [Compass] whose azimuth tests set with [setAzimuth].
 */
public class TestCompass : Compass {

    override val azimuth: Flow<Azimuth>
        get() = _azimuth.distinctUntilChanged()

    private val _azimuth = MutableSharedFlow<Azimuth>(replay = 1)

    /**
     * Makes [azimuth][Compass.azimuth] emit the given [azimuth], unless it equals the latest one.
     */
    public suspend fun setAzimuth(azimuth: Azimuth) {
        _azimuth.emit(azimuth)
    }
}
