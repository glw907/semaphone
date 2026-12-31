package io.github.glw907.semaphone.design

import androidx.compose.foundation.IndicationNodeFactory
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.node.DelegatableNode
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.invalidateDraw
import kotlinx.coroutines.launch

/** A faint tint over a row for as long as it is pressed, at once and with no ripple. */
internal data class PressTint(private val color: Color) : IndicationNodeFactory {
    override fun create(interactionSource: InteractionSource): DelegatableNode =
        PressTintNode(interactionSource, color)
}

private class PressTintNode(private val interactions: InteractionSource, private val color: Color) :
    Modifier.Node(),
    DrawModifierNode {
    private var press: PressInteraction.Press? = null
        set(value) {
            field = value
            invalidateDraw()
        }

    override fun onAttach() {
        coroutineScope.launch {
            interactions.interactions.collect { interaction ->
                when (interaction) {
                    is PressInteraction.Press -> press = interaction
                    is PressInteraction.Release -> if (interaction.press == press) press = null
                    is PressInteraction.Cancel -> if (interaction.press == press) press = null
                }
            }
        }
    }

    override fun ContentDrawScope.draw() {
        if (press != null) drawRect(color)
        drawContent()
    }
}
