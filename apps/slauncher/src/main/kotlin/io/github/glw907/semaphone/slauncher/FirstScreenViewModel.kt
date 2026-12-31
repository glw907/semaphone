package io.github.glw907.semaphone.slauncher

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.glw907.semaphone.phone.Battery
import io.github.glw907.semaphone.phone.Charge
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

/**
 * Everything the first screen shows. [quiet] is the line under the date, and null while Quiet is
 * off. [battery] is null while the phone doesn't know it.
 */
data class FirstScreenState(
    val time: String,
    val date: String,
    val quiet: String?,
    val battery: Charge?,
    val apps: List<FirstScreenApp>
)

/** One name on the first screen. [missed] marks the app with a missed call or text. */
data class FirstScreenApp(val packageName: String, val name: String, val missed: Boolean)

class FirstScreenViewModel(
    clock: Clock,
    battery: Battery,
    currentLayout: CurrentLayout,
    missedMarks: MissedMarks,
    private val quiet: Quiet,
    private val instants: InstantSource,
    private val zone: () -> ZoneId
) : ViewModel() {
    /** It is null until every part is known, so that the screen draws once and whole. */
    val state: StateFlow<FirstScreenState?> =
        combine(
            clock.now,
            battery.charge,
            currentLayout.layout,
            missedMarks.packages,
            quiet.state
        ) { now, charge, layout, missed, quiet ->
            FirstScreenState(
                time = timeText(now.toLocalTime()),
                date = dateText(now),
                quiet = quietLine(quiet, zone()),
                battery = charge,
                apps = layout.firstScreen.map {
                    FirstScreenApp(it.packageName, it.name, it.packageName in missed)
                }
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

private fun quietLine(quiet: QuietState, zone: ZoneId): String? = when (quiet) {
    QuietState.Off -> null
    is QuietState.On -> "Quiet until ${quietEndText(quiet.until, zone)}"
}
