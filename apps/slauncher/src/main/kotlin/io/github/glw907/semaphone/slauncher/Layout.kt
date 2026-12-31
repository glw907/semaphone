package io.github.glw907.semaphone.slauncher

import io.github.glw907.semaphone.phone.LayoutSetting
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private const val MOST_FIRST_SCREEN_APPS = 6

/** An app on the first screen, with the name its owner reads there. */
data class NamedApp(val packageName: String, val name: String)

/**
 * Which apps are on the first screen, in order, and how More treats the others.
 *
 * @property names the names More uses in place of an app's own, by package.
 * @property hidden the packages More leaves out.
 */
data class Layout(
    val firstScreen: List<NamedApp>,
    val names: Map<String, String> = emptyMap(),
    val hidden: Set<String> = emptySet()
)

/** What Slauncher shows until a layout reaches it: apps that come with LineageOS. */
val STARTING_LAYOUT =
    Layout(
        listOf(
            NamedApp("com.android.dialer", "Phone"),
            NamedApp("com.android.messaging", "Messages"),
            NamedApp("org.lineageos.aperture", "Camera")
        )
    )

/**
 * The layout in use. A setting that is missing or can't be read leaves the last good one since
 * Slauncher started, or [STARTING_LAYOUT] if there was none.
 */
class CurrentLayout(setting: LayoutSetting) {
    /** Kept outside the flow, which starts over each time someone reads it. */
    private var lastGood = STARTING_LAYOUT

    val layout: Flow<Layout> =
        setting.text.map { text ->
            text?.let(::parseLayout)?.let { lastGood = it }
            lastGood
        }
}

/**
 * Reads a layout of one instruction a line: `home PACKAGE NAME`, `name PACKAGE NAME`, or
 * `hide PACKAGE`. Blank lines don't count.
 *
 * Returns null when any line is wrong, when an app is on the first screen twice or named twice, or
 * when the first screen has no app or more than six. A damaged layout is never used in part.
 */
fun parseLayout(text: String): Layout? {
    val firstScreen = mutableListOf<NamedApp>()
    val names = mutableMapOf<String, String>()
    val hidden = mutableSetOf<String>()
    for (line in text.lines().filter(String::isNotBlank)) {
        val words = line.trim().split(' ', limit = 3)
        val packageName = words.getOrNull(1)?.ifEmpty { null } ?: return null
        val name = words.getOrNull(2)?.trim()?.ifEmpty { null }
        when (words[0]) {
            "home" -> firstScreen += NamedApp(packageName, name ?: return null)
            "name" -> if (names.put(packageName, name ?: return null) != null) return null
            "hide" -> if (name == null) hidden += packageName else return null
            else -> return null
        }
    }
    val distinct = firstScreen.distinctBy(NamedApp::packageName).size == firstScreen.size
    if (!distinct || firstScreen.size !in 1..MOST_FIRST_SCREEN_APPS) return null
    return Layout(firstScreen, names, hidden)
}
