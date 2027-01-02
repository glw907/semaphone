package io.github.glw907.semaphone.catalog.frames

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.glw907.semaphone.design.ink.Picture
import io.github.glw907.semaphone.design.ink.savedPicture
import org.junit.Assert.assertEquals

/** Reads the page [name] at normal size, then at Larger. */
internal fun atBothSizes(name: String, measure: (Picture, isLarger: Boolean) -> Unit) {
    measure(savedPicture("$name-light"), false)
    measure(savedPicture("$name-dark-larger"), true)
}

/** Checks a place measured in a picture against the rule, to half a dp. */
internal fun assertNear(what: String, rule: Dp, measured: Dp) =
    assertEquals(what, rule.value, measured.value, 0.5f)

/** Where the parts of a plain page start: half a line over the first line's middle, at 170. */
internal fun partsTop(isLarger: Boolean): Dp = if (isLarger) 134.dp else 140.dp
