package io.trewartha.positional.core.measurement

/**
 * Position on Earth, convertible between coordinate systems.
 */
public sealed interface Coordinates {

    /**
     * Returns these coordinates as [GeodeticCoordinates] for the same position.
     */
    public fun asGeodeticCoordinates(): GeodeticCoordinates

    /**
     * Returns these coordinates as [MgrsCoordinates] for the same position.
     */
    public fun asMgrsCoordinates(): MgrsCoordinates

    /**
     * Returns these coordinates as [UtmCoordinates] for the same position, or `null` if the
     * position is too close to a pole for the UTM system.
     */
    public fun asUtmCoordinates(): UtmCoordinates?
}
