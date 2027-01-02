package io.github.glw907.semaphone.dialer.state

import android.os.OutcomeReceiver
import android.telecom.CallEndpoint
import android.telecom.CallEndpointException
import android.telecom.InCallService
import android.util.Log
import io.github.glw907.semaphone.dialer.CallService

internal class TelecomSound(private val service: InCallService) : SoundRequests {
    override fun mute(on: Boolean) = service.setMuted(on)

    override fun moveTo(endpoint: CallEndpoint) =
        service.requestCallEndpointChange(endpoint, service.mainExecutor, Refusals)

    /** The page already shows where the sound is, so a refusal is only logged. */
    private object Refusals : OutcomeReceiver<Void, CallEndpointException> {
        override fun onResult(result: Void?) = Unit

        override fun onError(error: CallEndpointException) {
            Log.w(CallService.TAG, "The sound stayed where it was: code ${error.code}")
        }
    }
}
