package io.trewartha.positional.core.measurement

/**
 * Half of Earth north or south of the equator.
 */
public enum class Hemisphere {

    /**
     * Northern hemisphere, north of the equator.
     */
    NORTH,

    /**
     * Southern hemisphere, south of the equator.
     */
    SOUTH;

    override fun toString(): String = when (this) {
        NORTH -> "N"
        SOUTH -> "S"
    }
}
