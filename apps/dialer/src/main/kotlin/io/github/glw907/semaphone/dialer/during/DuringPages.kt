package io.github.glw907.semaphone.dialer.during

import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import io.github.glw907.semaphone.design.stack.PageStack
import io.github.glw907.semaphone.dialer.PlainCallPage
import io.github.glw907.semaphone.dialer.state.Calls
import io.github.glw907.semaphone.dialer.state.OneCall

/** A stub. Back leaves the page, and the call goes on. */
@Composable
internal fun DuringPages(
    now: List<OneCall>,
    calls: Calls,
    onLeave: () -> Unit,
    modifier: Modifier = Modifier
) {
    PageStack(remember { mutableStateListOf("during") }, modifier, onBackAtFirst = onLeave) {
        PlainCallPage(now, calls::answer, calls::end)
    }
}
