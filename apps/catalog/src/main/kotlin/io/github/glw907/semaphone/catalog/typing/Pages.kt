package io.github.glw907.semaphone.catalog.typing

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation3.runtime.NavKey
import io.github.glw907.semaphone.catalog.CatalogPage
import io.github.glw907.semaphone.design.PreviewPage
import io.github.glw907.semaphone.design.choices.ChoicesPage
import io.github.glw907.semaphone.design.choices.Group
import io.github.glw907.semaphone.design.choices.OpenLine
import io.github.glw907.semaphone.design.frames.Corner
import io.github.glw907.semaphone.design.frames.PlainPage
import io.github.glw907.semaphone.design.lists.OneLine
import io.github.glw907.semaphone.design.stack.PageStack
import io.github.glw907.semaphone.design.stack.rememberPageStack
import io.github.glw907.semaphone.design.typing.BackAsks
import io.github.glw907.semaphone.design.typing.FindPage
import io.github.glw907.semaphone.design.typing.LeaveQuestionPage
import io.github.glw907.semaphone.design.typing.TypedLine
import io.github.glw907.semaphone.design.typing.TypingPage
import kotlinx.serialization.Serializable

internal val typingPages =
    listOf(
        CatalogPage("Typed line") { Lines() },
        CatalogPage("Typing, empty") { CityTyping() },
        CatalogPage("Typing a name") { NameTyping("Elizabeth Montgomery") },
        CatalogPage("Typing, sent") { ReportTyping() },
        CatalogPage("Typing, a mistake") { CafeTyping() },
        CatalogPage("Typing a secret") { SecretTyping() },
        CatalogPage("Finding a name") { Finding("") },
        CatalogPage("Finding, a few") { Finding("el") },
        CatalogPage("Finding, nobody") { Finding("quent") },
        CatalogPage("Leaving with changes") { NameOnAStack() },
        CatalogPage("Leave without saving?") { LeaveQuestionPage(onLeave = {}, onCancel = {}) }
    )

/** Each state of the line, one under another. An app has one line to a page. */
@Composable
internal fun Lines() = PlainPage("Typed line") {
    TypedState("", ghost = "Find a name")
    TypedState("Elizabeth Montgomery")
    TypedState("The alarm was quiet", note = "This is public. Leave out names.")
    TypedState("blueberry", note = "That password is wrong.", mistake = true)
    TypedState("blueberry7", secret = true)
}

@Composable
private fun TypedState(
    first: String,
    ghost: String? = null,
    note: String? = null,
    mistake: Boolean = false,
    secret: Boolean = false
) {
    var text by rememberSaveable { mutableStateOf(first) }
    TypedLine(
        text,
        onType = { text = it },
        ghost = ghost,
        note = note,
        mistake = mistake,
        secret = secret
    )
}

@Composable
internal fun CityTyping() {
    var text by rememberSaveable { mutableStateOf("") }
    TypingPage(
        "Another city",
        text,
        onType = { text = it },
        yes = Corner("Add", onTap = {}),
        ghost = "City"
    )
}

@Composable
internal fun NameTyping(first: String) {
    var text by rememberSaveable { mutableStateOf(first) }
    TypingPage("Name", text, onType = { text = it }, yes = Corner("Save", onTap = {}))
}

/** A tap sends it, and the word then waits for good. */
@Composable
internal fun ReportTyping(sent: Boolean = true) {
    var text by rememberSaveable { mutableStateOf("The alarm was quiet") }
    var isSent by rememberSaveable { mutableStateOf(sent) }
    TypingPage(
        "Report a problem",
        text,
        onType = { text = it },
        yes = Corner(if (isSent) "Sending…" else "Send", { isSent = true }, waiting = isSent),
        note = "This is public. Leave out names."
    )
}

@Composable
internal fun CafeTyping() {
    var text by rememberSaveable { mutableStateOf("blueberry7") }
    TypingPage(
        "Birch Street Cafe",
        text,
        onType = { text = it },
        yes = Corner("Join", onTap = {}),
        note = "Couldn't join. Check the password.",
        mistake = true
    )
}

/** The password is made up, so it can be kept in the page's saved state. */
@Composable
internal fun SecretTyping() {
    var text by rememberSaveable { mutableStateOf("blueberry7") }
    TypingPage(
        "Mail password",
        text,
        onType = { text = it },
        yes = Corner("Next", onTap = {}),
        secret = true
    )
}

@Composable
internal fun Finding(first: String) {
    var text by rememberSaveable { mutableStateOf(first) }
    val found = People.filter { it.contains(text, ignoreCase = true) }
    FindPage(
        "Write",
        text,
        onType = { text = it },
        ghost = "Find a name",
        empty = "Nobody in Contacts has that name.".takeIf { found.isEmpty() }
    ) {
        entries(found, key = { it }) { OneLine(it, onTap = {}) }
    }
}

private val People =
    listOf(
        "Anna",
        "Ben Whitaker",
        "Christopher Vandenberg",
        "Dr. Okafor",
        "Elizabeth Montgomery-Hale",
        "Frank",
        "Grace Lindqvist",
        "Harbor Dental",
        "Joan",
        "Marcus",
        "Nell Abara",
        "Omar",
        "Rosa Ibarra",
        "Sam"
    )

@Serializable
internal data object AlarmKey : NavKey

@Serializable
internal data object NameKey : NavKey

@Serializable
internal data object LeaveKey : NavKey

/** An alarm, the page that types its name, and the question that Back asks there. */
@Composable
internal fun NameOnAStack() {
    val stack = rememberPageStack(AlarmKey, NameKey)
    PageStack(stack) { key ->
        when (key) {
            AlarmKey ->
                ChoicesPage("Alarm") {
                    Group { OpenLine("Name", onTap = { stack.add(NameKey) }, note = SAVED_NAME) }
                }

            NameKey -> {
                var name by rememberSaveable { mutableStateOf(SAVED_NAME) }
                BackAsks(
                    changed = name != SAVED_NAME,
                    onAsk = { if (LeaveKey !in stack) stack.add(LeaveKey) }
                )
                TypingPage(
                    "Name",
                    name,
                    onType = { name = it },
                    yes = Corner("Save", onTap = { stack.remove(NameKey) })
                )
            }

            LeaveKey ->
                LeaveQuestionPage(
                    onLeave = { stack.removeAll(setOf(NameKey, LeaveKey)) },
                    onCancel = { stack.remove(LeaveKey) }
                )

            else -> error("No page for $key")
        }
    }
}

private const val SAVED_NAME = "Work"

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun LinesPreview() = PreviewPage(dark = false) { Lines() }

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun SecretTypingNightPreview() = PreviewPage(dark = true, larger = true) { SecretTyping() }
