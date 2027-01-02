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

/**
 * Scrolls the page to this line when it fails. It stays put when Back returns to a line that had
 * failed.
 */
internal fun Modifier.shownOnFailure(status: LineStatus) = this then FailedLineElement(status)

/**
 * Scrolls to the first line that has failed, each time [tries] goes up. A line that failed twice
 * with the same note hasn't changed, so it can't tell by itself that "Save" was tapped again.
 */
internal fun Modifier.showsFailedLine(tries: Int) = this then TriesElement(tries)

private data class FailedLineElement(val status: LineStatus) :
    ModifierNodeElement<FailedLineNode>() {
    override fun create() = FailedLineNode(status)

    override fun update(node: FailedLineNode) = node.change(status)

    override fun InspectorInfo.inspectableProperties() {
        name = "shownOnFailure"
        properties["status"] = status
    }
}

private class FailedLineNode(private var status: LineStatus) :
    Modifier.Node(),
    TraversableNode {
    override val traverseKey get() = FailedLineKey

    val hasFailed get() = status is LineStatus.Failed

    fun change(new: LineStatus) {
        if (new == status) return
        status = new
        if (!hasFailed) return
        coroutineScope.launch {
            // The note has its place only once this frame is laid out.
            withFrameNanos {}
            bringIntoView()
        }
    }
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
            // By then each line knows what this tap did to it.
            withFrameNanos {}
            firstFailed()?.bringIntoView()
        }
    }

    private fun firstFailed(): FailedLineNode? {
        var found: FailedLineNode? = null
        traverseDescendants(FailedLineKey) { line ->
            if (line is FailedLineNode && line.hasFailed) {
                found = line
                TraverseDescendantsAction.CancelTraversal
            } else {
                TraverseDescendantsAction.ContinueTraversal
            }
        }
        return found
    }
}
