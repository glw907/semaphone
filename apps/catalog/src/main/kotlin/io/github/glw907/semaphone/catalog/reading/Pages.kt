package io.github.glw907.semaphone.catalog.reading

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.tooling.preview.Preview
import io.github.glw907.semaphone.catalog.CatalogPage
import io.github.glw907.semaphone.design.PreviewPage
import io.github.glw907.semaphone.design.frames.Corner
import io.github.glw907.semaphone.design.frames.Gap
import io.github.glw907.semaphone.design.frames.Sentence
import io.github.glw907.semaphone.design.frames.Words
import io.github.glw907.semaphone.design.reading.Picture
import io.github.glw907.semaphone.design.reading.PicturePage
import io.github.glw907.semaphone.design.reading.PicturesPage
import io.github.glw907.semaphone.design.reading.TextPage
import io.github.glw907.semaphone.design.reading.WritingPage
import io.github.glw907.semaphone.design.reading.samplePicture

internal val readingPages =
    listOf(
        CatalogPage("Text, short") { ShortText() },
        CatalogPage("Text, long") { LongText() },
        CatalogPage("Writing") { Writing() },
        CatalogPage("Pictures, many") { Pictures(count = 30) },
        CatalogPage("Pictures, a few") { Pictures(count = 4) },
        CatalogPage("One picture") { OnePicture() }
    )

@Composable
internal fun ShortText() = TextPage(
    "Porch paint",
    listOf(
        "Two gallons, satin. The color is 4417, and the store on Fifth keeps the formula under " +
            "our name.",
        "Scrape the north rail first. It peeled last year because it was damp, so wait for two " +
            "dry days.",
        "Marcus has the long ladder until Sunday."
    ),
    yes = Corner("Edit", onTap = {})
) {
    Gap()
    Sentence("Changed Sunday")
}

@Composable
internal fun LongText() = TextPage("The cabin", CabinNote) {
    Gap()
    Sentence("Changed Sunday")
}

private val CabinNote =
    listOf(
        "Turn the power on first, at the gray box behind the door. The lights in the loft take " +
            "a minute.",
        "The water comes next. Close the two taps under the sink, then open the valve by the " +
            "pump a quarter turn. Listen for it to stop before you open it the rest of the way.",
        "Light the stove with the damper open. Birch is in the shed, and the dry pieces are at " +
            "the back.",
        "Look at the roof from the lake side. Rosa saw a loose sheet by the chimney last fall.",
        "The boat needs its plug, which hangs on the nail over the workbench. Check the oars for " +
            "cracks.",
        "Before you go to bed, bring the food in from the porch. A bear came up the steps twice " +
            "last year.",
        "Write down what ran out. Matches, lamp oil, and coffee never last the summer."
    )

@Composable
internal fun Writing() {
    var text by rememberSaveable { mutableStateOf(HALF_WRITTEN) }
    WritingPage("Porch paint", text, onType = { text = it }, yes = Corner("Save", onTap = {}))
}

private const val HALF_WRITTEN =
    "Two gallons, satin. The color is 4417, and the store on Fifth keeps the formula under our " +
        "name.\n\nScrape the north rail first. It peeled last year"

@Composable
internal fun Pictures(count: Int, onOpen: (Picture) -> Unit = {}) =
    PicturesPage("Photos", List(count) { samplePicture(it) }, onOpen)

@Composable
internal fun OnePicture() =
    PicturePage("Sunday", samplePicture(0), yes = Corner("Send", onTap = {})) {
        Words(listOf("From Anna, at 2:10 PM."))
    }

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun LongTextPreview() = PreviewPage(dark = false) { LongText() }

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun PicturesPreview() = PreviewPage(dark = false) { Pictures(count = 30) }

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun OnePicturePreview() = PreviewPage(dark = true, larger = true) { OnePicture() }
