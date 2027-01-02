package io.github.glw907.semaphone.dialer.ringing

import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import io.github.glw907.semaphone.design.stack.PageStack
import io.github.glw907.semaphone.dialer.PlainCallPage
import io.github.glw907.semaphone.dialer.state.Calls
import io.github.glw907.semaphone.dialer.state.OneCall

/** A stub. Back does nothing, and Home leaves the call ringing. */
@Composable
internal fun RingingPages(now: List<OneCall>, calls: Calls, modifier: Modifier = Modifier) {
    PageStack(remember { mutableStateListOf("ringing") }, modifier, onBackAtFirst = {}) {
        PlainCallPage(now, calls::answer, calls::end)
    }
}
