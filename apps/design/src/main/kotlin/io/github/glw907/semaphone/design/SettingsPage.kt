package io.github.glw907.semaphone.design

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics

/** A settings page inside a [Page]: its [title], and its [lines] from the top of the list down. */
@Composable
fun SettingsPage(
    title: String,
    modifier: Modifier = Modifier,
    lines: @Composable ColumnScope.() -> Unit
) {
    Box(modifier.fillMaxSize()) {
        EdgeText(
            title,
            TitleStyle,
            colors.mainText,
            Modifier
                .padding(start = PageMargin, top = TitleTop, end = PageMargin)
                .semantics { heading() }
        )
        Column(Modifier.fillMaxWidth().padding(top = ListTop), content = lines)
    }
}
