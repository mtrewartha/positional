package io.trewartha.positional.location

import io.trewartha.positional.core.measurement.GeodeticCoordinates
import io.trewartha.positional.core.measurement.degrees
import io.trewartha.positional.core.measurement.meters
import kotlin.time.Clock
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.distinctUntilChanged

/**
 * [Locator] whose location tests set with [setLocation].
 */
public class TestLocator : Locator {

    override val location: Flow<Location>
        get() = _location.distinctUntilChanged()

    private val _location = MutableSharedFlow<Location>(replay = 1)

    /**
     * Makes [location][Locator.location] emit the given [location], unless it equals the latest
     * one. The default [location] is at 0° latitude, 0° longitude, and 0 m altitude, at the current
     * time.
     */
    public suspend fun setLocation(location: Location = getTestLocation()) {
        _location.emit(location)
    }

    private fun getTestLocation(): Location =
        Location(
            timestamp = Clock.System.now(),
            coordinates = GeodeticCoordinates(latitude = 0.degrees, longitude = 0.degrees),
            altitude = 0.meters,
            magneticDeclination = null
        )
}
