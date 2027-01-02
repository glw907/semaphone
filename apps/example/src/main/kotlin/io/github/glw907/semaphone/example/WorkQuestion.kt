package io.github.glw907.semaphone.example

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import io.github.glw907.semaphone.design.frames.Corner
import io.github.glw907.semaphone.design.frames.QuestionPage

/**
 * A question whose yes is slow and can fail. Cancel and Back do nothing while the work goes on,
 * because it can't be stopped and the person should see how it ends.
 *
 * @param going takes the place of [yes] during the work, such as "Deleting…".
 * @param failure takes the place of [warning] when the work failed.
 */
@Composable
internal fun WorkQuestion(
    title: String,
    words: String,
    yes: String,
    going: String,
    failure: String,
    work: Work,
    onYes: () -> Unit,
    onCancel: () -> Unit,
    warning: String? = null
) {
    // The page fades out after the work is done, and its words stay as they were until it has.
    val isGoing = work == Work.Going || work == Work.Done
    QuestionPage(
        title,
        yes = Corner(if (isGoing) going else yes, onYes, waiting = isGoing),
        no = Corner("Cancel", onCancel, waiting = isGoing),
        words = listOf(words),
        warning = if (work == Work.Failed) failure else warning
    )
}

/** Calls [onDone] once, when [work] is done. */
@Composable
internal fun WhenDone(work: Work, onDone: () -> Unit) {
    val currentOnDone by rememberUpdatedState(onDone)
    LaunchedEffect(work) { if (work == Work.Done) currentOnDone() }
}
