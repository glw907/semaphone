package io.github.glw907.semaphone.slauncher

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.glw907.semaphone.design.Page
import io.github.glw907.semaphone.design.PageMargin
import io.github.glw907.semaphone.design.TimeStyle
import io.github.glw907.semaphone.design.colors

@Composable
fun FirstScreen(time: String, modifier: Modifier = Modifier) {
    BasicText(
        time,
        modifier.padding(start = PageMargin, top = 72.dp),
        style = TimeStyle.copy(color = colors.mainText),
        softWrap = false
    )
}

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun FirstScreenPreview() = Page(dark = false) { FirstScreen(time = "2:29") }

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun FirstScreenNightPreview() = Page(dark = true) { FirstScreen(time = "9:40") }
