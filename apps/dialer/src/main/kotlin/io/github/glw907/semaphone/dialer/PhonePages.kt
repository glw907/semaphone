package io.github.glw907.semaphone.dialer

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.NavKey
import io.github.glw907.semaphone.design.stack.PageStack
import io.github.glw907.semaphone.design.stack.rememberPageStack
import io.github.glw907.semaphone.dialer.person.PersonKey
import io.github.glw907.semaphone.dialer.person.PersonPages
import io.github.glw907.semaphone.dialer.recents.RecentsKey
import io.github.glw907.semaphone.dialer.recents.RecentsPages

/**
 * The stack of the lists. Each package names its pages and draws them.
 *
 * @param toDial what another app wants in the keypad.
 */
@Composable
internal fun PhonePages(toDial: ToDial?, modifier: Modifier = Modifier) {
    val above = listOfNotNull(RecentsKey.Keypad.takeIf { toDial != null })
    val stack = rememberPageStack(RecentsKey.Recents, *above.toTypedArray<NavKey>())
    LaunchedEffect(toDial) {
        if (toDial != null && stack.last() != RecentsKey.Keypad) {
            stack.remove(RecentsKey.Keypad)
            stack.add(RecentsKey.Keypad)
        }
    }
    PageStack(stack, modifier) { key ->
        when (key) {
            is RecentsKey -> RecentsPages(key, toDial, onOpen = { stack.add(it) })
            is PersonKey -> PersonPages(key, onOpen = { stack.add(it) })
            else -> error("No page for $key")
        }
    }
}
