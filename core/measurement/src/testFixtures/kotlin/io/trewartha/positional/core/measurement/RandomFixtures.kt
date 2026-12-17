package io.trewartha.positional.core.measurement

import io.kotest.property.Arb
import io.kotest.property.arbitrary.bind
import io.kotest.property.arbitrary.choice
import io.kotest.property.arbitrary.double
import io.kotest.property.arbitrary.enum
import io.kotest.property.arbitrary.filter
import io.kotest.property.arbitrary.int
import io.kotest.property.arbitrary.map
import io.kotest.property.arbitrary.next
import io.kotest.property.arbitrary.numericDouble
import io.kotest.property.arbitrary.of
import io.trewartha.positional.core.test.TEST_RANDOM
import io.trewartha.positional.core.test.TEST_RANDOM_SOURCE

// Speeds from randomSpeed() and Arb.speed() are less than this.
private const val MAX_SPEED_MAGNITUDE = 1000.0

// UTM covers latitudes from 80°S to 84°N.
private const val MIN_UTM_LATITUDE = -80.0
private const val MAX_UTM_LATITUDE = 84.0

// Odd-numbered UTM zones only — MGRS column letters A–H (used in randomGridSquareID) are
// only valid for odd zones; even zones use J–R instead.
private val GZD_ODD_ZONE_NUMBERS = (1..59 step 2).toList()

// MGRS latitude band letters C–X (80°S to 84°N), excluding I and O.
private val GZD_BAND_LETTERS = ('C'..'X').filter { it != 'I' && it != 'O' }

// Column letters A–H are valid for odd-numbered UTM zones (see GZD_ODD_ZONE_NUMBERS).
// Row letters are A–V per the MGRS spec, excluding I and O.
private val MGRS_COLUMN_LETTERS = ('A'..'H').toList()

private val MGRS_ROW_LETTERS = ('A'..'V').filter { it != 'I' && it != 'O' }

/**
 * Returns an [Arb] of angles with a magnitude from 0 up to, but excluding, 360, in any unit.
 */
public fun Arb.Companion.angle(): Arb<Angle> =
    Arb.bind(Arb.numericDouble(0.0, 360.0).filter { it < 360.0 }, Arb.enum<Angle.Unit>(), ::Angle)

/**
 * Returns an [Arb] of coordinates of any [Coordinates] type.
 */
public fun Arb.Companion.coordinates(): Arb<Coordinates> =
    Arb.choice(Arb.geodeticCoordinates(), Arb.mgrsCoordinates(), Arb.utmCoordinates())

/**
 * Returns an [Arb] of distances with any finite magnitude, possibly negative, in any unit.
 */
public fun Arb.Companion.distance(): Arb<Distance> =
    Arb.bind(Arb.numericDouble(), Arb.enum<Distance.Unit>(), ::Distance)

/**
 * Returns an [Arb] of geodetic coordinates with a latitude from -90 to 90 degrees and a longitude
 * from -180 to 180 degrees, inclusive.
 */
public fun Arb.Companion.geodeticCoordinates(): Arb<GeodeticCoordinates> =
    Arb.bind(Arb.latitude(), Arb.longitude(), ::GeodeticCoordinates)

/**
 * Returns an [Arb] of latitudes from -90 to 90 degrees, inclusive.
 */
public fun Arb.Companion.latitude(): Arb<Angle> = Arb.numericDouble(-90.0, 90.0).map { it.degrees }

/**
 * Returns an [Arb] of longitudes from -180 to 180 degrees, inclusive.
 */
public fun Arb.Companion.longitude(): Arb<Angle> = Arb.numericDouble(-180.0, 180.0).map { it.degrees }

/**
 * Returns an [Arb] of valid MGRS coordinates of any position, including polar positions.
 */
public fun Arb.Companion.mgrsCoordinates(): Arb<MgrsCoordinates> =
    Arb.geodeticCoordinates().map { it.asMgrsCoordinates() }

/**
 * Returns an [Arb] of speeds with a magnitude from 0 up to, but excluding, 1,000, in any unit.
 */
public fun Arb.Companion.speed(): Arb<Speed> =
    Arb.bind(
        Arb.numericDouble(0.0, MAX_SPEED_MAGNITUDE).filter { it < MAX_SPEED_MAGNITUDE },
        Arb.enum<Speed.Unit>(),
        ::Speed
    )

/**
 * Returns an [Arb] of valid UTM coordinates of any position with a latitude from 80°S to 84°N,
 * inclusive.
 */
public fun Arb.Companion.utmCoordinates(): Arb<UtmCoordinates> =
    Arb.bind(Arb.numericDouble(MIN_UTM_LATITUDE, MAX_UTM_LATITUDE), Arb.longitude()) { latitude, longitude ->
        requireNotNull(GeodeticCoordinates(latitude.degrees, longitude).asUtmCoordinates())
    }

/**
 * Returns a random angle with a magnitude from the start of [range] up to, but excluding, its end.
 */
public fun randomAngle(range: OpenEndRange<Double> = 0.0.rangeUntil(360.0)): Angle {
    val randomMagnitude =
        Arb.numericDouble(min = range.start, max = range.endExclusive).next(TEST_RANDOM_SOURCE)
    return Angle(
        randomMagnitude,
        randomAngleUnit(),
    )
}

/**
 * Returns a random angle unit.
 */
public fun randomAngleUnit(): Angle.Unit = Arb.enum<Angle.Unit>().next(TEST_RANDOM_SOURCE)

/**
 * Returns random coordinates of a randomly chosen [Coordinates] type.
 */
public fun randomCoordinates(): Coordinates =
    when (val implementationClass = Coordinates::class.sealedSubclasses.random(TEST_RANDOM)) {
        GeodeticCoordinates::class -> randomGeodeticCoordinates()
        MgrsCoordinates::class -> randomMgrsCoordinates()
        UtmCoordinates::class -> randomUtmCoordinates()
        else -> error("Not implemented for ${implementationClass.qualifiedName}")
    }

/**
 * Returns a random distance with any finite magnitude, possibly negative, in a random unit.
 */
public fun randomDistance(): Distance {
    val randomMagnitude = Arb.numericDouble().next(TEST_RANDOM_SOURCE)
    return Distance(randomMagnitude, randomDistanceUnit())
}

/**
 * Returns a random distance unit.
 */
public fun randomDistanceUnit(): Distance.Unit = Arb.enum<Distance.Unit>().next(TEST_RANDOM_SOURCE)

/**
 * Returns random geodetic coordinates with a latitude from -90 to 90 degrees and a longitude from
 * -180 to 180 degrees, inclusive.
 */
public fun randomGeodeticCoordinates(): GeodeticCoordinates =
    GeodeticCoordinates(randomLatitude(), randomLongitude())

/**
 * Returns a random hemisphere.
 */
public fun randomHemisphere(): Hemisphere = Arb.enum<Hemisphere>().next(TEST_RANDOM_SOURCE)

/**
 * Returns a random latitude from -90 to 90 degrees, inclusive.
 */
public fun randomLatitude(): Angle = Arb.latitude().generate(TEST_RANDOM_SOURCE).first().value

/**
 * Returns a random longitude from -180 to 180 degrees, inclusive.
 */
public fun randomLongitude(): Angle = Arb.longitude().generate(TEST_RANDOM_SOURCE).first().value

/**
 * Returns valid MGRS coordinates of a random position, including polar positions.
 */
public fun randomMgrsCoordinates(): MgrsCoordinates =
    // MGRS parts are interdependent (e.g. the grid square's row letter must fit the zone's latitude
    // band), so assembling one from independently random parts often yields invalid coordinates.
    randomGeodeticCoordinates().asMgrsCoordinates()

/**
 * Returns a random MGRS easting from 0 to 99,999 meters, inclusive.
 */
public fun randomMgrsEasting(): Distance = randomDouble(0.0, 99999.0).meters

/**
 * Returns a random 100 km grid square ID: a column letter from A to H followed by a row letter
 * from A to V, excluding I and O.
 *
 * The ID isn't necessarily valid for any particular grid zone designator.
 */
public fun randomMgrsGridSquareID(): String {
    val randomColumn = Arb.of(MGRS_COLUMN_LETTERS).next(TEST_RANDOM_SOURCE)
    val randomRow = Arb.of(MGRS_ROW_LETTERS).next(TEST_RANDOM_SOURCE)
    return "$randomColumn$randomRow"
}

/**
 * Returns a random grid zone designator: an odd UTM zone from 1 to 59 followed by a latitude band
 * letter from C to X, excluding I and O.
 */
public fun randomMgrsGridZoneDesignator(): String {
    val randomZone = Arb.of(GZD_ODD_ZONE_NUMBERS).next(TEST_RANDOM_SOURCE)
    val randomBand = Arb.of(GZD_BAND_LETTERS).next(TEST_RANDOM_SOURCE)
    return "$randomZone$randomBand"
}

/**
 * Returns a random MGRS northing from 0 to 99,999 meters, inclusive.
 */
public fun randomMgrsNorthing(): Distance = randomDouble(0.0, 99999.0).meters

/**
 * Returns a random speed with a magnitude from 0 up to, but excluding, 1,000, in a random unit.
 */
public fun randomSpeed(): Speed {
    val randomMagnitude = Arb.double(0.0..MAX_SPEED_MAGNITUDE).next(TEST_RANDOM_SOURCE)
    return Speed(randomMagnitude, randomSpeedUnit())
}

/**
 * Returns a random speed unit.
 */
public fun randomSpeedUnit(): Speed.Unit = Arb.enum<Speed.Unit>().next(TEST_RANDOM_SOURCE)

/**
 * Returns a random system of units.
 */
public fun randomUnits(): Units = Arb.enum<Units>().next(TEST_RANDOM_SOURCE)

/**
 * Returns valid UTM coordinates of a random position with a latitude from 80°S to 84°N,
 * inclusive.
 */
public fun randomUtmCoordinates(): UtmCoordinates {
    val latitude = randomDouble(MIN_UTM_LATITUDE, MAX_UTM_LATITUDE).degrees
    val longitude = randomLongitude()
    return requireNotNull(GeodeticCoordinates(latitude, longitude).asUtmCoordinates())
}

/**
 * Returns a random UTM easting from 100,000 to 899,999 meters, inclusive.
 */
public fun randomUtmEasting(): Distance = randomDouble(100000.0, 899999.0).meters

/**
 * Returns a random UTM northing from 0 to 9,999,999 meters, inclusive.
 */
public fun randomUtmNorthing(): Distance = randomDouble(0.0, 9999999.0).meters

/**
 * Returns a random UTM zone from 1 to 60.
 */
public fun randomUtmZone(): Int = Arb.int(1..60).next(TEST_RANDOM_SOURCE)

// Arb.next() never returns an Arb's edge cases, and its random samples leave out the upper bound.
// generate() mixes the edge cases, which include both bounds, in with the random samples.
private fun randomDouble(min: Double, max: Double): Double =
    Arb.numericDouble(min = min, max = max).generate(TEST_RANDOM_SOURCE).first().value
