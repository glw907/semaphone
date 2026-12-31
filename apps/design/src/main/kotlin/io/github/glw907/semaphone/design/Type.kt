package io.github.glw907.semaphone.design

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.sp

/** Shippori Mincho, for the time, app names, and page titles. */
private val Serif = FontFamily(Font(R.font.shippori_mincho))

/** Zen Kaku Gothic New, for everything else. */
private val Sans =
    FontFamily(Font(R.font.zen_kaku), Font(R.font.zen_kaku_medium, FontWeight.Medium))

/** Centers text in its line, first and last lines included, as the drawings do. */
private val Centered =
    LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None)

internal val TimeStyle =
    TextStyle(
        fontFamily = Serif,
        fontSize = 144.sp
    )
val DateStyle =
    TextStyle(
        fontFamily = Sans,
        fontSize = 25.sp,
        lineHeight = 35.sp,
        lineHeightStyle = Centered
    )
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

val TitleStyle = TextStyle(fontFamily = Serif, fontSize = 48.sp, lineHeight = 57.sp)

/** An app's name in the list under More. */
val ListNameStyle = TextStyle(fontFamily = Serif, fontSize = 38.sp)
