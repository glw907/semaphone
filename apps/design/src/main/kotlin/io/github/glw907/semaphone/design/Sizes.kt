package io.github.glw907.semaphone.design

import androidx.compose.ui.unit.dp

/** The space at a page's left and right edges. */
val PageMargin = 32.dp

/** From the top of the display to a page's title. */
val TitleTop = 54.dp

/** The line a title sits in, which is also the line of "More". */
val TitleLine = 57.dp

/**
 * A title wider than this is set smaller. The approved drawings do it for "Morning starts", which
 * is 341 wide and would come within 6 of the margin, and not for "Choose a city", which is 303.
 */
internal val TitleWidest = 320.dp

/** From the top of the display to the first line of a list. */
val ListTop = 155.dp

/** The space between two groups of lines on a settings page. No other gap is used. */
internal val GroupGap = 44.dp

/** Where a list that has scrolled up is cut off, below the title. */
val ListCutTop = 135.dp

/** How far a list fades at an end that has more past it. */
internal val ListFade = 56.dp

/** A name in Slauncher's list, and a line on a settings page. */
val ListRowHeight = 64.dp

// The first screen's measures. Each top is from the top of the display.
val BatteryTop = 16.dp
val TimeTop = 72.dp
val DateTop = 228.dp

/** The line under the date. Its words sit one line of the date's below it. */
val UnderDateTop = 292.dp

/** The least height that is easy to tap. */
val UnderDateHeight = 48.dp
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
