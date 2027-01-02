package io.github.glw907.semaphone.dialer.state

import android.telecom.CallEndpoint
import kotlinx.coroutines.flow.MutableStateFlow

/** Where the sound of the calls goes, as Telecom last said. The service writes it. */
internal class TelecomSound {
    val endpoint = MutableStateFlow<CallEndpoint?>(null)
    val endpoints = MutableStateFlow(emptyList<CallEndpoint>())
    val muted = MutableStateFlow(false)
}
