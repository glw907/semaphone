package io.github.glw907.semaphone.design.choices

import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.TraversableNode
import androidx.compose.ui.node.TraversableNode.Companion.TraverseDescendantsAction
import androidx.compose.ui.node.findNearestAncestor
import androidx.compose.ui.node.traverseDescendants
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.relocation.bringIntoView
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * Tells the page when this line fails, so that the page scrolls to it. The page stays put when Back
 * returns to a line that had failed.
 */
internal fun Modifier.shownOnFailure(status: LineStatus) = this then FailedLineElement(status)

/**
 * Scrolls to the first line that has just failed. Each time [tries] goes up it scrolls to the first
 * that has failed at all, because a line that failed twice with the same note hasn't changed.
 *
 * Only the page scrolls. If each line asked for itself, the last of two would win.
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

    /** It failed, and the page hasn't looked yet. */
    var isNew = false

    fun change(new: LineStatus) {
        if (new == status) return
        status = new
        isNew = hasFailed
        if (isNew) (findNearestAncestor(PageKey) as? TriesNode)?.showFailedLine()
    }
}

private data object FailedLineKey

private data object PageKey

private data class TriesElement(val tries: Int) : ModifierNodeElement<TriesNode>() {
    override fun create() = TriesNode(tries)

    override fun update(node: TriesNode) = node.change(tries)

    override fun InspectorInfo.inspectableProperties() {
        name = "showsFailedLine"
        properties["tries"] = tries
    }
}

private class TriesNode(private var tries: Int) :
    Modifier.Node(),
    TraversableNode {
    override val traverseKey get() = PageKey

    private var hasTried = false
    private var look: Job? = null

    fun change(new: Int) {
        if (new == tries) return
        tries = new
        hasTried = true
        showFailedLine()
    }

    fun showFailedLine() {
        // What an earlier look had found gives way to what fails now.
        look?.cancel()
        look =
            coroutineScope.launch {
                // By then each line knows what the tap did to it, and its note has its place.
                withFrameNanos {}
                takeFirstFailed()?.bringIntoView()
            }
    }

    private fun takeFirstFailed(): FailedLineNode? {
        var found: FailedLineNode? = null
        traverseDescendants(FailedLineKey) { line ->
            if (line is FailedLineNode) {
                if (found == null && line.hasFailed && (hasTried || line.isNew)) found = line
                line.isNew = false
            }
            TraverseDescendantsAction.ContinueTraversal
        }
        hasTried = false
        return found
    }
}
