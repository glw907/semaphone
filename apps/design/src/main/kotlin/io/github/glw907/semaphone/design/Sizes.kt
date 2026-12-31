package io.github.glw907.semaphone.design

import androidx.compose.ui.unit.dp

/** The space at a page's left and right edges. */
val PageMargin = 32.dp

/** From the top of the display to a page's title. */
val TitleTop = 54.dp

/** The line a title sits in, which is also the line of "More". */
val TitleLine = 57.dp

/** From the top of the display to the first line of a list. */
internal val ListTop = 155.dp

/** Where a list that has scrolled up is cut off, below the title. */
internal val ListCutTop = 135.dp

/** How far a list fades at an end that has more past it. */
internal val ListFade = 56.dp

/** A name in Slauncher's list, and a line on a settings page. */
val ListRowHeight = 64.dp

// The first screen's measures. Each top is from the top of the display.
val BatteryTop = 16.dp
val TimeTop = 72.dp
val DateTop = 228.dp
val AppRowHeight = 72.dp

/** The space between an app's name and the dot that marks something missed. */
val MissedDotGap = 14.dp
val MissedDotSize = 10.dp

/** The space between the last app and "More". */
val MoreGap = 12.dp
val MoreRowHeight = 60.dp

/** The space between "More" and Android's buttons. */
val MoreBottom = 8.dp

/** The space between the end of More's list and Android's buttons. */
val MoreListBottom = 6.dp
