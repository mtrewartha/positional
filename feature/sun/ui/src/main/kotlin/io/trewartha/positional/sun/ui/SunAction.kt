package io.trewartha.positional.sun.ui

import kotlinx.datetime.LocalDate

internal sealed interface SunAction {
    data class SelectDate(val date: LocalDate) : SunAction
    data object SelectPreviousDay : SunAction
    data object SelectNextDay : SunAction
    data object SelectToday : SunAction
}
