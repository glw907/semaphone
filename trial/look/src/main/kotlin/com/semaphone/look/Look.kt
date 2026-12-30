package com.semaphone.look

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val Background = Color(0xFF151310)
val Track = Color(0xFF3A3632)
val MainText = Color(0xFFE5E2DF)
val SecondaryText = Color(0xFFAEABA6)
val Wisteria = Color(0xFFC3AED4)
val Ochre = Color(0xFFD3B178)

val Serif = FontFamily(Font(R.font.shippori_mincho))
val Sans =
  FontFamily(Font(R.font.zen_kaku), Font(R.font.zen_kaku_medium, FontWeight.Medium))

val TimeStyle = TextStyle(MainText, 62.sp, fontFamily = Serif)
val AppNameStyle = TextStyle(MainText, 38.sp, fontFamily = Serif)
val TitleStyle = TextStyle(MainText, 38.sp, fontFamily = Serif)
val DateStyle = TextStyle(SecondaryText, 26.sp, fontFamily = Sans)
val MoreStyle = TextStyle(SecondaryText, 26.sp, fontFamily = Sans)
val RowStyle = TextStyle(MainText, 20.sp, fontFamily = Sans)
val DetailStyle = TextStyle(SecondaryText, 15.sp, FontWeight.Medium, fontFamily = Sans)

/** Fills the screen with the background and keeps [content] inside the page margins. */
@Composable
fun Page(content: @Composable () -> Unit) {
  Box(Modifier.fillMaxSize().background(Background).safeDrawingPadding().padding(horizontal = 28.dp)) {
    content()
  }
}

@Composable
fun Title(text: String) = Text(text, Modifier.padding(top = 24.dp, bottom = 18.dp), style = TitleStyle)
