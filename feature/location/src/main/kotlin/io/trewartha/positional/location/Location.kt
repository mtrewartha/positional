package io.trewartha.positional.location

import io.trewartha.positional.core.measurement.Angle
import io.trewartha.positional.core.measurement.Coordinates
import io.trewartha.positional.core.measurement.Distance
import io.trewartha.positional.core.measurement.Speed
import kotlin.time.Instant

/**
 * Device's position on Earth at an instant, with its accuracies and movement.
 *
 * @property timestamp Instant at which the location was determined.
 * @property coordinates Position on Earth.
 * @property horizontalAccuracy Horizontal accuracy of [coordinates], or `null` if unknown.
 * @property bearing Direction of movement, or `null` if unknown.
 * @property bearingAccuracy Accuracy of [bearing], or `null` if unknown.
 * @property altitude Altitude above the WGS84 ellipsoid, or `null` if unknown.
 * @property altitudeAccuracy Accuracy of [altitude], or `null` if unknown.
 * @property magneticDeclination Angle between true north and magnetic north at [coordinates], or
 * `null` if unknown.
 * @property speed Speed of movement, or `null` if unknown.
 * @property speedAccuracy Accuracy of [speed], or `null` if unknown.
 */
public data class Location(
    val timestamp: Instant,
    val coordinates: Coordinates,
    val horizontalAccuracy: Distance? = null,
    val bearing: Angle? = null,
    val bearingAccuracy: Angle? = null,
    val altitude: Distance? = null,
    val altitudeAccuracy: Distance? = null,
    val magneticDeclination: Angle? = null,
    val speed: Speed? = null,
    val speedAccuracy: Speed? = null
)
