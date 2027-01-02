package io.github.glw907.semaphone.dialer.recents

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavKey
import io.github.glw907.semaphone.dialer.ToDial
import kotlinx.serialization.Serializable

/** The pages of this package. */
internal sealed interface RecentsKey : NavKey {
    /** The first page of Phone. */
    @Serializable
    data object Recents : RecentsKey

    @Serializable
    data object Call : RecentsKey

    @Serializable
    data object FindName : RecentsKey

    @Serializable
    data object Keypad : RecentsKey

    @Serializable
    data object Voicemail : RecentsKey
}

/** @param toDial what another app wants in the keypad. */
@Composable
internal fun RecentsPages(
    key: RecentsKey,
    toDial: ToDial?,
    onOpen: (NavKey) -> Unit,
    onClose: () -> Unit
) {
    when (key) {
        RecentsKey.Recents -> RecentsScreen(onOpen)
        RecentsKey.Call -> CallScreen(onOpen)
        RecentsKey.FindName -> FindNameScreen(onOpen)
        RecentsKey.Keypad -> KeypadScreen(toDial, onClose)
        RecentsKey.Voicemail -> VoicemailScreen()
    }
}
