package io.trewartha.positional.core.ui

import app.cash.turbine.Event
import app.cash.turbine.test
import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest

class StateTest : DescribeSpec({

    describe("getting data or null") {
        context("when the state is loading") {
            it("returns null") {
                State.Loading.dataOrNull.shouldBeNull()
            }
        }

        context("when the state is a failure") {
            it("returns null") {
                State.Failure(Unit).dataOrNull.shouldBeNull()
            }
        }

        context("when the state is loaded") {
            it("returns the data") {
                val data = "data"
                val state = State.Loaded(data)
                state.dataOrNull.shouldBe(data)
            }

            context("when the data is null") {
                it("returns null") {
                    val state = State.Loaded<String?>(null)
                    state.dataOrNull.shouldBeNull()
                }
            }
        }
    }

    describe("getting the failure cause or null") {
        context("when the state is loading") {
            it("returns null") {
                State.Loading.failureCauseOrNull.shouldBeNull()
            }
        }

        context("when the state is a failure") {
            it("returns the failure cause") {
                val cause = "cause"
                State.Failure(cause).failureCauseOrNull.shouldBe(cause)
            }
        }

        context("when the state is loaded") {
            it("returns null") {
                val data = "data"
                val state = State.Loaded(data)
                state.failureCauseOrNull.shouldBeNull()
            }
        }
    }

    describe("converting a flow of items to states") {
        context("when the upstream emits values") {
            context("when the upstream then throws an exception") {
                it("emits loading, each loaded value, then a failure") {
                    runTest {
                        flow {
                            emit(1)
                            emit(2)
                            error("IM IN UR BASE")
                        }.asStates().test {
                            awaitItem().shouldBe(State.Loading)
                            awaitItem().shouldBe(State.Loaded(1))
                            awaitItem().shouldBe(State.Loaded(2))
                            awaitItem().shouldBe(State.Failure(Unit))
                            cancelAndConsumeRemainingEvents()
                                .filterIsInstance<Event.Item<*>>()
                                .shouldBeEmpty()
                        }
                    }
                }

                it("completes") {
                    runTest {
                        flow {
                            emit(1)
                            emit(2)
                            error("IM IN UR BASE")
                        }.asStates().test {
                            cancelAndConsumeRemainingEvents().last().shouldBe(Event.Complete)
                        }
                    }
                }
            }
        }

        context("when a failure cause transformer is provided") {
            context("when the upstream throws an exception") {
                it("passes the exception to the transformer") {
                    runTest {
                        val runtimeException = RuntimeException("IM IN UR BASE")
                        var transformedException: Exception? = null
                        flow<Int> {
                            throw runtimeException
                        }.asStates { exception ->
                            transformedException = exception
                            -1
                        }.toList()

                        transformedException.shouldBe(runtimeException)
                    }
                }

                it("emits the transformer's result as the failure cause") {
                    runTest {
                        val runtimeException = RuntimeException("IM IN UR BASE")
                        flow<Int> {
                            throw runtimeException
                        }.asStates { -1 }.test {
                            skipItems(1)
                            awaitItem().shouldBe(State.Failure(-1))
                            cancelAndIgnoreRemainingEvents()
                        }
                    }
                }
            }
        }

        context("when the upstream throws a non-Exception Throwable") {
            it("propagates the Throwable without catching it") {
                runTest {
                    val error = Error("IM IN UR SYSTEM")
                    flow<Int> {
                        throw error
                    }.asStates().test {
                        awaitItem() // State.Loading emitted by onStart before upstream throws
                        awaitError().shouldBe(error)
                    }
                }
            }
        }

        context("when the upstream is empty") {
            it("emits only loading") {
                runTest {
                    emptyFlow<Int>().asStates().toList().shouldBe(listOf(State.Loading))
                }
            }
        }
    }
})
