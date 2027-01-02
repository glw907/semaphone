package io.github.glw907.semaphone.design

import android.graphics.RectF
import androidx.compose.foundation.LocalOverscrollFactory
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp

/**
 * The page every screen sits in. It fills the display with the background and keeps [content] above
 * the navigation bar and the keyboard. Text has one of two sizes, whatever Android's text size is.
 *
 * It adds no side margin, because a row can be tapped across the whole width. Each part insets its
 * words by [PageMargin].
 *
 * ```
 * setContent { Page { CitiesScreen() } }
 * ```
 *
 * Each of the other parameters follows the phone, and the parts in [content] read what it was given
 * through [colors], [sizes], [cameraHole], and [keyboardHeight]. A preview sets them, through
 * [PreviewPage].
 *
 * @param larger draws with the larger of the two sizes.
 * @param cameraHole the middle of the camera's hole, from the display's top left corner. It is null
 * on a display with no hole.
 * @param keyboard how much of the page the keyboard covers, from the display's foot.
 */
@Composable
fun Page(
    modifier: Modifier = Modifier,
    dark: Boolean = isSystemInDarkTheme(),
    larger: Boolean = LocalDensity.current.fontScale > 1f,
    cameraHole: DpOffset? = displayCameraHole(),
    keyboard: Dp = WindowInsets.ime.asPaddingValues().calculateBottomPadding(),
    content: @Composable BoxScope.() -> Unit
) {
    CompositionLocalProvider(
        LocalColors provides if (dark) DarkColors else LightColors,
        LocalSizes provides if (larger) LargerSizes else NormalSizes,
        LocalCameraHole provides cameraHole,
        LocalKeyboardHeight provides keyboard,
        LocalDensity provides Density(LocalDensity.current.density, fontScale = 1f),
        // A list stops at its end without stretching.
        LocalOverscrollFactory provides null
    ) {
        Box(
            modifier
                .fillMaxSize()
                .background(colors.background)
                // The keyboard's height takes in the bar below it, so the two don't add up.
                .windowInsetsPadding(
                    WindowInsets.navigationBars.union(WindowInsets(bottom = keyboard))
                ),
            content = content
        )
    }
}

private val LocalCameraHole = compositionLocalOf<DpOffset?> { error("A screen draws inside Page") }

// The height changes with each frame while the keyboard moves. What is on the page is composed
// again only where it reads this.
private val LocalKeyboardHeight = compositionLocalOf<Dp> { error("A screen draws inside Page") }

/** The middle of the camera's hole, as the [Page] being drawn was given it. */
internal val cameraHole: DpOffset?
    @Composable @ReadOnlyComposable
    get() = LocalCameraHole.current

/** How much the keyboard covers of the [Page] being drawn. The page's content is above it. */
internal val keyboardHeight: Dp
    @Composable @ReadOnlyComposable
    get() = LocalKeyboardHeight.current

@Composable
private fun displayCameraHole(): DpOffset? {
    val view = LocalView.current
    val density = LocalDensity.current
    // A turned display has its hole elsewhere.
    val configuration = LocalConfiguration.current
    return remember(view, density, configuration) {
        // The cutout's rectangle reaches the display's edge. Only its path is the hole's shape.
        view.display?.cutout?.cutoutPath?.let { path ->
            val hole = RectF()
            path.computeBounds(hole, true)
            with(density) { DpOffset(hole.centerX().toDp(), hole.centerY().toDp()) }
        }
    }
}

/**
 * A [Page] for a preview, which has no phone to follow. It leaves the room that the phone's
 * navigation bar takes, or [keyboard] when that is taller, and puts the camera's hole where the
 * drawings have it. A page that is typed on passes [DrawnKeyboard].
 */
@Composable
fun PreviewPage(
    dark: Boolean,
    modifier: Modifier = Modifier,
    larger: Boolean = false,
    keyboard: Dp = 0.dp,
    content: @Composable BoxScope.() -> Unit
) {
    Page(modifier, dark, larger, DrawnCameraHole, keyboard) {
        Box(
            Modifier
                .fillMaxSize()
                // Page has left room for the keyboard, so this adds only what the bar lacks.
                .windowInsetsPadding(WindowInsets(bottom = NavigationBarHeight)),
            content = content
        )
    }
}

/** The height of the keyboard in the drawings, for a preview of a page that is typed on. */
val DrawnKeyboard: Dp = 314.dp

private val DrawnCameraHole = DpOffset(205.5.dp, 29.5.dp)

/** Android's own height for a bar with three buttons. */
private val NavigationBarHeight = 48.dp
