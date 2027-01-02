package io.github.glw907.semaphone.dialer.person

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

/** The pages of this package. An `entry` is a person, a number, or the hidden callers. */
internal sealed interface PersonKey : NavKey {
    @Serializable
    data class Person(val entry: String) : PersonKey

    @Serializable
    data class AllCalls(val entry: String) : PersonKey

    @Serializable
    data class Block(val entry: String) : PersonKey

    @Serializable
    data object BlockedNumbers : PersonKey
}

@Composable
internal fun PersonPages(key: PersonKey, onOpen: (NavKey) -> Unit, onClose: () -> Unit) {
    when (key) {
        is PersonKey.Person -> PersonScreen(key.entry, onOpen)
        is PersonKey.AllCalls -> AllCallsScreen(key.entry)
        is PersonKey.Block -> BlockScreen(key.entry, onClose)
        PersonKey.BlockedNumbers -> BlockedNumbersScreen()
    }
}
