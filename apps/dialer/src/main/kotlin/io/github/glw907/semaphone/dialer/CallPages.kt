package io.github.glw907.semaphone.dialer

import androidx.compose.runtime.Composable
import io.github.glw907.semaphone.dialer.during.DuringPages
import io.github.glw907.semaphone.dialer.ringing.RingingPages
import io.github.glw907.semaphone.dialer.state.Calls
import io.github.glw907.semaphone.dialer.state.OneCall

/**
 * A ringing call takes the whole page, over one that is going on.
 *
 * @param now what [calls] holds.
 * @param onLeave puts the page behind the others, and the call goes on.
 */
@Composable
internal fun CallPages(now: List<OneCall>, calls: Calls, onLeave: () -> Unit) {
    if (now.any(OneCall::isRinging)) {
        RingingPages(now, calls)
    } else {
        DuringPages(now, calls, onLeave)
    }
}
