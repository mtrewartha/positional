package io.trewartha.positional.sun.ui

import kotlinx.datetime.LocalDate

/**
 * Action the user takes on the sun screen.
 */
internal sealed interface SunAction {

    /**
     * Selects [date].
     */
    data class SelectDate(val date: LocalDate) : SunAction

    /**
     * Selects the day before the selected date.
     */
    data object SelectPreviousDay : SunAction

    /**
     * Selects the day after the selected date.
     */
    data object SelectNextDay : SunAction

    /**
     * Selects today's date.
     */
    data object SelectToday : SunAction
}
