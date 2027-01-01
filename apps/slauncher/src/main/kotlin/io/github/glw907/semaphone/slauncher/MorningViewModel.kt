package io.github.glw907.semaphone.slauncher

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.glw907.semaphone.phone.MorningStart
import io.github.glw907.semaphone.phone.Quiet
import io.github.glw907.semaphone.phone.QuietChoice
import io.github.glw907.semaphone.phone.QuietState
import java.time.InstantSource
import java.time.LocalTime
import java.time.ZoneId
import kotlinx.coroutines.flow.SharingStarted.Companion.WhileSubscribed
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MorningViewModel(
    private val morning: MorningStart,
    private val quiet: Quiet,
    private val instants: InstantSource,
    private val zone: () -> ZoneId
) : ViewModel() {
    /** The chosen hour. It is null until it has been read, so the page draws once and whole. */
    val chosen: StateFlow<LocalTime?> =
        morning.hour.stateIn(viewModelScope, WhileSubscribed(5_000), initialValue = null)

    /**
     * Keeps [hour], and moves the end of a Quiet that is on until morning. If the new end has
     * passed, Quiet ends now. It never goes on to the next day. A tap on the hour that is already
     * chosen changes nothing, so it can't move an end that was set in another time zone.
     */
    fun choose(hour: LocalTime) {
        viewModelScope.launch {
            if (hour == morning.hour.first()) return@launch
            morning.choose(hour)
            val on = quiet.state.first() as? QuietState.On ?: return@launch
            if (on.choice != QuietChoice.MORNING) return@launch
            val end = movedQuietEnd(on.until, hour, zone())
            // A Quiet already past its old end is over too, though nothing has ended it yet.
            if (quietIsOver(instants.instant(), minOf(on.until, end))) {
                quiet.turnOff()
            } else {
                quiet.turnOn(QuietChoice.MORNING, end)
            }
        }
    }
}
