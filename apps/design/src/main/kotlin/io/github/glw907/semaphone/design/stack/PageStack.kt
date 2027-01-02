package io.github.glw907.semaphone.design.stack

import androidx.activity.compose.BackHandler
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import io.github.glw907.semaphone.design.PreviewPage
import io.github.glw907.semaphone.design.Times
import io.github.glw907.semaphone.design.frames.PlainPage

/**
 * The pages of one activity. It draws the last of [stack], and fades when that changes. Back takes
 * the last page off. Each page keeps its saved state and its ViewModels until it leaves the stack.
 * A page that is fading out takes no touch, so a double tap never opens the same page twice. A new
 * page takes touches as it fades in. After Back, the page below takes none until the fade ends,
 * because the page that leaves is still on top.
 *
 * It goes inside a `Page`, and each key in the stack names one page:
 *
 * ```
 * @Serializable
 * data object Cities : NavKey
 *
 * @Serializable
 * data class City(val name: String) : NavKey
 *
 * val stack = rememberPageStack(Cities)
 * Page {
 *     PageStack(stack) { key ->
 *         when (key) {
 *             Cities -> CitiesScreen(onOpen = { name -> stack.add(City(name)) })
 *             is City -> CityScreen(key.name)
 *             else -> error("No page for $key")
 *         }
 *     }
 * }
 * ```
 *
 * @param stack the keys of the open pages, the first page first. It is never empty, and no key is
 * in it twice. It is a list that Compose watches: [rememberPageStack], or a remembered
 * `mutableStateListOf` in an app with one page.
 * @param onBackAtFirst what Back does when one page is left. With none, LineageOS finishes the
 * activity, or only puts it out of sight when the home screen opened it as an app.
 * @param page draws the page that a key names.
 */
// The stack is a list that Compose watches, and Back changes it here.
@Suppress("ktlint:compose:mutable-params-check")
@Composable
fun <T : Any> PageStack(
    stack: MutableList<T>,
    modifier: Modifier = Modifier,
    onBackAtFirst: (() -> Unit)? = null,
    page: @Composable (T) -> Unit
) {
    // NavDisplay takes no Back at one page. This comes before the pages, so that a page's own
    // handler goes first.
    BackHandler(enabled = onBackAtFirst != null && stack.size == 1) { onBackAtFirst?.invoke() }
    NavDisplay(
        backStack = stack,
        modifier = modifier,
        // A second Back can arrive before the first is drawn, and an empty stack throws.
        onBack = { if (stack.size > 1) stack.removeAt(stack.lastIndex) },
        entryDecorators =
            listOf(
                // The ViewModels' state is saved through the first, so the order matters.
                rememberSaveableStateHolderNavEntryDecorator(),
                rememberViewModelStoreNavEntryDecorator()
            ),
        transitionSpec = { pageFade() },
        popTransitionSpec = { pageFade() },
        predictivePopTransitionSpec = { pageFade() }
    ) { key ->
        NavEntry(key) {
            Box(
                Modifier.touchableWhenLast(stack, key),
                propagateMinConstraints = true
            ) { page(key) }
        }
    }
}

/** Drops each touch that arrives while [key] isn't the last of [stack], before the page sees it. */
private fun <T : Any> Modifier.touchableWhenLast(stack: List<T>, key: T) =
    pointerInput(stack, key) {
        awaitPointerEventScope {
            while (true) {
                val event = awaitPointerEvent(PointerEventPass.Initial)
                if (stack.lastOrNull() != key) event.changes.forEach { it.consume() }
            }
        }
    }

/**
 * A stack for [PageStack] that starts at [first]. It comes back as it was after LineageOS ends the
 * app and the person returns to it, so each key is a `@Serializable` `data object` or `data class`.
 * A page's state is kept under its key's text, and the text of a plain class or object changes, so
 * the page would lose its state. Saving a key whose class is `private` throws, so make it
 * `internal`.
 *
 * @param above the pages already open over [first], for an app opened at a deeper page. Back walks
 * up through them.
 */
@Composable
fun rememberPageStack(first: NavKey, vararg above: NavKey): MutableList<NavKey> =
    rememberNavBackStack(first, *above)

private fun pageFade(): ContentTransform =
    fadeIn(tween(Times.FADE)) togetherWith fadeOut(tween(Times.FADE))

@Composable
private fun PageStackPreviewPage(dark: Boolean) = PreviewPage(dark) {
    PageStack(remember { mutableStateListOf("Cities", "Lisbon") }) { PlainPage(it) {} }
}

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun PageStackPreview() = PageStackPreviewPage(dark = false)

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun PageStackNightPreview() = PageStackPreviewPage(dark = true)
