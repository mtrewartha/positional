package io.trewartha.positional.core.ui

import androidx.compose.runtime.Immutable
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart

/**
 * Loading, failure, or loaded state of data.
 *
 * @param D Type of the data once loaded.
 * @param C Type of the cause of a failure.
 */
@Immutable
public sealed interface State<out D, out C> {

    /**
     * Data is still loading.
     */
    @Immutable
    public data object Loading : State<Nothing, Nothing>

    /**
     * Data failed to load.
     *
     * @param C Type of [cause].
     *
     * @property cause Cause of the failure.
     */
    @Immutable
    public data class Failure<out C>(val cause: C) : State<Nothing, C>

    /**
     * Data loaded successfully.
     *
     * @param D Type of [data].
     *
     * @property data Loaded data.
     */
    @Immutable
    public data class Loaded<out D>(val data: D) : State<D, Nothing>

    /**
     * Data if this is [Loaded], otherwise `null`.
     *
     * When [D] is nullable, `null` doesn't distinguish data that hasn't loaded from loaded data
     * that is `null`.
     */
    public val dataOrNull: D?
        get() = (this as? Loaded)?.data

    /**
     * Cause of the failure if this is [Failure], otherwise `null`.
     */
    public val failureCauseOrNull: C?
        get() = (this as? Failure)?.cause
}

/**
 * Wraps this flow's values and exceptions in [State]s, with every failure's cause as [Unit].
 *
 * Behaves like the [asStates] overload that takes a transform, with the details of each exception
 * discarded.
 */
public fun <T> Flow<T>.asStates(): Flow<State<T, Unit>> = asStates { }

/**
 * Wraps this flow's values and exceptions in [State]s.
 *
 * The returned flow first emits [State.Loading], then a [State.Loaded] for each value. If this flow
 * throws an [Exception], it then emits a [State.Failure] whose cause is [transform] applied to that
 * exception, and completes. A [Throwable] that isn't an [Exception] is rethrown.
 *
 * @param T Type of this flow's values.
 * @param C Type of the cause of a failure.
 */
public fun <T, C> Flow<T>.asStates(transform: (Exception) -> C): Flow<State<T, C>> =
    this.map<T, State<T, C>> {
        State.Loaded(it)
    }.onStart {
        emit(State.Loading)
    }.catch { throwable ->
        if (throwable is Exception) {
            emit(State.Failure(transform(throwable)))
        } else {
            throw throwable
        }
    }
