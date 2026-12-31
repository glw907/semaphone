package io.github.glw907.semaphone.slauncher

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.glw907.semaphone.design.AppNameStyle
import io.github.glw907.semaphone.design.AppRowHeight
import io.github.glw907.semaphone.design.BatteryStyle
import io.github.glw907.semaphone.design.BatteryTop
import io.github.glw907.semaphone.design.ChangingNumber
import io.github.glw907.semaphone.design.DateStyle
import io.github.glw907.semaphone.design.DateTop
import io.github.glw907.semaphone.design.EdgeText
import io.github.glw907.semaphone.design.LargeTime
import io.github.glw907.semaphone.design.MissedDotGap
import io.github.glw907.semaphone.design.MissedDotSize
import io.github.glw907.semaphone.design.MoreBottom
import io.github.glw907.semaphone.design.MoreGap
import io.github.glw907.semaphone.design.MoreRowHeight
import io.github.glw907.semaphone.design.MoreTitle
import io.github.glw907.semaphone.design.PageMargin
import io.github.glw907.semaphone.design.PreviewPage
import io.github.glw907.semaphone.design.TapRow
import io.github.glw907.semaphone.design.TimeTop
import io.github.glw907.semaphone.design.colors
import io.github.glw907.semaphone.phone.Charge

/** The time, the date, the battery, up to six apps, and the way to the rest. */
@Composable
fun FirstScreen(
    viewModel: FirstScreenViewModel,
    onOpen: (packageName: String) -> Unit,
    onMore: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    state?.let { FirstScreen(it, onOpen, onMore, modifier) }
}

@Composable
internal fun FirstScreen(
    state: FirstScreenState,
    onOpen: (packageName: String) -> Unit,
    onMore: () -> Unit,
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
        Column(Modifier.align(Alignment.BottomStart).padding(bottom = MoreBottom)) {
            for (app in state.apps) AppRow(app, onTap = { onOpen(app.packageName) })
            Spacer(Modifier.height(MoreGap))
            TapRow(height = MoreRowHeight, action = "open", onTap = onMore) { MoreTitle() }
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

private fun previewState(time: String, partOfDay: String) = FirstScreenState(
    time,
    date = "Wednesday $partOfDay\nDecember 30",
    battery = Charge(percent = 62, low = false),
    apps =
        listOf("Phone", "Messages", "Music", "Camera").map { name ->
            FirstScreenApp(packageName = name, name, missed = name == "Messages")
        }
)

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun FirstScreenPreview() = PreviewPage(dark = false) {
    FirstScreen(previewState("2:29", "afternoon"), onOpen = {}, onMore = {})
}

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun FirstScreenNightPreview() = PreviewPage(dark = true) {
    FirstScreen(previewState("9:40", "night"), onOpen = {}, onMore = {})
}
