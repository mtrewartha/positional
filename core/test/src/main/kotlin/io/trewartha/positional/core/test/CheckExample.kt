package io.trewartha.positional.core.test

import io.kotest.common.ExperimentalKotest
import io.kotest.property.Arb
import io.kotest.property.PropTestConfig
import io.kotest.property.PropertyContext
import io.kotest.property.arbitrary.constant
import io.kotest.property.checkAll

/**
 * Runs [test] once as a property test.
 *
 * Values drawn with `bind()` are seeded, listed with the seed on failure, and replayed from a saved
 * failing seed. Pin a seed with `PropTestConfig(seed = …)`.
 */
@OptIn(ExperimentalKotest::class)
public suspend fun checkExample(
    config: PropTestConfig = PropTestConfig(),
    test: suspend PropertyContext.() -> Unit,
) {
    checkAll(1, config, Arb.constant(Unit)) { test() }
}
