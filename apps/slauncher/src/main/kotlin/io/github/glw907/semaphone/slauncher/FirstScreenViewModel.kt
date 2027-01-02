package io.github.glw907.semaphone.slauncher

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.glw907.semaphone.design.first.AppName
import io.github.glw907.semaphone.design.first.Battery as BatteryLook
import io.github.glw907.semaphone.design.first.FirstLook
import io.github.glw907.semaphone.design.first.SmallLine
import io.github.glw907.semaphone.phone.Battery
import io.github.glw907.semaphone.phone.Clock
import io.github.glw907.semaphone.phone.MissedMarks
import io.github.glw907.semaphone.phone.Quiet
import io.github.glw907.semaphone.phone.QuietState
import java.time.InstantSource
import java.time.ZoneId
import kotlinx.coroutines.flow.SharingStarted.Companion.WhileSubscribed
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FirstScreenViewModel(
    clock: Clock,
    battery: Battery,
    currentLayout: CurrentLayout,
    missedMarks: MissedMarks,
    private val quiet: Quiet,
    private val instants: InstantSource,
    private val zone: () -> ZoneId
) : ViewModel() {
    /**
     * It is null until every part is known, so that the screen draws once and whole. The phone may
     * answer that it doesn't know the battery, and the screen doesn't wait for that.
     */
    val state: StateFlow<FirstLook?> =
        combine(
            clock.now,
            battery.charge,
            currentLayout.layout,
            missedMarks.packages,
            quiet.state
        ) { now, charge, layout, missed, quiet ->
            FirstLook(
                time = timeText(now.toLocalTime()),
                day = dayText(now),
                date = dateText(now),
                apps = layout.firstScreen.map {
                    AppName(it.packageName, it.name, dot = it.packageName in missed)
                },
                small = quietLine(quiet, zone()),
                battery = charge?.let { BatteryLook(it.percent, it.low) }
            )
        }.stateIn(viewModelScope, WhileSubscribed(5_000), initialValue = null)

    /**
     * Slauncher has started or come back to the front. A Quiet that lost its alarm gets it back
     * here, or ends if its time has passed.
     */
    fun onShown() {
        viewModelScope.launch { checkQuiet(quiet, instants) }
    }
}

private fun quietLine(quiet: QuietState, zone: ZoneId): SmallLine? = when (quiet) {
    QuietState.Off -> null
    is QuietState.On -> SmallLine("Quiet until", quietEndText(quiet.until, zone))
}
