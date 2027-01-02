package io.github.glw907.semaphone.design

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp

/** Shippori Mincho, for the time, app names, and page titles. */
private val Serif = FontFamily(Font(R.font.shippori_mincho))

/** Zen Kaku Gothic New, for everything else. */
private val Sans =
    FontFamily(Font(R.font.zen_kaku), Font(R.font.zen_kaku_medium, FontWeight.Medium))

/** Centers text in its line, first and last lines included, as the drawings do. */
private val Centered =
    LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None)

/** Words in the sans, on the typeface's natural line when the rules give no [line]. */
internal fun sans(
    size: TextUnit,
    line: TextUnit = TextUnit.Unspecified,
    weight: FontWeight? = null
) = TextStyle(
    fontFamily = Sans,
    fontSize = size,
    fontWeight = weight,
    lineHeight = line,
    lineHeightStyle = Centered
)

internal val TimeStyle =
    TextStyle(
        fontFamily = Serif,
        fontSize = 144.sp,
        lineHeight = 144.sp,
        // Tight, because a line shorter than the typeface's natural one is otherwise padded out.
        lineHeightStyle =
            LineHeightStyle(
                LineHeightStyle.Alignment.Center,
                LineHeightStyle.Trim.Both,
                LineHeightStyle.Mode.Tight
            )
    )
val DateStyle =
    TextStyle(
        fontFamily = Sans,
        fontSize = 25.sp,
        lineHeight = 35.sp,
        lineHeightStyle = Centered
    )

/** What the first screen says under the date, about something that is on. */
val UnderDateStyle = DateStyle.copy(fontWeight = FontWeight.Medium)
val BatteryStyle = TextStyle(fontFamily = Sans, fontSize = 20.sp)

/** An app's name on the first screen. */
val AppNameStyle = TextStyle(fontFamily = Serif, fontSize = 48.sp)

/** The word "More", on the first screen and as the title of the page it opens. */
internal val MoreStyle =
    TextStyle(
        fontFamily = Sans,
        fontSize = 28.sp,
        lineHeight = 57.sp,
        lineHeightStyle = Centered
    )

/** A settings page's title. [SettingsPage] sets it on its line. */
internal val TitleStyle = TextStyle(fontFamily = Serif, fontSize = 48.sp)

/** A title wider than [TitleWidest]. */
internal val LongTitleStyle = TitleStyle.copy(fontSize = 40.sp)

/** The name of a line on a settings page. */
internal val LineNameStyle = TextStyle(fontFamily = Sans, fontSize = 34.sp)

/** The word at the right of a line on a settings page. */
internal val LineWordStyle = TextStyle(fontFamily = Sans, fontSize = 23.sp)

/** What a person types on a settings page. */
internal val TypedStyle =
    TextStyle(
        fontFamily = Sans,
        fontSize = 28.sp,
        lineHeight = 42.sp,
        lineHeightStyle = Centered
    )

/** The note under a line on a settings page. */
internal val NoteStyle = TextStyle(fontFamily = Sans, fontSize = 20.sp)

/** An app's name in the list under More. */
val ListNameStyle = TextStyle(fontFamily = Serif, fontSize = 30.sp)
