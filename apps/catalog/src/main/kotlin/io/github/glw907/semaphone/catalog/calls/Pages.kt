package io.github.glw907.semaphone.catalog.calls

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import io.github.glw907.semaphone.catalog.CatalogPage
import io.github.glw907.semaphone.design.PreviewPage
import io.github.glw907.semaphone.design.calls.AlarmPage
import io.github.glw907.semaphone.design.calls.CallingPage
import io.github.glw907.semaphone.design.calls.DiamondSlider
import io.github.glw907.semaphone.design.calls.InCallPage
import io.github.glw907.semaphone.design.calls.SlideWord
import io.github.glw907.semaphone.design.calls.TonesPage
import io.github.glw907.semaphone.design.choices.ActLine
import io.github.glw907.semaphone.design.choices.DimLine
import io.github.glw907.semaphone.design.choices.OnOffLine
import io.github.glw907.semaphone.design.choices.OpenLine
import io.github.glw907.semaphone.design.frames.Corner
import io.github.glw907.semaphone.design.frames.Gap
import io.github.glw907.semaphone.design.frames.PlainPage
import kotlinx.coroutines.delay

internal val callsPages =
    listOf(
        CatalogPage("Ringing") { Ringing() },
        CatalogPage("Ringing, a long name") { Ringing(LONG_NAME, "Calling from Work") },
        CatalogPage("Ringing, a number") { RingingNumber() },
        CatalogPage("Ringing, a second call") { RingingSecond() },
        CatalogPage("Ringing, two choices") { Ringing(canText = false) },
        CatalogPage("Ringing, locked") { Ringing(locked = true) },
        CatalogPage("Ringing, in a pocket") { OutOfAPocket() },
        CatalogPage("Diamond on a line") { Slider() },
        CatalogPage("Alarm") { Alarm() },
        CatalogPage("Alarm, no snooze") { Alarm(canSnooze = false) },
        CatalogPage("Call") { Talking() },
        CatalogPage("Call, not answered yet") { Talking(line = "Calling Mobile") },
        CatalogPage("Call, lines that can't be used") { TalkingWithoutHold() },
        CatalogPage("Call, a long name") { Talking(LONG_NAME, "Work, 4:12", muted = true) },
        CatalogPage("Call, two calls") { TwoCalls() },
        CatalogPage("Call, left on hold") { LeftOnHold() },
        CatalogPage("Call, headphones") { Talking(hasHeadphones = true) },
        CatalogPage("Call, keypad") { Tones("") },
        CatalogPage("Call, keypad used") { Tones("1#") }
    )

internal const val LONG_NAME = "Christopher Vandenberg"

private val End = Corner("End", onTap = {})

/**
 * Shows [ringing] until its callback gets the page that comes next. Back does nothing on a ringing
 * page, so without this nothing but the home button would leave it.
 */
@Composable
private fun UntilChosen(ringing: @Composable (onChoose: (Next) -> Unit) -> Unit) {
    var next by remember { mutableStateOf<Next?>(null) }
    next?.invoke() ?: ringing { next = it }
}

private typealias Next = @Composable () -> Unit

private fun done(word: String): Next = { PlainPage(word) {} }

@Composable
internal fun Ringing(
    name: String = "Anna",
    line: String = "Calling from Mobile",
    note: String? = null,
    canText: Boolean = true,
    locked: Boolean = false,
    black: Boolean = false
) = UntilChosen { choose ->
    CallingPage(
        name,
        line,
        onAnswer = { choose { Talking() } },
        onDecline = { choose(done("Declined")) },
        note = note,
        onDeclineAndText = { choose(done("Declined, to text")) }.takeIf { canText },
        locked = locked,
        black = black
    )
}

@Composable
internal fun RingingNumber() = Ringing("(907) 555-0199", "Not in Contacts. Anchorage, Alaska")

@Composable
internal fun RingingSecond() =
    Ringing("Sam Ortiz", "Calling from Mobile", note = "Answering ends your call with Anna.")

/** Black for a few seconds, as if a hand then took the phone out. */
@Composable
private fun OutOfAPocket() {
    var isCovered by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        delay(3000)
        isCovered = false
    }
    Ringing(locked = true, black = isCovered)
}

@Composable
internal fun Slider(onDecline: () -> Unit = {}, onAnswer: () -> Unit = {}) =
    Box(Modifier.fillMaxSize()) {
        DiamondSlider(
            SlideWord("Decline", "Tap again to decline", onDecline),
            SlideWord("Answer", "Tap again to answer", onAnswer),
            Modifier.align(Alignment.BottomCenter)
        )
    }

@Composable
internal fun Alarm(canSnooze: Boolean = true) = UntilChosen { choose ->
    AlarmPage(
        "7:00",
        "Wednesday morning",
        "December 30",
        onStop = { choose(done("Stopped")) },
        onSnooze = { choose(done("Snoozed")) }.takeIf { canSnooze }
    )
}

@Composable
internal fun Talking(
    name: String = "Anna",
    line: String = "Mobile, 4:12",
    muted: Boolean = false,
    hasHeadphones: Boolean = false
) = InCallPage(name, line, End) {
    UsualChoices(muted, hasHeadphones)
    Gap()
    OnOff("Hold")
    OpenLine("Add a call", onTap = {})
}

@Composable
private fun UsualChoices(muted: Boolean = false, hasHeadphones: Boolean = false) {
    if (hasHeadphones) OpenLine("Sound", onTap = {}, note = "Headphones") else OnOff("Speaker")
    OnOff("Mute", muted)
    OpenLine("Keypad", onTap = {})
}

/** A line that keeps what a tap sets, so that it can be tried on a phone. */
@Composable
private fun OnOff(name: String, start: Boolean = false, note: String? = null) {
    var isOn by remember { mutableStateOf(start) }
    OnOffLine(name, isOn, onTap = { isOn = !isOn }, note = note)
}

@Composable
internal fun TalkingWithoutHold() = InCallPage("Anna", "Mobile, 4:12", End) {
    UsualChoices()
    Gap()
    DimLine("Hold", note = "This carrier can't hold calls.")
    DimLine("Add a call", note = "Not during a Wi-Fi call.")
}

@Composable
internal fun TwoCalls() = InCallPage("Sam Ortiz", "Mobile, 0:42", End) {
    UsualChoices()
    Gap()
    ActLine("Switch to Anna", onTap = {}, note = "On hold")
}

@Composable
internal fun LeftOnHold() = InCallPage(
    "Anna",
    "On hold",
    End,
    lineInOchre = true
) {
    UsualChoices()
    Gap()
    OnOff("Hold", start = true, note = "Turn this off to talk to Anna.")
    OpenLine("Add a call", onTap = {})
}

@Composable
internal fun Tones(start: String) {
    var typed by remember { mutableStateOf(start) }
    TonesPage(typed, onKey = { typed += it }, onLift = {}, End)
}

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun LockedPreview() = PreviewPage(dark = false) { Ringing(locked = true) }

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun LockedNightPreview() = PreviewPage(dark = true, larger = true) {
    Ringing(locked = true)
}

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun TalkingPreview() = PreviewPage(dark = false) { Talking() }

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun TalkingNightPreview() = PreviewPage(dark = true, larger = true) { Talking() }
