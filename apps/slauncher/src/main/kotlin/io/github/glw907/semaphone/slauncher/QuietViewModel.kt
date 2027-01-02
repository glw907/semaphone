package io.github.glw907.semaphone.slauncher

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.glw907.semaphone.phone.Clock
import io.github.glw907.semaphone.phone.MorningStart
import io.github.glw907.semaphone.phone.Quiet
import io.github.glw907.semaphone.phone.QuietChoice
import io.github.glw907.semaphone.phone.QuietState
import java.time.InstantSource
import java.time.ZoneId
import kotlinx.coroutines.flow.SharingStarted.Companion.WhileSubscribed
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** What Quiet's page shows. [on] is null while "Off" is the chosen line. */
data class QuietScreenState(val on: ChosenQuiet?, val morningStarts: String)

/** The chosen line while Quiet is on, and when it [ends], such as `Ends at 7:00 AM`. */
data class ChosenQuiet(val choice: QuietChoice, val ends: String)

class QuietViewModel(
    clock: Clock,
    private val morning: MorningStart,
    private val quiet: Quiet,
    private val instants: InstantSource,
    private val zone: () -> ZoneId
) : ViewModel() {
    /**
     * It is null until Quiet and the hour have been read, so that the page draws once and
     * whole. The clock is here because it also reports a new time zone, which changes how the
     * end reads.
     */
    val state: StateFlow<QuietScreenState?> =
        combine(clock.now, morning.hour, quiet.state) { _, morning, quiet ->
            QuietScreenState(chosen(quiet), morningStarts = fullTimeText(morning))
        }.stateIn(viewModelScope, WhileSubscribed(5_000), initialValue = null)

    /**
     * Turns Quiet on for [choice], or off when it is null. A tap on the line that is already
     * chosen changes nothing, so a second tap can't move the end. Quiet is read afresh for each
     * tap, because [state] follows a change a moment late and a quick second tap would be lost.
     */
    fun choose(choice: QuietChoice?) {
        viewModelScope.launch {
            val on = quiet.state.first() as? QuietState.On
            val now = instants.instant().atZone(zone())
            when (choice) {
                on?.choice -> Unit
                null -> quiet.turnOff()
                else -> quiet.turnOn(choice, quietEnd(now, choice, morning.hour.first()))
            }
        }
    }

    /**
     * Ends a Quiet that is past its time, or sets its lost alarm again. Call it each time the page
     * shows, because the pull-down switch can open this page before the first screen has shown.
     */
    fun onShown() {
        viewModelScope.launch { checkQuiet(quiet, instants) }
    }

    private fun chosen(quiet: QuietState): ChosenQuiet? = when (quiet) {
        QuietState.Off -> null

        is QuietState.On -> {
            val end = quiet.until.atZone(zone()).toLocalTime()
            ChosenQuiet(quiet.choice, "Ends at ${fullTimeText(end)}")
        }
    }
}
