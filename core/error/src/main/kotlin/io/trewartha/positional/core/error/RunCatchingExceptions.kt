package io.trewartha.positional.core.error

import kotlin.coroutines.cancellation.CancellationException

/**
 * Runs [block] and returns its value as a successful [Result], or the [Exception] it throws as a
 * failed [Result].
 *
 * A [CancellationException] from [block] is rethrown, so coroutine cancellation still propagates.
 * A [Throwable] that isn't an [Exception] is also rethrown.
 *
 * @throws CancellationException If [block] throws one.
 * @throws Throwable If [block] throws a [Throwable] that isn't an [Exception].
 */
@BoundaryErrorHandling
public inline fun <R> runCatchingExceptions(block: () -> R): Result<R> {
    return try {
        Result.success(block())
    } catch (cancellationException: CancellationException) {
        // Don't interfere with coroutine cancellation
        throw cancellationException
    } catch (@Suppress("TooGenericExceptionCaught") exception: Exception) {
        Result.failure(exception)
    }
}

// Coverage tools can't measure tests that call an inline function directly, so tests go through this
// wrapper. See https://github.com/jacoco/jacoco/issues/1921.
@BoundaryErrorHandling
internal fun <R> runCatchingExceptionsTest(block: () -> R): Result<R> = runCatchingExceptions(block)
