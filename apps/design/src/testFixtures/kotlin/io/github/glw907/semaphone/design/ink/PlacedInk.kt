package io.github.glw907.semaphone.design.ink

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.paddingFromBaseline
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.glw907.semaphone.design.AppNameStyle
import io.github.glw907.semaphone.design.PageMargin
import io.github.glw907.semaphone.design.sizes

/** Text put at places that the catalog's `InkMeasuresTest` knows. It has no tails and ends flat. */
@Suppress("ktlint:compose:modifier-missing-check")
@Composable
fun PlacedInk() {
    Box {
        Clock("2:29", Modifier.paddingFromBaseline(top = 211.dp))
        Box(Modifier.fillMaxWidth().padding(horizontal = PageMargin)) {
            InkText(
                "Exit",
                sizes.small,
                Modifier.align(Alignment.TopEnd).paddingFromBaseline(top = 301.dp),
                edge = InkEdge.Right
            )
            InkText(
                "Kitchen table and the small chairs in the hall",
                sizes.name,
                Modifier.paddingFromBaseline(top = 401.dp),
                maxLines = 2
            )
            InkText(
                "Weather\nin the hall",
                sizes.name,
                Modifier.align(Alignment.TopEnd).paddingFromBaseline(top = 553.dp),
                edge = InkEdge.Right,
                maxLines = 2
            )
            InkText("Calendar", AppNameStyle, Modifier.paddingFromBaseline(top = 681.dp))
            InkText("7:00", AppNameStyle, Modifier.paddingFromBaseline(top = 751.dp))
            InkText("\uD83C\uDF89", sizes.name, Modifier.paddingFromBaseline(top = 821.dp))
            InkText(
                "Party \uD83C\uDF89",
                sizes.name,
                Modifier.align(Alignment.TopEnd).paddingFromBaseline(top = 821.dp),
                edge = InkEdge.Right
            )
        }
    }
}
