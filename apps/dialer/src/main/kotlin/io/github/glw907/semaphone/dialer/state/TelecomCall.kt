package io.github.glw907.semaphone.dialer.state

import android.os.Bundle
import android.telecom.Call
import android.telecom.Connection
import android.telecom.InCallService
import android.telecom.PhoneAccountHandle
import android.telecom.PhoneAccountSuggestion
import android.telecom.TelecomManager
import android.telecom.VideoProfile

/**
 * @param findCountry finds where a number without a country code belongs. It asks another process,
 * so it runs only for a caller with no name.
 */
internal class TelecomCall(private val call: Call, findCountry: () -> String) : PhoneCall {
    private val country by lazy(LazyThreadSafetyMode.NONE, findCountry)
    private var video: InCallService.VideoCall? = null
    private var read: Pair<Call.Details, Report>? = null

    /** Telecom makes new details for each change, so each is read once. */
    override val report: Report
        get() {
            val details = call.details
            read?.let { (from, report) -> if (from === details) return report }
            return reportOf(details) { country }.also { read = details to it }
        }

    override fun answer() = call.answer(VideoProfile.STATE_AUDIO_ONLY)

    override fun decline() = call.reject(Call.REJECT_REASON_DECLINED)

    override fun declineWithText(text: String) = call.reject(true, text)

    override fun disconnect() = call.disconnect()

    override fun hold() = call.hold()

    override fun unhold() = call.unhold()

    override fun startTone(key: Char) = call.playDtmfTone(key)

    override fun stopTone() = call.stopDtmfTone()

    override fun sendRest() = call.postDialContinue(true)

    override fun chooseLine(line: PhoneAccountHandle) = call.phoneAccountSelected(line, false)

    override fun refuseTyping(request: Int) = call.respondToRttRequest(request, false)

    /** Most calls have no pictures, and one can gain them, or lose them, at any time. */
    fun refuseVideo() {
        if (call.videoCall === video) return
        video = call.videoCall
        video?.let { it.registerCallback(SoundOnly(it)) }
    }
}

/**
 * Answers a wish for pictures in the middle of a call with the sound alone. Any profile here can be
 * null, because Telecom passes on what the carrier, or the app that carries the call, sent.
 */
internal class SoundOnly(private val video: InCallService.VideoCall) :
    InCallService.VideoCall.Callback() {
    override fun onSessionModifyRequestReceived(videoProfile: VideoProfile?) =
        video.sendSessionModifyResponse(VideoProfile(VideoProfile.STATE_AUDIO_ONLY))

    override fun onSessionModifyResponseReceived(
        status: Int,
        requestedProfile: VideoProfile?,
        responseProfile: VideoProfile?
    ) = Unit

    override fun onCallSessionEvent(event: Int) = Unit

    override fun onPeerDimensionsChanged(width: Int, height: Int) = Unit

    override fun onVideoQualityChanged(videoQuality: Int) = Unit

    override fun onCallDataUsageChanged(dataUsage: Long) = Unit

    override fun onCameraCapabilitiesChanged(capabilities: VideoProfile.CameraCapabilities?) = Unit
}

private fun reportOf(details: Call.Details, country: () -> String): Report {
    val presentation = details.handlePresentation
    val number = numberOf(presentation, details.handle)
    val name = details.contactDisplayName?.ifBlank { null }
        ?: number?.let { written(it, country()) }
    return Report(
        state = details.state,
        who = name ?: wordFor(presentation, details.handle),
        known = name != null,
        number = number,
        hidden = presentation == TelecomManager.PRESENTATION_RESTRICTED,
        incoming = details.callDirection != Call.Details.DIRECTION_OUTGOING,
        since = details.connectTimeMillis,
        canText = details.can(Call.Details.CAPABILITY_RESPOND_VIA_TEXT),
        canHold = details.can(Call.Details.CAPABILITY_HOLD),
        silenced = isSilenced(details.extras),
        endsLive = endsLive(details.extras),
        // Telecom writes the list when it asks. Before that, the app that placed the call can.
        lines = if (details.state == Call.STATE_SELECT_PHONE_ACCOUNT) {
            linesIn(details.intentExtras)
        } else {
            emptyList()
        },
        cause = details.disconnectCause
    )
}

/** Telecom marks a caller whose call it can't keep beside the live one. */
internal fun endsLive(extras: Bundle?) =
    extras?.getBoolean(Connection.EXTRA_ANSWERING_DROPS_FG_CALL, false) == true

/** The lines come in the order of the phone's own list of them, and Telecom prefers none. */
internal fun linesIn(extras: Bundle?): List<PhoneAccountHandle> = extras?.getParcelableArrayList(
    Call.EXTRA_SUGGESTED_PHONE_ACCOUNTS,
    PhoneAccountSuggestion::class.java
).orEmpty().map(PhoneAccountSuggestion::getPhoneAccountHandle)
