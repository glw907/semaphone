package io.github.glw907.semaphone.dialer

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import io.github.glw907.semaphone.design.PreviewPage
import io.github.glw907.semaphone.design.choices.ActLine
import io.github.glw907.semaphone.design.choices.ChoicesPage
import io.github.glw907.semaphone.design.choices.Group
import io.github.glw907.semaphone.dialer.state.OneCall
import io.github.glw907.semaphone.dialer.state.Stage

/**
 * Every call there is, with all that is needed to take it or end it. It stands in for the pages of
 * `ringing` and `during` until they are built.
 */
@Composable
internal fun PlainCallPage(
    calls: List<OneCall>,
    onAnswer: (Int) -> Unit,
    onEnd: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    ChoicesPage(titleOf(calls), modifier) {
        for (call in calls) {
            val note = if (calls.size == 1) wordsFor(call) else "${call.who}. ${wordsFor(call)}"
            Group {
                if (call.isRinging) {
                    ActLine("Answer", onTap = { onAnswer(call.id) }, note = note)
                    ActLine("Decline", onTap = { onEnd(call.id) })
                } else {
                    ActLine("End", onTap = { onEnd(call.id) }, note = note)
                }
            }
        }
    }
}

private fun titleOf(calls: List<OneCall>) = when (calls.size) {
    0 -> "Call ended"
    1 -> calls.single().who
    else -> "${calls.size} calls"
}

private fun wordsFor(call: OneCall) = when (call.stage) {
    Stage.RINGING -> "Calling you"
    Stage.CALLING -> "Calling"
    Stage.LIVE -> "In a call"
    Stage.HELD -> "On hold"
    Stage.ENDING -> "Ending"
    Stage.ENDED -> call.failure ?: "Call ended"
}

private val Ringing = OneCall(2, "Anna Beck", Stage.RINGING)
private val Live = OneCall(1, "(907) 555-0142", Stage.LIVE)

@Composable
private fun PlainCallPreviewPage(night: Boolean, vararg calls: OneCall) =
    PreviewPage(dark = night, larger = night) {
        PlainCallPage(calls.asList(), onAnswer = {}, onEnd = {})
    }

@Preview(widthDp = 411, heightDp = 914)
@Composable
internal fun PlainRingingPreview() = PlainCallPreviewPage(night = false, Ringing)

@Preview(widthDp = 411, heightDp = 914)
@Composable
internal fun PlainTwoCallsNightPreview() = PlainCallPreviewPage(night = true, Live, Ringing)
