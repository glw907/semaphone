package io.github.glw907.semaphone.catalog.talk

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.tooling.preview.Preview
import io.github.glw907.semaphone.catalog.CatalogPage
import io.github.glw907.semaphone.design.PreviewPage
import io.github.glw907.semaphone.design.reading.samplePicture
import io.github.glw907.semaphone.design.talk.ConversationPage
import io.github.glw907.semaphone.design.talk.Turn

internal val talkPages =
    listOf(
        CatalogPage("Two people") { TwoPeople() },
        CatalogPage("A group") { Group() },
        CatalogPage("A picture, and not sent") { PictureAndNotSent() },
        CatalogPage("Typing") { Typing() },
        CatalogPage("A longer message") { LongMessage() },
        CatalogPage("A short talk") { ShortTalk() }
    )

/** A conversation that takes what is typed. "Send" adds it as the newest turn. */
@Composable
private fun Conversation(
    title: String,
    opening: List<Turn>,
    typed: String = "",
    onTitle: (() -> Unit)? = {}
) {
    var turns by remember { mutableStateOf(opening) }
    var text by rememberSaveable { mutableStateOf(typed) }
    ConversationPage(
        title,
        turns,
        text,
        onType = { text = it },
        onSend = {
            turns = turns + Turn.Mine(text.trim())
            text = ""
        },
        onTitle = onTitle,
        ghost = "Write",
        onTurn = {}
    )
}

private val anna =
    listOf(
        Turn.Time("Friday at 5:30 PM"),
        Turn.Mine("Is the cabin free this weekend?"),
        Turn.Theirs(null, "It is. We are going up Saturday morning."),
        Turn.Theirs(null, "Are you still coming Saturday?"),
        Turn.Mine("Yes, around ten"),
        Turn.Theirs(null, "Bring the blue cooler if you can find it"),
        Turn.Time("Today at 2:08 PM"),
        Turn.Mine("Found it. It was in the shed"),
        Turn.Theirs(null, "Do you want to ride together? I can pick you up on the way"),
        Turn.Mine("That would be great")
    )

@Composable
internal fun TwoPeople() = Conversation("Anna", anna)

@Composable
internal fun Group() = Conversation(
    "Ben and 3 others",
    listOf(
        Turn.Mine("Does anyone have a ladder I could borrow?"),
        Turn.Theirs("Ben", "How tall?"),
        Turn.Theirs("Joan", "Two stories. I can bring the short one back if that helps"),
        Turn.Time("Today at 12:58 PM"),
        Turn.Mine("I have one. Come by after four"),
        Turn.Theirs("Joan", "You're a lifesaver\nI can bring the ladder back Sunday")
    )
)

@Composable
internal fun PictureAndNotSent() = Conversation(
    "Marcus",
    listOf(
        Turn.Mine("Here's the ladder, it's the tall one"),
        Turn.Sent(samplePicture(0), mine = true),
        Turn.Time("Today at 2:40 PM"),
        Turn.Theirs(null, "Perfect. Can you be at the harbor by three?"),
        Turn.Mine("On my way", notSent = true)
    )
)

@Composable
internal fun Typing() = Conversation("Anna", anna, typed = "See you then")

@Composable
internal fun LongMessage() = Conversation("Anna", anna, typed = LONG_MESSAGE)

@Composable
internal fun ShortTalk() = Conversation(
    "Anna",
    listOf(
        Turn.Time("Sunday at 4:15 PM"),
        Turn.Theirs(null, "Did you find the ladder?"),
        Turn.Mine("It's behind the shed")
    ),
    onTitle = null
)

internal const val LONG_MESSAGE =
    "The long one is at the cabin, and the short one is behind the shed. " +
        "I can bring either of them over on Saturday if somebody helps me to tie it down. " +
        "Tell me which one"

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun TwoPeoplePreview() = PreviewPage(dark = false) { TwoPeople() }

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun TwoPeopleNightPreview() = PreviewPage(dark = true, larger = true) { TwoPeople() }

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun GroupPreview() = PreviewPage(dark = false) { Group() }

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun GroupNightPreview() = PreviewPage(dark = true, larger = true) { Group() }

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun PictureAndNotSentPreview() = PreviewPage(dark = false) { PictureAndNotSent() }

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun PictureAndNotSentNightPreview() = PreviewPage(dark = true, larger = true) {
    PictureAndNotSent()
}

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun TypingPreview() = PreviewPage(dark = false) { Typing() }

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun TypingNightPreview() = PreviewPage(dark = true, larger = true) { Typing() }

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun LongMessagePreview() = PreviewPage(dark = false) { LongMessage() }

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun LongMessageNightPreview() = PreviewPage(dark = true, larger = true) { LongMessage() }

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun ShortTalkPreview() = PreviewPage(dark = false) { ShortTalk() }

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun ShortTalkNightPreview() = PreviewPage(dark = true, larger = true) { ShortTalk() }
