package io.github.glw907.semaphone.slauncher

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.glw907.semaphone.design.PreviewPage
import io.github.glw907.semaphone.design.first.AppName
import io.github.glw907.semaphone.design.first.Battery
import io.github.glw907.semaphone.design.first.FirstLook
import io.github.glw907.semaphone.design.first.HomePages
import io.github.glw907.semaphone.design.first.MoreSwipe
import io.github.glw907.semaphone.design.first.SmallLine
import io.github.glw907.semaphone.design.first.rememberMoreSwipe

/** The first screen, with More under it. Quiet is the only thing its small line names so far. */
@Composable
fun HomeScreen(
    firstScreen: FirstScreenViewModel,
    more: MoreViewModel,
    onOpen: (packageName: String) -> Unit,
    onOpenQuiet: () -> Unit,
    swipe: MoreSwipe,
    modifier: Modifier = Modifier
) {
    // Still listening while another app covers it, so that the first frame back is up to date.
    // A dot cleared in that app would otherwise show once more and then go.
    val look by firstScreen.state.collectAsStateWithLifecycle(
        minActiveState = Lifecycle.State.CREATED
    )
    val apps by more.state.collectAsStateWithLifecycle()
    // Reading every app's name takes longer, and the first screen doesn't wait for it.
    look?.let { HomePages(it, apps.orEmpty(), onOpen, modifier, swipe, onOpenQuiet) }
}

internal val previewLook =
    FirstLook(
        time = "2:29",
        day = "Wednesday afternoon",
        date = "December 30",
        apps =
            listOf("Phone", "Messages", "Music", "Camera").map { name ->
                AppName(id = name, name, dot = name == "Messages")
            },
        small = null,
        battery = Battery(percent = 62)
    )

internal val previewQuietLook =
    previewLook.copy(
        time = "9:40",
        day = "Wednesday night",
        apps = previewLook.apps.map { it.copy(dot = false) },
        small = SmallLine("Quiet until", "7:00 AM")
    )

private val tenNames =
    listOf(
        "Airline",
        "Bank",
        "Calculator",
        "Calendar",
        "Clock",
        "Contacts",
        "Maps",
        "Notes",
        "Photos",
        "Settings"
    )

internal val previewApps = tenNames.map { AppName(it, it) }

/** More than More holds at once. */
internal val previewLongApps =
    (tenNames + listOf("Authenticator", "Chat", "Mail", "Payments", "Transit"))
        .sorted()
        .map { AppName(it, it) }

@Composable
internal fun OpenMore(apps: List<AppName>) {
    val swipe = rememberMoreSwipe()
    LaunchedEffect(swipe) { swipe.moveTo(more = true) }
    HomePages(previewLook, apps, onOpen = {}, swipe = swipe)
}

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun HomePreview() =
    PreviewPage(dark = false) { HomePages(previewLook, previewApps, onOpen = {}) }

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun HomeNightPreview() =
    PreviewPage(dark = true) { HomePages(previewQuietLook, previewApps, onOpen = {}) }

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun MorePreview() = PreviewPage(dark = false) { OpenMore(previewApps) }

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun MoreLongPreview() = PreviewPage(dark = true) { OpenMore(previewLongApps) }
