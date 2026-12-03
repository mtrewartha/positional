package io.trewartha.positional.core.ui.flow

import app.cash.turbine.test
import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.collections.shouldBeIn
import io.kotest.matchers.shouldBe
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingCommand
import kotlinx.coroutines.flow.SharingStarted

class SharingStartedExtensionsTest : DescribeSpec({

    describe("sharing for a view model") {
        context("when the first subscriber arrives") {
            it("starts sharing") {
                val subscriptionCount = MutableStateFlow(0)
                SharingStarted.ForViewModel.command(subscriptionCount).test {
                    subscriptionCount.value = 1

                    awaitItem().shouldBe(SharingCommand.START)
                }
            }
        }

        context("when the last subscriber leaves") {
            context("when the stop timeout hasn't elapsed") {
                it("keeps sharing") {
                    val subscriptionCount = MutableStateFlow(1)
                    SharingStarted.ForViewModel.command(subscriptionCount).test {
                        skipItems(1)

                        subscriptionCount.value = 0
                        delay(4_999.milliseconds)

                        expectNoEvents()
                        cancelAndIgnoreRemainingEvents()
                    }
                }
            }

            context("when the stop timeout has elapsed") {
                it("stops sharing") {
                    val subscriptionCount = MutableStateFlow(1)
                    SharingStarted.ForViewModel.command(subscriptionCount).test {
                        skipItems(1)

                        subscriptionCount.value = 0
                        delay(5_000.milliseconds)

                        expectMostRecentItem().shouldBeIn(
                            SharingCommand.STOP,
                            SharingCommand.STOP_AND_RESET_REPLAY_CACHE,
                        )
                    }
                }

                it("clears the replay cache") {
                    val subscriptionCount = MutableStateFlow(1)
                    SharingStarted.ForViewModel.command(subscriptionCount).test {
                        skipItems(1)

                        subscriptionCount.value = 0
                        delay(5_000.milliseconds)

                        expectMostRecentItem()
                            .shouldBe(SharingCommand.STOP_AND_RESET_REPLAY_CACHE)
                    }
                }
            }

            context("when a subscriber returns before the stop timeout elapses") {
                it("never stops sharing") {
                    val subscriptionCount = MutableStateFlow(1)
                    SharingStarted.ForViewModel.command(subscriptionCount).test {
                        skipItems(1)

                        subscriptionCount.value = 0
                        delay(4_999.milliseconds)
                        subscriptionCount.value = 1
                        delay(10_000.milliseconds)

                        expectNoEvents()
                        cancelAndIgnoreRemainingEvents()
                    }
                }
            }
        }
    }
})
