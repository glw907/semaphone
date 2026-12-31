package io.github.glw907.semaphone.phone

import android.app.Notification
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

/** Which apps have a missed call, a voicemail, or an unread text. */
interface MissedMarks {
    /** Sends the marked packages at once, then again each time one gains or loses its mark. */
    val packages: Flow<Set<String>>
}

/**
 * The marks [MissedListener] finds. None show until Slauncher is allowed to read notifications,
 * which the laptop tool does.
 */
class PhoneMissedMarks : MissedMarks {
    override val packages: Flow<Set<String>> = markedPackages
}

/** Shared by the whole process, because Android starts the listener and never hands it over. */
internal val markedPackages = MutableStateFlow(emptySet<String>())

/** The parts of a notification that say whether it is a missed call or a text. */
data class Notice(val packageName: String, val channel: String?, val category: String?)

/**
 * The app that [notice] marks, or null when it is no missed call, voicemail, or text. A mail or a
 * message in another chat app marks nothing. A voicemail marks the app that handles calls.
 *
 * The two apps are looked up only for a notification that could be one, because Android takes about
 * ten calls to find them and other apps post often.
 *
 * @param callApp finds the package that handles calls, null on a phone with none.
 * @param textApp finds the package that handles texts, null on a phone with none.
 */
fun markedPackage(notice: Notice, callApp: () -> String?, textApp: () -> String?): String? = when {
    notice.packageName == ANDROID_CALLS ->
        if (notice.channel == ANDROID_MISSED_CALLS) callApp() else null

    notice.packageName == ANDROID_PHONE ->
        if (notice.channel == ANDROID_VOICEMAIL) callApp() else null

    notice.category == Notification.CATEGORY_MESSAGE ->
        notice.packageName.takeIf { it == textApp() }

    notice.category == Notification.CATEGORY_MISSED_CALL ||
        notice.channel == LINEAGE_MISSED_CALLS ||
        notice.channel?.startsWith(LINEAGE_VOICEMAIL) == true ->
        notice.packageName.takeIf { it == callApp() }

    else -> null
}

/** The app each notification marks, by the notification's key. */
internal class MarksByKey {
    private val marks = mutableMapOf<String, String>()

    /** The marked apps. Two notifications can mark one app, and it stays until both have gone. */
    val packages: Set<String> get() = marks.values.toSet()

    /** Takes the place of the last one with this [key], which can lose its mark by it. */
    fun post(key: String, marked: String?) {
        if (marked == null) marks.remove(key) else marks[key] = marked
    }

    fun remove(key: String) {
        marks.remove(key)
    }

    fun clear() = marks.clear()
}

/** LineageOS's Phone app sets no category, so its channel is the only sign of a missed call. */
private const val LINEAGE_MISSED_CALLS = "phone_missed_call"

/** The part of Android that reports a missed call itself when the Phone app doesn't. */
private const val ANDROID_CALLS = "com.android.server.telecom"
private const val ANDROID_MISSED_CALLS = "TelecomMissedCalls"

/** LineageOS's Phone app has a voicemail channel for each line, all starting like this. */
private const val LINEAGE_VOICEMAIL = "phone_voicemail"

/** The part of Android that reports a voicemail itself when the Phone app doesn't. */
private const val ANDROID_PHONE = "com.android.phone"
private const val ANDROID_VOICEMAIL = "voiceMail"
