package io.github.glw907.semaphone.slauncher

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.glw907.semaphone.phone.Battery
import io.github.glw907.semaphone.phone.Charge
import io.github.glw907.semaphone.phone.Clock
import kotlinx.coroutines.flow.SharingStarted.Companion.WhileSubscribed
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

/** Everything the first screen shows. [battery] is null while the phone doesn't know it. */
data class FirstScreenState(
    val time: String,
    val date: String,
    val battery: Charge?,
    val apps: List<FirstScreenApp>
)

/** One name on the first screen. [missed] marks the app with a missed call or text. */
data class FirstScreenApp(val packageName: String, val name: String, val missed: Boolean = false)

class FirstScreenViewModel(clock: Clock, battery: Battery, currentLayout: CurrentLayout) :
    ViewModel() {
    /** It is null until every part is known, so that the screen draws once and whole. */
    val state: StateFlow<FirstScreenState?> =
        combine(clock.now, battery.charge, currentLayout.layout) { now, charge, layout ->
            FirstScreenState(
                time = timeText(now.toLocalTime()),
                date = dateText(now),
                battery = charge,
                apps = layout.firstScreen.map { FirstScreenApp(it.packageName, it.name) }
            )
        }.stateIn(viewModelScope, WhileSubscribed(5_000), initialValue = null)
}
