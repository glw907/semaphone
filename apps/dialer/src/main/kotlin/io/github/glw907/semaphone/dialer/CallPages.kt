package io.github.glw907.semaphone.dialer

import androidx.compose.runtime.Composable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import io.github.glw907.semaphone.dialer.during.DuringPages
import io.github.glw907.semaphone.dialer.during.EarSensor
import io.github.glw907.semaphone.dialer.ringing.RingingPages
import io.github.glw907.semaphone.dialer.state.Calls
import io.github.glw907.semaphone.dialer.state.OneCall
import io.github.glw907.semaphone.dialer.state.Shown
import io.github.glw907.semaphone.dialer.state.shown

/**
 * A ringing call takes the whole page, over one that is going on.
 *
 * @param now what [calls] holds.
 * @param onLeave puts the page behind the others, and the call goes on.
 */
@Composable
internal fun CallPages(now: List<OneCall>, calls: Calls, onLeave: () -> Unit) {
    EarSensor(now, calls)
    // The pages of a call keep their place while a second one rings.
    val places = rememberSaveableStateHolder()
    if (shown(now) is Shown.Ringing) {
        RingingPages(now, calls)
    } else {
        places.SaveableStateProvider("during") { DuringPages(now, calls, onLeave) }
    }
}
