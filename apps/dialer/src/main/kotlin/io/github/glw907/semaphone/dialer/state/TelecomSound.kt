package io.github.glw907.semaphone.dialer.state

import android.telecom.CallEndpoint
import android.telecom.InCallService
import kotlinx.coroutines.flow.MutableStateFlow

/** Where the sound of the calls goes. The flows hold what Telecom last said, and it writes them. */
internal class TelecomSound(private val service: InCallService) {
    val endpoint = MutableStateFlow<CallEndpoint?>(null)
    val endpoints = MutableStateFlow(emptyList<CallEndpoint>())
    val muted = MutableStateFlow(false)

    fun mute(on: Boolean) = service.setMuted(on)
}
