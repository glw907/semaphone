package io.github.glw907.semaphone.design.frames

import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEvent
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.PointerInputModifierNode
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.unit.IntSize
import io.github.glw907.semaphone.design.Times
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Keeps every touch from what is inside for the first [Times.TAP_GUARD] that it is shown. It goes
 * on a page that opens by itself, where a finger already on its way down would answer a call. A
 * finger that came down in that time does nothing until it lifts.
 *
 * ```
 * PlainPage("Anna", Modifier.tapGuard()) { ... }
 * ```
 *
 * A screen reader's taps still count, because a person makes one only after hearing the page.
 */
internal fun Modifier.tapGuard() = this then TapGuardElement

private data object TapGuardElement : ModifierNodeElement<TapGuardNode>() {
    override fun create() = TapGuardNode()

    override fun update(node: TapGuardNode) = Unit

    override fun InspectorInfo.inspectableProperties() {
        name = "tapGuard"
    }
}

private class TapGuardNode :
    Modifier.Node(),
    PointerInputModifierNode {
    private var isNew = true

    /** Whether a finger that came down while the page was new is still on it. */
    private var isHeld = false

    override fun onAttach() {
        isNew = true
        isHeld = false
        coroutineScope.launch {
            delay(Times.TAP_GUARD.toLong())
            isNew = false
        }
    }

    override fun onPointerEvent(
        pointerEvent: PointerEvent,
        pass: PointerEventPass,
        bounds: IntSize
    ) {
        // The first pass reaches this page before anything inside it.
        if (pass != PointerEventPass.Initial || !(isNew || isHeld)) return
        pointerEvent.changes.forEach { it.consume() }
        isHeld = pointerEvent.changes.any { it.pressed }
    }

    override fun onCancelPointerInput() {
        isHeld = false
    }
}
