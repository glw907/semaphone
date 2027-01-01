package io.github.glw907.semaphone.slauncher

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.glw907.semaphone.design.EdgeText
import io.github.glw907.semaphone.design.FadingList
import io.github.glw907.semaphone.design.ListNameStyle
import io.github.glw907.semaphone.design.PreviewPage
import io.github.glw907.semaphone.design.TapRow
import io.github.glw907.semaphone.design.colors

/** The rest of the apps, by name. [BothScreens] draws the title, which both screens share. */
@Composable
fun MoreScreen(
    viewModel: MoreViewModel,
    scroll: ScrollState,
    onOpen: (packageName: String) -> Unit,
    scrolls: Boolean,
    modifier: Modifier = Modifier
) {
    val apps by viewModel.state.collectAsStateWithLifecycle()
    apps?.let { MoreScreen(it, scroll, onOpen, scrolls, modifier) }
}

@Composable
internal fun MoreScreen(
    apps: List<NamedApp>,
    scroll: ScrollState,
    onOpen: (packageName: String) -> Unit,
    scrolls: Boolean,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(modifier.fillMaxSize()) {
        val fit = listFit(maxHeight, apps.size)
        FadingList(scroll, scrolls = scrolls, top = fit.top) {
            for (app in apps) {
                TapRow(height = fit.row, action = "open", onTap = { onOpen(app.packageName) }) {
                    // The text's box is a little taller than a closed-up line. Without this, the
                    // tail of a "p" is cut off.
                    EdgeText(
                        app.name,
                        ListNameStyle,
                        colors.mainText,
                        Modifier.wrapContentHeight(unbounded = true)
                    )
                }
            }
        }
    }
}

private val previewNames =
    listOf(
        "Airline",
        "Authenticator",
        "Bank",
        "Calculator",
        "Calendar",
        "Clock",
        "Contacts",
        "Maps",
        "Notes",
        "Photos",
        "Recorder"
    )

private val longPreviewNames =
    (previewNames + listOf("Chat", "Mail", "Payments", "Podcasts")).sorted()

@Composable
private fun MorePreviewPage(
    rise: Float,
    dark: Boolean = false,
    names: List<String> = previewNames,
    scrolled: Dp = 0.dp
) = PreviewPage(dark) {
    val scroll = rememberScrollState(with(LocalDensity.current) { scrolled.roundToPx() })
    BothScreens(
        rise = { rise },
        isOnMore = rise == 1f,
        onMore = {},
        firstScreen = {
            FirstScreen(previewState("2:29", "afternoon"), onOpen = {}, onOpenQuiet = {})
        },
        list = { MoreScreen(names.map { NamedApp(it, it) }, scroll, onOpen = {}, scrolls = true) }
    )
}

@Preview(widthDp = 411, heightDp = 914)
@Composable
internal fun MorePreview() = MorePreviewPage(rise = 1f)

@Preview(widthDp = 411, heightDp = 914)
@Composable
internal fun MoreLongPreview() =
    MorePreviewPage(rise = 1f, dark = true, longPreviewNames, scrolled = 168.dp)

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun MoreRisingPreview() = MorePreviewPage(rise = 1 / 3f)
