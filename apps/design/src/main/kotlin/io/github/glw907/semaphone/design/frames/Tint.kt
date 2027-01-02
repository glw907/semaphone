package io.github.glw907.semaphone.design.frames

import androidx.compose.foundation.IndicationNodeFactory
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.node.DelegatableNode
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.invalidateDraw
import io.github.glw907.semaphone.design.Times
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * A faint tint behind what is pressed, with no ripple. It stays at least [Times.TINT], so that a
 * quick tap shows.
 */
internal data class Tint(private val color: Color) : IndicationNodeFactory {
    override fun create(interactionSource: InteractionSource): DelegatableNode =
        TintNode(interactionSource, color)
}

private class TintNode(private val interactions: InteractionSource, private val color: Color) :
    Modifier.Node(),
    DrawModifierNode {
    private var isShown = false
        set(value) {
            field = value
            invalidateDraw()
        }

    override fun onAttach() {
        isShown = false
        coroutineScope.launch {
            var shortestStay: Job? = null
            var hiding: Job? = null
            // Compose makes this node on the first press, just before it tells of that press. An
            // operator such as collectLatest would start to listen too late to hear it.
            interactions.interactions.collect { interaction ->
                when (interaction) {
                    is PressInteraction.Press -> {
                        hiding?.cancel()
                        isShown = true
                        shortestStay = launch { delay(Times.TINT.toLong()) }
                    }

                    is PressInteraction.Release, is PressInteraction.Cancel -> {
                        hiding =
                            launch {
                                shortestStay?.join()
                                isShown = false
                            }
                    }
                }
            }
        }
    }

    override fun ContentDrawScope.draw() {
        if (isShown) drawRect(color)
        drawContent()
    }
}
