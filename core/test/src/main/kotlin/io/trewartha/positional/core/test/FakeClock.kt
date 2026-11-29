package io.trewartha.positional.core.test

import kotlin.time.Clock
import kotlin.time.Instant

/**
 * [Clock] that always reports the instant it was last given.
 *
 * The initial instant is [now]. Calling [Clock.now] throws [IllegalStateException] while no instant
 * has been provided.
 */
public class FakeClock(
    private var now: Instant? = null
) : Clock {

    override fun now(): Instant = checkNotNull(now) { "Instant was not provided to the fake" }

    /**
     * Sets [now] as the instant that this clock reports from this call on.
     */
    public fun setNow(now: Instant) {
        this.now = now
    }
}
