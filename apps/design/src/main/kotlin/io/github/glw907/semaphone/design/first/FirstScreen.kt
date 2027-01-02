package io.github.glw907.semaphone.design.first

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.glw907.semaphone.design.AppNameStyle
import io.github.glw907.semaphone.design.PageMargin
import io.github.glw907.semaphone.design.cameraHole
import io.github.glw907.semaphone.design.colors
import io.github.glw907.semaphone.design.frames.saidAs
import io.github.glw907.semaphone.design.frames.tappable
import io.github.glw907.semaphone.design.ink.Clock
import io.github.glw907.semaphone.design.ink.InkEdge
import io.github.glw907.semaphone.design.ink.InkText
import io.github.glw907.semaphone.design.ink.heightOf
import io.github.glw907.semaphone.design.ink.typefaceOf
import io.github.glw907.semaphone.design.pressTint
import io.github.glw907.semaphone.design.sizes

/** Everything on the first screen but "More" and the small line beside it. */
@Composable
internal fun FirstScreen(
    look: FirstLook,
    onOpen: (String) -> Unit,
    rise: () -> Float,
    modifier: Modifier = Modifier
) {
    val isLarger = sizes.day.fontSize > 25.sp
    val dayBaseline = if (isLarger) 269.dp else 265.dp
    val dateBaseline = if (isLarger) 311.dp else 301.dp

    fun Modifier.fadingAt(baseline: Dp) = fading { firstScreenAlpha(rise(), baseline) }

    fun Modifier.atMargin(baseline: Dp) =
        fadingAt(baseline).padding(start = PageMargin).standingOn(baseline)
    Box(modifier.fillMaxSize()) {
        look.battery?.let { BatteryWords(it, Modifier.fadingAt(ClockBaseline)) }
        Clock(look.time, Modifier.atMargin(ClockBaseline))
        val gray = colors.secondText
        InkText(look.day, sizes.day, Modifier.atMargin(dayBaseline), gray)
        InkText(look.date, sizes.day, Modifier.atMargin(dateBaseline), gray)
        look.apps.forEachIndexed { index, app ->
            val baseline = LowBaseline - NameStep * (look.apps.size - index)
            FirstApp(
                app,
                onTap = { onOpen(app.id) },
                Modifier.offset(y = baseline - RowBaseline).fadingAt(baseline)
            )
        }
    }
}

/** The battery, level with the camera's hole. */
@Composable
private fun BoxScope.BatteryWords(battery: Battery, modifier: Modifier = Modifier) {
    val words = "${battery.percent}%"
    val style =
        if (battery.low) sizes.small.copy(fontWeight = FontWeight.Medium) else sizes.small
    val halfDigit = heightOfLetter('0', style) / 2
    InkText(
        words,
        style,
        modifier
            .align(Alignment.TopEnd)
            .padding(end = PageMargin)
            .standingOn((cameraHole?.y ?: WithNoHole) + halfDigit)
            .saidAs(if (battery.low) "Battery low, $words" else "Battery $words"),
        if (battery.low) colors.ochre else colors.secondText,
        InkEdge.Right
    )
}

@Composable
private fun FirstApp(app: AppName, onTap: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier
            .fillMaxWidth()
            .height(NameStep)
            .tappable(colors.pressTint, onTap, action = "open")
            .newWhen(app.dot)
            .padding(horizontal = PageMargin)
    ) {
        Row(Modifier.standingOn(RowBaseline)) {
            CutWords(app.name, AppNameStyle, Modifier.weight(1f, fill = false).alignByBaseline())
            if (app.dot) Dot(size = 10.dp, gap = 14.dp, rise = 12.dp)
        }
    }
}

/** Has a screen reader say what an ochre dot means. */
internal fun Modifier.newWhen(hasDot: Boolean) =
    if (hasDot) semantics { stateDescription = "New" } else this

/** How high [character] stands above its baseline in words of [style]. */
@Composable
internal fun heightOfLetter(character: Char, style: TextStyle): Dp {
    val typeface = typefaceOf(style)
    val share = remember(character, typeface) { heightOf(character, typeface) }
    return with(LocalDensity.current) { (style.fontSize * share).toDp() }
}

private val ClockBaseline = 211.dp

/** From the top of a line that can be tapped to the baseline of its words. */
internal val RowBaseline = 56.8.dp

/** The battery's middle on a phone whose camera makes no hole in the screen. */
private val WithNoHole = 29.5.dp
