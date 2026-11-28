package io.trewartha.positional.sun.ui

import androidx.compose.runtime.Immutable
import io.trewartha.positional.core.ui.State
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime

/**
 * Solar times for [selectedDate].
 *
 * Each time is [State.Loading] until it is calculated, then [State.Loaded] with the time, or with
 * `null` if there is no such time on [selectedDate].
 *
 * @property todaysDate Current date.
 * @property selectedDate Date the solar times are for.
 * @property astronomicalDawn Start of astronomical twilight before sunrise.
 * @property nauticalDawn Start of nautical twilight before sunrise.
 * @property civilDawn Start of civil twilight before sunrise.
 * @property sunrise Time the sun rises.
 * @property sunset Time the sun sets.
 * @property civilDusk End of civil twilight after sunset.
 * @property nauticalDusk End of nautical twilight after sunset.
 * @property astronomicalDusk End of astronomical twilight after sunset.
 */
@Immutable
public data class SunState(
    val todaysDate: LocalDate,
    val selectedDate: LocalDate,
    val astronomicalDawn: State<LocalTime?, Nothing>,
    val nauticalDawn: State<LocalTime?, Nothing>,
    val civilDawn: State<LocalTime?, Nothing>,
    val sunrise: State<LocalTime?, Nothing>,
    val sunset: State<LocalTime?, Nothing>,
    val civilDusk: State<LocalTime?, Nothing>,
    val nauticalDusk: State<LocalTime?, Nothing>,
    val astronomicalDusk: State<LocalTime?, Nothing>
)
