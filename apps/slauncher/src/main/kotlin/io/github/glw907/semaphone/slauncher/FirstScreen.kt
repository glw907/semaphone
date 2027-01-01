package io.github.glw907.semaphone.slauncher

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.glw907.semaphone.design.AppNameStyle
import io.github.glw907.semaphone.design.AppRowHeight
import io.github.glw907.semaphone.design.BatteryStyle
import io.github.glw907.semaphone.design.BatteryTop
import io.github.glw907.semaphone.design.ChangingNumber
import io.github.glw907.semaphone.design.DateStyle
import io.github.glw907.semaphone.design.DateTop
import io.github.glw907.semaphone.design.EdgeText
import io.github.glw907.semaphone.design.FadingWord
import io.github.glw907.semaphone.design.LargeTime
import io.github.glw907.semaphone.design.MissedDotGap
import io.github.glw907.semaphone.design.MissedDotSize
import io.github.glw907.semaphone.design.MoreBottom
import io.github.glw907.semaphone.design.MoreGap
import io.github.glw907.semaphone.design.MoreRowHeight
import io.github.glw907.semaphone.design.PageMargin
import io.github.glw907.semaphone.design.PreviewPage
import io.github.glw907.semaphone.design.TapRow
import io.github.glw907.semaphone.design.TimeTop
import io.github.glw907.semaphone.design.UnderDateHeight
import io.github.glw907.semaphone.design.UnderDateStyle
import io.github.glw907.semaphone.design.UnderDateTop
import io.github.glw907.semaphone.design.colors
import io.github.glw907.semaphone.phone.Charge

/**
 * The time, the date, the battery, up to six apps, and when Quiet ends while it is on.
 * [BothScreens] draws "More" below them, in the room left for it here.
 */
@Composable
fun FirstScreen(
    viewModel: FirstScreenViewModel,
    onOpen: (packageName: String) -> Unit,
    onOpenQuiet: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Still listening while another app covers it, so that the first frame back is up to date.
    // A dot cleared in that app would otherwise show once more and then go.
    val state by viewModel.state.collectAsStateWithLifecycle(
        minActiveState = Lifecycle.State.CREATED
    )
    state?.let { FirstScreen(it, onOpen, onOpenQuiet, modifier) }
}

@Composable
internal fun FirstScreen(
    state: FirstScreenState,
    onOpen: (packageName: String) -> Unit,
    onOpenQuiet: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier.fillMaxSize()) {
        state.battery?.let {
            BatteryLevel(
                it,
                Modifier.align(Alignment.TopEnd).padding(top = BatteryTop, end = PageMargin)
            )
        }
        LargeTime(
            state.time,
            colors.mainText,
            Modifier.padding(start = PageMargin, top = TimeTop, end = PageMargin)
        )
        BasicText(
            state.date,
            Modifier.padding(start = PageMargin, top = DateTop, end = PageMargin),
            style = DateStyle.copy(color = colors.secondText)
        )
        FadingWord(state.quiet, Alignment.TopStart, Modifier.padding(top = UnderDateTop)) {
            TapRow(UnderDateHeight, action = "open", onOpenQuiet) {
                EdgeText(it, UnderDateStyle, colors.wisteria)
            }
        }
        Column(
            Modifier
                .align(Alignment.BottomStart)
                .padding(bottom = MoreGap + MoreRowHeight + MoreBottom)
        ) {
            for (app in state.apps) AppRow(app, onTap = { onOpen(app.packageName) })
        }
    }
}

@Composable
private fun BatteryLevel(charge: Charge, modifier: Modifier = Modifier) {
    val percent = "${charge.percent}%"
    ChangingNumber(
        percent,
        spoken = if (charge.low) "Battery low, $percent" else "Battery $percent",
        BatteryStyle,
        color = if (charge.low) colors.ochre else colors.secondText,
        modifier
    )
}

@Composable
private fun AppRow(app: FirstScreenApp, onTap: () -> Unit) {
    val spoken =
        if (app.missed) Modifier.semantics { stateDescription = "Missed" } else Modifier
    TapRow(height = AppRowHeight, action = "open", onTap, spoken) {
        EdgeText(app.name, AppNameStyle, colors.mainText, Modifier.weight(1f, fill = false))
        if (app.missed) MissedMark(Modifier.padding(start = MissedDotGap))
    }
}

@Composable
private fun MissedMark(modifier: Modifier = Modifier) {
    Box(modifier.size(MissedDotSize).background(colors.ochre, CircleShape))
}

internal fun previewState(time: String, partOfDay: String, quiet: String? = null) =
    FirstScreenState(
        time,
        date = "Wednesday $partOfDay\nDecember 30",
        quiet,
        battery = Charge(percent = 62, low = false),
        apps =
            listOf("Phone", "Messages", "Music", "Camera").map { name ->
                FirstScreenApp(packageName = name, name, missed = name == "Messages")
            }
    )

@Composable
private fun FirstScreenPreviewPage(dark: Boolean, state: FirstScreenState) = PreviewPage(dark) {
    BothScreens(
        rise = { 0f },
        isOnMore = false,
        onMore = {},
        firstScreen = { FirstScreen(state, onOpen = {}, onOpenQuiet = {}) },
        list = {}
    )
}

@Preview(widthDp = 411, heightDp = 914)
@Composable
internal fun FirstScreenPreview() =
    FirstScreenPreviewPage(dark = false, previewState("2:29", "afternoon"))

@Preview(widthDp = 411, heightDp = 914)
@Composable
internal fun FirstScreenNightPreview() =
    FirstScreenPreviewPage(dark = true, previewState("9:40", "night", quiet = "Quiet until 7:00"))
