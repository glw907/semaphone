package io.github.glw907.semaphone.design

import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween

private const val WHOLE_MOVE = 300
private const val SHORTEST_MOVE = 120

/** How many milliseconds a page takes to go [part] of its way, from 0 to 1. */
fun moveTime(part: Float): Int = (WHOLE_MOVE * part).toInt().coerceAtLeast(SHORTEST_MOVE)

/** The movement of a page that has [part] of its way to go. It starts fast and slows to a stop. */
fun movement(part: Float): FiniteAnimationSpec<Float> =
    tween(moveTime(part), easing = LinearOutSlowInEasing)
