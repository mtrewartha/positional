package io.trewartha.positional.sun.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import io.trewartha.positional.AppScope
import io.trewartha.positional.core.measurement.Coordinates
import io.trewartha.positional.core.ui.State
import io.trewartha.positional.core.ui.flow.ForViewModel
import io.trewartha.positional.location.Locator
import io.trewartha.positional.sun.SolarTimesRepository
import kotlin.time.Clock
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.shareIn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime

@ContributesIntoMap(AppScope::class)
@ViewModelKey
@Inject
internal class SunViewModel(
    private val clock: Clock,
    locator: Locator,
    solarTimesRepository: SolarTimesRepository,
    private val timeZoneProvider: () -> TimeZone,
) : ViewModel() {

    private val coordinates: Flow<Coordinates> =
        locator.location.map { it.coordinates }
            .shareIn(viewModelScope, SharingStarted.ForViewModel, replay = 1)

    private val today: LocalDate
        get() = clock.now().toLocalDateTime(timeZoneProvider()).date

    private val todaysDate: StateFlow<LocalDate> =
        flow {
            while (viewModelScope.isActive) {
                emit(today)
                delay(1.seconds)
            }
        }.distinctUntilChanged().stateIn(viewModelScope, SharingStarted.ForViewModel, today)

    private val selectedDate = MutableStateFlow(todaysDate.value)

    public val state: StateFlow<SunState> =
        combine(todaysDate, selectedDate, coordinates) { todaysDate, selectedDate, coordinates ->
            val timeZone = timeZoneProvider()
            with(solarTimesRepository) {
                SunState(
                    todaysDate = todaysDate,
                    selectedDate = selectedDate,
                    astronomicalDawn =
                        State.Loaded(getAstronomicalDawn(coordinates, selectedDate, timeZone)),
                    nauticalDawn = State.Loaded(getNauticalDawn(coordinates, selectedDate, timeZone)),
                    civilDawn = State.Loaded(getCivilDawn(coordinates, selectedDate, timeZone)),
                    sunrise = State.Loaded(getSunrise(coordinates, selectedDate, timeZone)),
                    sunset = State.Loaded(getSunset(coordinates, selectedDate, timeZone)),
                    civilDusk = State.Loaded(getCivilDusk(coordinates, selectedDate, timeZone)),
                    nauticalDusk = State.Loaded(getNauticalDusk(coordinates, selectedDate, timeZone)),
                    astronomicalDusk =
                        State.Loaded(getAstronomicalDusk(coordinates, selectedDate, timeZone))
                )
            }
        }.stateIn(
            viewModelScope,
            SharingStarted.ForViewModel,
            initialValue = SunState(
                todaysDate = todaysDate.value,
                selectedDate = selectedDate.value,
                astronomicalDawn = State.Loading,
                nauticalDawn = State.Loading,
                civilDawn = State.Loading,
                sunrise = State.Loading,
                sunset = State.Loading,
                civilDusk = State.Loading,
                nauticalDusk = State.Loading,
                astronomicalDusk = State.Loading
            )
        )

    public fun onAction(action: SunAction) {
        when (action) {
            is SunAction.SelectDate -> selectedDate.update { action.date }
            SunAction.SelectPreviousDay -> selectedDate.update { it - DatePeriod(days = 1) }
            SunAction.SelectNextDay -> selectedDate.update { it + DatePeriod(days = 1) }
            SunAction.SelectToday -> selectedDate.update { today }
        }
    }
}
