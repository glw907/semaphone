package io.github.glw907.semaphone.design

import androidx.compose.foundation.LocalOverscrollFactory
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp

/**
 * The page every screen sits in. It fills the display with the background, keeps [content] above
 * the navigation bar, and holds text at one size whatever Android's text size is.
 *
 * It adds no side margin, because a row can be tapped across the whole width. A screen insets its
 * text by [PageMargin].
 *
 * @param dark follows the phone. A preview sets it, through [PreviewPage].
 */
@Composable
fun Page(
    modifier: Modifier = Modifier,
    dark: Boolean = isSystemInDarkTheme(),
    content: @Composable BoxScope.() -> Unit
) {
    CompositionLocalProvider(
        LocalColors provides if (dark) DarkColors else LightColors,
        LocalDensity provides Density(LocalDensity.current.density, fontScale = 1f),
        // A list stops at its end without stretching.
        LocalOverscrollFactory provides null
    ) {
        Box(
            modifier.fillMaxSize().background(colors.background).navigationBarsPadding(),
            content = content
        )
    }
}

/** A [Page] for a preview, which has no navigation bar, with the room the phone's bar takes. */
@Composable
fun PreviewPage(
    dark: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Page(modifier, dark) {
        Box(Modifier.fillMaxSize().padding(bottom = NavigationBarHeight), content = content)
    }
}

/** Android's own height for a bar with three buttons. */
private val NavigationBarHeight = 48.dp
