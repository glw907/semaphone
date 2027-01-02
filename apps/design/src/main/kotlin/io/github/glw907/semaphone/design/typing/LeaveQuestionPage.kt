package io.github.glw907.semaphone.design.typing

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import io.github.glw907.semaphone.design.PreviewPage
import io.github.glw907.semaphone.design.frames.Corner
import io.github.glw907.semaphone.design.frames.QuestionPage

/**
 * Has Back ask before it leaves a page with changes that aren't saved. Without any, Back leaves at
 * once. It draws nothing, and it goes beside the page it is for.
 *
 * ```
 * BackAsks(
 *     changed = name != alarm.name,
 *     onAsk = { if (LeaveName !in stack) stack.add(LeaveName) }
 * )
 * ```
 *
 * @param onAsk opens a [LeaveQuestionPage]. A second Back can come before that page is there, so it
 * is safe to run twice.
 */
@Composable
fun BackAsks(changed: Boolean, onAsk: () -> Unit) = BackHandler(enabled = changed, onBack = onAsk)

/**
 * "Leave without saving?", for a page with changes that would be lost. Back is its "Cancel".
 *
 * ```
 * LeaveQuestionPage(
 *     onLeave = { stack.removeAll(setOf(AlarmName, LeaveName)) },
 *     onCancel = { stack.remove(LeaveName) }
 * )
 * ```
 *
 * @param onCancel returns to the page, which still has its words. It is safe to run twice.
 */
@Composable
fun LeaveQuestionPage(onLeave: () -> Unit, onCancel: () -> Unit, modifier: Modifier = Modifier) =
    QuestionPage(
        "Leave without\nsaving?",
        yes = Corner("Leave", onLeave),
        no = Corner("Cancel", onCancel),
        modifier,
        words = listOf("What you changed on this page will be lost.")
    )

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun LeaveQuestionPagePreview() =
    PreviewPage(dark = false) { LeaveQuestionPage(onLeave = {}, onCancel = {}) }

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun LeaveQuestionPageNightPreview() =
    PreviewPage(dark = true, larger = true) { LeaveQuestionPage(onLeave = {}, onCancel = {}) }
