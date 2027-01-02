package io.github.glw907.semaphone.design.typing

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicSecureTextField
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldDecorator
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.TextObfuscationMode
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.foundation.text.selection.LocalTextSelectionColors
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.editableText
import androidx.compose.ui.semantics.inputText
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.glw907.semaphone.design.PageMargin
import io.github.glw907.semaphone.design.colors
import io.github.glw907.semaphone.design.frames.lineDp
import io.github.glw907.semaphone.design.ink.inkOf
import io.github.glw907.semaphone.design.ink.typefaceOf
import io.github.glw907.semaphone.design.reading.ToldWords
import io.github.glw907.semaphone.design.sizes

/**
 * One line of words being typed, over the thin line that shows where to type. A longer text slides
 * left under the cursor.
 *
 * @param name what a screen reader calls the field, along with what is typed there.
 * @param ghost gray words that say what to type. They are gone at the first letter.
 * @param secret shows and speaks a dot for each letter, the one just typed too.
 */
@Composable
internal fun TypedField(
    name: String?,
    text: String,
    onType: (String) -> Unit,
    ghost: String?,
    secret: Boolean,
    modifier: Modifier = Modifier
) {
    val style = sizes.name.copy(color = colors.mainText, fontWeight = FontWeight.Normal)
    val wisteria = colors.wisteria
    val cursor = SolidColor(wisteria)
    val typed = rememberTyped(text, secret)
    KeepInStep(typed, text, onType)
    val touches = remember { MutableInteractionSource() }
    val hasCursor by touches.collectIsFocusedAsState()
    val decorator = TextFieldDecorator { words ->
        Box(
            Modifier
                .fillMaxWidth()
                .height(FieldHeight)
                .ruledBelow()
                .semantics { if (name != null) this.text = AnnotatedString(name) }
        ) {
            val shown =
                when {
                    typed.text.isEmpty() -> ghost.orEmpty()
                    secret -> DOT
                    else -> typed.text
                }
            // A field can't place words by their ink, so the first letter's space comes off here.
            val start = PageMargin - spaceBefore(shown, style)
            val top = (WordsHeight - style.lineDp) / 2
            Box(Modifier.padding(start = start, top = top, end = PageMargin)) {
                if (ghost != null && typed.text.isEmpty()) {
                    Ghost(ghost, style, hasCursor, isSpoken = ghost != name)
                }
                words()
            }
        }
    }
    val field = modifier.fillMaxWidth()
    CompositionLocalProvider(
        LocalTextSelectionColors provides
            TextSelectionColors(wisteria, wisteria.copy(alpha = 0.4f))
    ) {
        if (secret) {
            BasicSecureTextField(
                typed,
                field.semantics {
                    // The field gives its real letters here, and only its picture is dots.
                    val dots = AnnotatedString(DOT.repeat(typed.text.length))
                    inputText = dots
                    editableText = dots
                },
                inputTransformation = WithoutLineBreaks,
                textStyle = style,
                interactionSource = touches,
                cursorBrush = cursor,
                decorator = decorator,
                textObfuscationMode = TextObfuscationMode.Hidden
            )
        } else {
            BasicTextField(
                typed,
                field,
                inputTransformation = WithoutLineBreaks,
                textStyle = style,
                interactionSource = touches,
                keyboardOptions = KeyboardOptions(KeyboardCapitalization.Sentences),
                lineLimits = TextFieldLineLimits.SingleLine,
                cursorBrush = cursor,
                decorator = decorator
            )
        }
    }
}

/** Pasted words can hold a line break, which the field would keep and never show. */
private val WithoutLineBreaks = InputTransformation {
    for (breaks in LineBreaks.findAll(toString()).toList().asReversed()) {
        val end = breaks.range.last + 1
        replace(breaks.range.first, end, if (end == length) "" else " ")
    }
}

private val LineBreaks = Regex("[\\r\\n]+")

/** The ghost is spoken only when it isn't what the field is called already. */
@Composable
private fun Ghost(words: String, style: TextStyle, besideCursor: Boolean, isSpoken: Boolean) =
    BasicText(
        words,
        Modifier
            .padding(start = if (besideCursor) SpaceForCursor else 0.dp)
            .then(if (isSpoken) Modifier else Modifier.clearAndSetSemantics {}),
        style.copy(color = colors.faintText),
        maxLines = 1
    )

/**
 * The field's state, which starts with [text]. A secret one isn't saved with the page's state,
 * because that could write a password to the phone's storage. What keeps it is up to the caller.
 */
@Composable
private fun rememberTyped(text: String, secret: Boolean): TextFieldState =
    if (secret) remember { TextFieldState(text) } else rememberTextFieldState(text)

/**
 * Tells the caller what is typed, and takes in a [text] that the caller changes itself. The field
 * can be some letters ahead of [text], so a [text] that only repeats what was typed is left.
 */
@Composable
private fun KeepInStep(typed: TextFieldState, text: String, onType: (String) -> Unit) {
    val currentOnType by rememberUpdatedState(onType)
    // What a page comes back with can be older than [text], so it starts from the field's words.
    val told = remember(typed) { ToldWords(typed.text.toString()) }
    LaunchedEffect(typed, text) {
        if (told.isNew(text)) typed.setTextAndPlaceCursorAtEnd(text)
    }
    LaunchedEffect(typed) {
        snapshotFlow { typed.text.toString() }.collect { words ->
            if (told.tell(words)) currentOnType(words)
        }
    }
}

/** Draws the thin line at the foot of the field, from margin to margin. */
@Composable
private fun Modifier.ruledBelow(): Modifier {
    val color = colors.arrow
    return drawBehind {
        val margin = PageMargin.toPx()
        // In whole pixels, because a part of one shows as a blur.
        val thick = RuleThickness.roundToPx().toFloat()
        drawRect(
            color,
            Offset(margin, size.height - thick),
            Size(size.width - 2 * margin, thick)
        )
    }
}

/**
 * The space before the ink of the first letter of [words]. A space typed first is kept. Only the
 * first letter is measured, so a long text costs nothing more for each letter typed.
 */
@Composable
private fun spaceBefore(words: CharSequence, style: TextStyle): Dp {
    if (words.isEmpty() || words.first().isWhitespace()) return 0.dp
    val typeface = typefaceOf(style)
    // An emoji is two characters long.
    val first = words.take(Character.charCount(Character.codePointAt(words, 0))).toString()
    val share = remember(typeface, first) { inkOf(first, typeface).left }
    return with(LocalDensity.current) { (style.fontSize * share).toDp() }
}

private const val DOT = "\u2022"

/** From the top of the field to the foot of the thin line, all of which can be tapped. */
internal val FieldHeight = 48.dp

/** The part of the field that the words are in the middle of, at both sizes. */
private val WordsHeight = 42.dp
private val RuleThickness = 1.dp

/** Keeps the ghost's first letter clear of the cursor, which stands at the margin. */
private val SpaceForCursor = 6.dp
