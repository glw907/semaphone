package io.github.glw907.semaphone.design

import androidx.compose.ui.unit.dp

/** How long each movement takes, in milliseconds, from the design rules' "Movement". */
internal object Times {
    /** One page or word fading into another. `res/anim` has it too, for a whole activity. */
    const val FADE = 150

    /** A page that a finger let go of, going the whole of its way. */
    const val SETTLE = 300

    /** The least that a page with only a little way to go takes. */
    const val SHORTEST_MOVE = 120

    /** The least that a pressed line stays tinted, so that a quick tap shows. */
    const val TINT = 100

    /** How long after a tap a second one is taken for the same tap. */
    const val TAP_GUARD = 1000

    /** How far a finger goes in a second when it flicks a page. */
    val Flick = 500.dp
}
