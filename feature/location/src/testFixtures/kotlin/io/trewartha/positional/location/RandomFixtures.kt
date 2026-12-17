package io.trewartha.positional.location

import io.kotest.property.Arb
import io.kotest.property.arbitrary.bind
import io.kotest.property.arbitrary.kotlinInstant
import io.kotest.property.arbitrary.orNull
import io.trewartha.positional.core.measurement.angle
import io.trewartha.positional.core.measurement.coordinates
import io.trewartha.positional.core.measurement.distance
import io.trewartha.positional.core.measurement.randomAngle
import io.trewartha.positional.core.measurement.randomCoordinates
import io.trewartha.positional.core.measurement.randomDistance
import io.trewartha.positional.core.measurement.randomSpeed
import io.trewartha.positional.core.measurement.speed
import io.trewartha.positional.core.test.orNull
import io.trewartha.positional.core.test.randomInstant

/**
 * Returns an [Arb] of locations with any timestamp and coordinates of any type.
 *
 * Each other property is independently either `null` or any value. Distances may be negative.
 */
public fun Arb.Companion.location(): Arb<Location> =
    Arb.bind(
        Arb.kotlinInstant(),
        Arb.coordinates(),
        Arb.distance().orNull(),
        Arb.angle().orNull(),
        Arb.angle().orNull(),
        Arb.distance().orNull(),
        Arb.distance().orNull(),
        Arb.angle().orNull(),
        Arb.speed().orNull(),
        Arb.speed().orNull(),
        ::Location,
    )

/**
 * Returns a random location with a timestamp at or after the Unix epoch and random coordinates.
 *
 * Each other property is independently either random or null. Random distances may be negative.
 */
public fun randomLocation(): Location =
    Location(
        timestamp = randomInstant(),
        coordinates = randomCoordinates(),
        horizontalAccuracy = randomDistance().orNull(),
        bearing = randomAngle().orNull(),
        bearingAccuracy = randomAngle().orNull(),
        altitude = randomDistance().orNull(),
        altitudeAccuracy = randomDistance().orNull(),
        magneticDeclination = randomAngle().orNull(),
        speed = randomSpeed().orNull(),
        speedAccuracy = randomSpeed().orNull(),
    )
