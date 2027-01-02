package io.github.glw907.semaphone.dialer.state

import android.telecom.CallEndpoint
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/** Where the sound of the calls goes, for the pages. Telecom has one place for all of them. */
internal interface CallSound {
    val now: StateFlow<Sound>

    fun mute(on: Boolean)

    /** Off takes the sound back to the ear. */
    fun speaker(on: Boolean)

    fun moveTo(place: Place)
}

/**
 * @param places every place there is, in the order of the page. Telecom may name none at first.
 * @param chosen where the sound is, or null until Telecom says.
 */
internal data class Sound(
    val places: List<Place> = emptyList(),
    val chosen: Place? = null,
    val muted: Boolean = false
) {
    val onSpeaker get() = chosen?.kind == Place.Kind.SPEAKER

    /** Whether there is more to choose from than the ear and the speaker. */
    val hasChoice get() = (places + listOfNotNull(chosen)).any { it.kind == Place.Kind.DEVICE }

    /** Whether a call is held to the ear. Until Telecom says otherwise, a phone starts there. */
    val atEar get() = chosen == null || chosen.kind == Place.Kind.EAR
}

/** One place for the sound, by the name the page gives it. */
internal data class Place(val name: String, val kind: Kind, val endpoint: CallEndpoint) {
    enum class Kind { DEVICE, EAR, SPEAKER }
}

/** Whether the ear sensor should darken the screen. A second call may ring meanwhile. */
internal fun earDarkens(calls: List<OneCall>, sound: Sound) =
    sound.atEar && calls.any { !it.isRinging && it.stage != Stage.ENDED }

/** What is asked of Telecom about sound. It may refuse, and then says nothing new. */
internal interface SoundRequests {
    fun mute(on: Boolean)

    fun moveTo(endpoint: CallEndpoint)
}

/** Turns Telecom's endpoints into places. It changes only by what Telecom reports. */
internal class ReportedSound(private val requests: SoundRequests) : CallSound {
    private val state = MutableStateFlow(Sound())
    override val now: StateFlow<Sound> = state

    fun available(endpoints: List<CallEndpoint>) {
        val places = endpoints.map(::placeOf).sortedBy(Place::kind)
        state.value = state.value.copy(places = places)
    }

    fun chosen(endpoint: CallEndpoint) {
        state.value = state.value.copy(chosen = placeOf(endpoint))
    }

    fun muted(on: Boolean) {
        state.value = state.value.copy(muted = on)
    }

    override fun mute(on: Boolean) = requests.mute(on)

    override fun speaker(on: Boolean) {
        val wanted = if (on) Place.Kind.SPEAKER else Place.Kind.EAR
        now.value.places.find { it.kind == wanted }?.let(::moveTo)
    }

    /** A headset that was unplugged while the page was up is no place any more. */
    override fun moveTo(place: Place) {
        if (place in now.value.places) requests.moveTo(place.endpoint)
    }
}

private fun placeOf(endpoint: CallEndpoint): Place {
    val name = endpoint.endpointName.toString()
    return when (endpoint.endpointType) {
        CallEndpoint.TYPE_EARPIECE -> Place("At your ear", Place.Kind.EAR, endpoint)

        CallEndpoint.TYPE_SPEAKER -> Place("Speaker", Place.Kind.SPEAKER, endpoint)

        CallEndpoint.TYPE_WIRED_HEADSET -> Place("Headphones", Place.Kind.DEVICE, endpoint)

        CallEndpoint.TYPE_BLUETOOTH ->
            Place(name.ifBlank { "Bluetooth" }, Place.Kind.DEVICE, endpoint)

        else -> Place(name.ifBlank { "Another device" }, Place.Kind.DEVICE, endpoint)
    }
}
