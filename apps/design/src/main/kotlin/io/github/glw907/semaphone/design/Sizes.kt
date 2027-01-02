package io.github.glw907.semaphone.design

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * One set of the sizes that grow with Larger text, from the table in the design rules' "Larger
 * text". A size that isn't here stays the same. Each style but [name] is Regular, and a part sets a
 * word in wisteria or ochre in Medium.
 *
 * @property name is for the name of a line, in Medium. A fact's name, and a typed name or password,
 * have its size in Regular.
 * @property day is for the day on the first screen and on a ringing alarm.
 * @property reading is for words to read, such as a note or an explanation.
 * @property talk is for the words in a conversation.
 * @property small is for a second line, a word at the right, a time, or a heading.
 * @property note is for a note under what it explains.
 * @property oneRow is the height of a line with one row of words.
 * @property widestPanel is how wide the panel behind a message can be.
 */
class Sizes(
    val name: TextStyle,
    val day: TextStyle,
    val reading: TextStyle,
    val talk: TextStyle,
    val small: TextStyle,
    val note: TextStyle,
    val oneRow: Dp,
    val twoRows: Dp,
    val threeRows: Dp,
    val widestPanel: Dp
)

internal val NormalSizes =
    Sizes(
        name = sans(28.sp, 36.sp).copy(fontWeight = FontWeight.Medium),
        day = sans(25.sp),
        reading = sans(23.sp, 36.sp),
        talk = sans(23.sp, 34.sp),
        small = sans(20.sp, 30.sp),
        note = sans(20.sp, 28.sp),
        oneRow = 60.dp,
        twoRows = 86.dp,
        threeRows = 120.dp,
        widestPanel = 292.dp
    )

internal val LargerSizes =
    Sizes(
        name = sans(34.sp, 42.sp).copy(fontWeight = FontWeight.Medium),
        day = sans(30.sp),
        reading = sans(27.5.sp, 42.sp),
        talk = sans(27.5.sp, 39.sp),
        small = sans(24.sp, 34.sp),
        note = sans(24.sp, 33.sp),
        oneRow = 72.dp,
        twoRows = 102.dp,
        threeRows = 142.dp,
        widestPanel = 312.dp
    )

internal val LocalSizes = staticCompositionLocalOf<Sizes> { error("A screen draws inside Page") }

/** The sizes of the [Page] being drawn, Normal or Larger. */
val sizes: Sizes
    @Composable @ReadOnlyComposable
    get() = LocalSizes.current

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
