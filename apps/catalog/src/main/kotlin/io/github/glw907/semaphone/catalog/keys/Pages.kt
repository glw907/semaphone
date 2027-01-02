package io.github.glw907.semaphone.catalog.keys

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.glw907.semaphone.catalog.CatalogPage
import io.github.glw907.semaphone.design.PreviewPage
import io.github.glw907.semaphone.design.frames.Corner
import io.github.glw907.semaphone.design.frames.PlainPage
import io.github.glw907.semaphone.design.keys.Key
import io.github.glw907.semaphone.design.keys.KeyGrid
import io.github.glw907.semaphone.design.keys.KeypadPage
import io.github.glw907.semaphone.design.keys.PinPage
import io.github.glw907.semaphone.design.keys.TimeEntry
import io.github.glw907.semaphone.design.keys.TimePage
import java.time.LocalTime

internal val keysPages =
    listOf(
        CatalogPage("Keys") { Keys() },
        CatalogPage("Keypad, empty") { Keypad("") },
        CatalogPage("Keypad, a number") { Keypad("(907) 555-01") },
        CatalogPage("PIN, empty") { Pin(0) },
        CatalogPage("PIN, three typed") { Pin(3) },
        CatalogPage("PIN, wrong") { Pin(3, mistake = "That's not it. Try again.") },
        CatalogPage("Time, empty") { Time("Time", start = null) },
        CatalogPage("Time, typed") { Time("Time", LocalTime.of(7, 30)) },
        CatalogPage("Time, can't be right") { Time("Ends", LocalTime.of(8, 30), Start) }
    )

/** Digits, then digits with words, then four columns. Everything is lighter that can't be used. */
@Composable
internal fun Keys() = PlainPage("Keys") {
    Column {
        KeyGrid(listOf(Key("1"), Key("2"), Key("3", isOn = false)), columns = 3, onKey = {})
        KeyGrid(listOf(Key("Clear"), Key("0"), Key("Undo", isOn = false)), columns = 3, onKey = {})
        KeyGrid(CalculatorKeys, columns = 4, onKey = {}, Modifier.padding(top = 30.dp))
    }
}

private val CalculatorKeys =
    listOf(
        Key("7"),
        Key("8"),
        Key("9"),
        Key("÷", "divided by"),
        Key("."),
        Key("="),
        Key("+"),
        Key("Clear"),
        Key("("),
        Key(")"),
        Key("Undo")
    )

@Composable
internal fun Keypad(start: String) {
    var number by remember { mutableStateOf(start) }
    KeypadPage(
        number,
        onKey = { number += it },
        yes = Corner("Call", onTap = {}),
        no = Corner("Undo", onTap = { number = number.dropLast(1) }).takeIf { number.isNotEmpty() }
    )
}

@Composable
internal fun Pin(start: Int, mistake: String? = null) {
    var typed by remember { mutableIntStateOf(start) }
    PinPage(
        "PIN",
        typed,
        onKey = { typed++ },
        onErase = { typed-- },
        mistake = mistake
    )
}

/** Picks a time. One that comes before [earliest] can't be right. */
@Composable
internal fun Time(title: String, start: LocalTime?, earliest: LocalTime = LocalTime.MIDNIGHT) {
    var entry by remember { mutableStateOf(TimeEntry(start, is24Hour = false)) }
    val isTooEarly = entry.time?.isBefore(earliest) == true
    TimePage(
        title,
        entry.text,
        entry.half,
        if (isTooEarly) "That's before it starts." else entry.says,
        entry.next,
        onKey = { entry = entry.type(it) },
        onErase = { entry = entry.erase() }.takeIf { entry.canErase },
        onHalf = { entry = entry.turnHalf() },
        save = entry.time?.let { Corner("Save", onTap = {}) },
        mistake = isTooEarly
    )
}

private val Start = LocalTime.of(9, 30)

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun KeysPreview() = PreviewPage(dark = false) { Keys() }

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun PinPreview() = PreviewPage(dark = true) { Pin(3) }

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun TimePreview() = PreviewPage(dark = true, larger = true) {
    Time("Ends", LocalTime.of(8, 30), Start)
}
