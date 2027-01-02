package io.github.glw907.semaphone.design.choices

import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.TraversableNode
import androidx.compose.ui.node.TraversableNode.Companion.TraverseDescendantsAction
import androidx.compose.ui.node.traverseDescendants
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.relocation.bringIntoView
import kotlinx.coroutines.launch

/** Lets the page find this line by [showsFailedLine] when [status] says that it has failed. */
internal fun Modifier.foundOnFailure(status: LineStatus) = this then FailedLineElement(status)

/**
 * Scrolls to the first line that has failed, each time [tries] goes up. A line never scrolls the
 * page by itself, because it can fail long after its tap, while a finger is on its way elsewhere.
 */
internal fun Modifier.showsFailedLine(tries: Int) = this then TriesElement(tries)

private data class FailedLineElement(val status: LineStatus) :
    ModifierNodeElement<FailedLineNode>() {
    override fun create() = FailedLineNode(status)

    override fun update(node: FailedLineNode) {
        node.status = status
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "foundOnFailure"
        properties["status"] = status
    }
}

private class FailedLineNode(var status: LineStatus) :
    Modifier.Node(),
    TraversableNode {
    override val traverseKey get() = FailedLineKey
}

private data object FailedLineKey

private data class TriesElement(val tries: Int) : ModifierNodeElement<TriesNode>() {
    override fun create() = TriesNode(tries)

    override fun update(node: TriesNode) = node.change(tries)

    override fun InspectorInfo.inspectableProperties() {
        name = "showsFailedLine"
        properties["tries"] = tries
    }
}

private class TriesNode(private var tries: Int) : Modifier.Node() {
    fun change(new: Int) {
        if (new == tries) return
        tries = new
        coroutineScope.launch {
            // By then each line knows what the tap did to it, and its note has its place.
            withFrameNanos {}
            firstFailed()?.bringIntoView()
        }
    }

    private fun firstFailed(): FailedLineNode? {
        var found: FailedLineNode? = null
        traverseDescendants(FailedLineKey) { line ->
            if (line is FailedLineNode && line.status is LineStatus.Failed) {
                found = line
                TraverseDescendantsAction.CancelTraversal
            } else {
                TraverseDescendantsAction.ContinueTraversal
            }
        }
        return found
    }
}
