package io.github.glw907.semaphone.dialer.state

import android.content.ComponentName
import android.content.Intent
import android.net.Uri
import android.os.Binder
import android.os.Bundle
import android.os.IBinder
import android.os.ParcelUuid
import android.telecom.Call
import android.telecom.CallEndpoint
import android.telecom.DisconnectCause
import android.telecom.InCallService
import android.telecom.PhoneAccountHandle
import android.telecom.PhoneAccountSuggestion
import android.telecom.TelecomManager
import android.telecom.VideoProfile
import java.lang.reflect.Proxy
import java.util.UUID
import org.robolectric.shadows.ShadowLooper

/**
 * Stands in for the system's half of Telecom, and talks to [service] through the binder that the
 * real one uses. Its names are LineageOS's own, and an app can't see them, so it finds each one as
 * it runs.
 */
internal class FakeTelecom(private val service: InCallService) {
    /** What the service asked of Telecom, as in "disconnectCall TC@1". */
    val asked = mutableListOf<String>()
    private val binder: IBinder = checkNotNull(service.onBind(Intent())) { "The start failed" }

    init {
        tell("setInCallAdapter", adapter())
    }

    private fun adapter(): Any {
        val type = Class.forName("com.android.internal.telecom.IInCallAdapter")
        return Proxy.newProxyInstance(type.classLoader, arrayOf(type)) { _, method, arguments ->
            asked += (listOf(method.name) + arguments.orEmpty()).joinToString(" ")
            null
        }
    }

    /** Calls [method] of the service's binder, and waits until the service has acted on it. */
    fun tell(method: String, vararg arguments: Any?) {
        binder.javaClass.methods
            .single { it.name == method && it.parameterCount == arguments.size }
            .apply { isAccessible = true }
            .invoke(binder, *arguments)
        ShadowLooper.idleMainLooper()
    }

    fun adds(call: Wire) = tell("addCall", call.parcelable())

    fun updates(call: Wire) = tell("updateCall", call.parcelable())

    fun unbinds() {
        service.onUnbind(Intent())
        ShadowLooper.idleMainLooper()
    }

    fun offers(vararg places: CallEndpoint) =
        tell("onAvailableCallEndpointsChanged", places.toList())
}

/** One call as Telecom sends it. */
internal data class Wire(
    val id: String,
    val state: Int,
    val name: String? = null,
    val number: String? = "+19075550142",
    val presentation: Int = TelecomManager.PRESENTATION_ALLOWED,
    val incoming: Boolean = true,
    val capabilities: Int = 0,
    val extras: Bundle = Bundle(),
    val intentExtras: Bundle = Bundle(),
    val cause: DisconnectCause? = null,
    val video: CarrierVideo? = null
) {
    fun parcelable(): Any {
        val type = Class.forName("android.telecom.ParcelableCall\$ParcelableCallBuilder")
        val builder = type.getConstructor().newInstance()

        fun set(field: String, value: Any?) {
            type.methods.single { it.name == "set$field" }.invoke(builder, value)
        }
        set("Id", id)
        set("State", state)
        set("ContactDisplayName", name)
        set("Handle", number?.let { Uri.fromParts("tel", it, null) })
        set("HandlePresentation", presentation)
        set(
            "CallDirection",
            if (incoming) Call.Details.DIRECTION_INCOMING else Call.Details.DIRECTION_OUTGOING
        )
        set("Capabilities", capabilities)
        set("Extras", extras)
        set("IntentExtras", intentExtras)
        set("DisconnectCause", cause)
        set("IsVideoCallProviderChanged", video != null)
        set("VideoCallProvider", video?.provider)
        set("CannedSmsResponses", emptyList<String>())
        set("ChildCallIds", emptyList<String>())
        set("ConferenceableCallIds", emptyList<String>())
        return type.getMethod("createParcelableCall").invoke(builder)
    }
}

/** The carrier's half of a call that can have pictures. */
internal class CarrierVideo {
    /** What the phone answered, as `VideoProfile.STATE_*`. */
    val answers = mutableListOf<Int>()
    private val binder = Binder()
    private var phone: IBinder? = null

    val provider: Any = Class.forName("com.android.internal.telecom.IVideoProvider").let { type ->
        Proxy.newProxyInstance(type.classLoader, arrayOf(type)) { _, method, arguments ->
            if (method.name == "addVideoCallback") phone = arguments[0] as IBinder
            if (method.name == "sendSessionModifyResponse") {
                answers += (arguments[0] as VideoProfile).videoState
            }
            if (method.name == "asBinder") binder else null
        }
    }

    /** The other person asks for pictures. */
    fun asks() {
        val phone = checkNotNull(phone) { "Nobody listens" }
        phone.javaClass.methods.single { it.name == "receiveSessionModifyRequest" }
            .apply { isAccessible = true }
            .invoke(phone, VideoProfile(VideoProfile.STATE_BIDIRECTIONAL))
        ShadowLooper.idleMainLooper()
    }
}

/** One of the phone's lines, as a second card gives it. */
internal fun line(id: String) = PhoneAccountHandle(ComponentName("phone", "Lines"), id)

/** What comes with a call that waits to be told which of [lines] to use. */
internal fun offering(vararg lines: PhoneAccountHandle) = Bundle().apply {
    val offered = lines.map {
        PhoneAccountSuggestion(it, PhoneAccountSuggestion.REASON_NONE, false)
    }
    putParcelableArrayList(Call.EXTRA_SUGGESTED_PHONE_ACCOUNTS, ArrayList(offered))
}

/** A place for the sound, such as the speaker. */
internal fun endpoint(name: String, type: Int) =
    CallEndpoint(name, type, ParcelUuid(UUID.randomUUID()))
