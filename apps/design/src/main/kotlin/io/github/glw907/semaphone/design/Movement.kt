package io.github.glw907.semaphone.design

import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween

/** A finger this fast, each second, is flicking the page. */
val FlickSpeed = Times.Flick

/** How many milliseconds a page takes to go [part] of its way, from 0 to 1. */
fun moveTime(part: Float): Int = (Times.SETTLE * part)
    .toInt()
    .coerceAtLeast(Times.SHORTEST_MOVE)

/** The movement of a page that has [part] of its way to go. It starts fast and slows to a stop. */
fun movement(part: Float): FiniteAnimationSpec<Float> =
    tween(moveTime(part), easing = LinearOutSlowInEasing)
