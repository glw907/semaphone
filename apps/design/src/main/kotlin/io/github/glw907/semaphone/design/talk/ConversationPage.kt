package io.github.glw907.semaphone.design.talk

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.layout.layout
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.glw907.semaphone.design.PreviewPage
import io.github.glw907.semaphone.design.colors
import io.github.glw907.semaphone.design.frames.HeadTop
import io.github.glw907.semaphone.design.frames.Title
import io.github.glw907.semaphone.design.reading.MoreArrows
import io.github.glw907.semaphone.design.reading.SettleWhenStopped
import io.github.glw907.semaphone.design.reading.hidingAtRest
import io.github.glw907.semaphone.design.reading.settling
import io.github.glw907.semaphone.design.reading.untappableWhen
import kotlin.math.roundToInt

/**
 * A conversation with one person or a group, and the field to answer in. It opens at the newest
 * turn. A new one slides up from the foot, and leaves someone who has gone back to read where they
 * are. What doesn't fit whole fades out once the turns are still.
 *
 * ```
 * var text by rememberSaveable { mutableStateOf("") }
 * ConversationPage(
 *     "Anna",
 *     turns,
 *     text,
 *     onType = { text = it },
 *     onSend = { send(text) },
 *     ghost = "Write"
 * )
 * ```
 *
 * The caller keeps the words. Keep them with `rememberSaveable` or somewhere safer, so that Back or
 * a restart doesn't lose them, and make them empty once they are sent.
 *
 * @param turns oldest first.
 * @param onTitle opens the page that the title names.
 * @param ghost gray words in the empty field.
 * @param onTurn takes a turn that was tapped, such as one marked "Not sent". With none, no turn can
 * be tapped. A time never can.
 */
@Composable
fun ConversationPage(
    title: String,
    turns: List<Turn>,
    text: String,
    onType: (String) -> Unit,
    onSend: () -> Unit,
    modifier: Modifier = Modifier,
    onTitle: (() -> Unit)? = null,
    ghost: String? = null,
    onTurn: ((Turn) -> Unit)? = null,
    state: LazyListState = rememberLazyListState()
) {
    Column(modifier.fillMaxSize().padding(top = HeadTop)) {
        Title(title, onOpen = onTitle)
        Turns(title, turns, onTurn, state, Modifier.weight(1f).padding(top = SpaceOverTurns))
        MessageField(text, onType, onSend, ghost = ghost)
    }
}

@Composable
private fun Turns(
    title: String,
    turns: List<Turn>,
    onTurn: ((Turn) -> Unit)?,
    state: LazyListState,
    modifier: Modifier = Modifier
) {
    val currentTurns by rememberUpdatedState(turns)
    val linesOf = rememberLinesOf()
    val places =
        remember(state, linesOf) {
            TurnPlaces(state) { currentTurns.newest(it)?.let(linesOf) }
        }
    val arrivals = rememberArrivals(turns, state)
    val newest = remember(arrivals, turns) { arrivals.numberOfNewest(turns) }
    val isMoving = state.isScrollInProgress || arrivals.isSliding
    val hiding by hidingAtRest(isMoving)
    val background = colors.background
    SettleWhenStopped(state) { if (arrivals.isSliding) 0 else places.toNearest() }
    Box(modifier) {
        LazyColumn(
            Modifier.fillMaxSize().clipToBounds().drawWithContent {
                drawContent()
                // A new turn is drawn once before the page is told that it slides.
                val shown = places.shown(isMoving || arrivals.isSliding)
                val over = Size(size.width, size.height - shown.top)
                drawRect(background, Offset.Zero, over, hiding)
                val foot = Offset(0f, size.height - shown.foot)
                drawRect(background, foot, Size(size.width, shown.foot.toFloat()), hiding)
            }.layout { measurable, limits ->
                val list = measurable.measure(limits)
                // By now the list knows how high its new turns are.
                layout(list.width, list.height) { list.place(0, arrivals.drop.roundToInt()) }
            },
            state,
            reverseLayout = true,
            flingBehavior = settling(places)
        ) {
            // A row stays with its turn, and so do a finger and a screen reader.
            items(turns.size, key = { newest - it }) { index ->
                val turn = turns[turns.lastIndex - index]
                TurnRow(
                    turn,
                    other = title,
                    onTap = onTurn?.let { { it(turn) } },
                    Modifier.untappableWhen { hiding == 1f && !places.isShown(index) }
                )
            }
        }
        MoreArrows(
            up = state.canScrollForward,
            down = state.canScrollBackward,
            over = ArrowOverTurns
        )
    }
}

/** The turn in this place when the newest is 0. */
private fun List<Turn>.newest(index: Int) = getOrNull(lastIndex - index)

/** From the title to the space over the highest turn. */
private val SpaceOverTurns = 18.dp
private val ArrowOverTurns = 4.dp

private val Talk =
    listOf(
        Turn.Time("Sunday at 4:15 PM"),
        Turn.Theirs(who = null, "Did you find the ladder?"),
        Turn.Mine("It's behind the shed. The long one is at the cabin.")
    )

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun ConversationPagePreview() = PreviewPage(dark = false) {
    ConversationPage("Anna", Talk, text = "", onType = {}, onSend = {}, ghost = "Write")
}

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun ConversationPageNightPreview() = PreviewPage(dark = true, larger = true) {
    ConversationPage("Anna", Talk, text = "On my way", onType = {}, onSend = {}, onTitle = {})
}
