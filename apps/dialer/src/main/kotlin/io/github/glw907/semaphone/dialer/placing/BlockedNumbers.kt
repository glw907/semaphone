package io.github.glw907.semaphone.dialer.placing

import kotlinx.coroutines.flow.Flow

/** The numbers that LineageOS turns away. */
internal interface BlockedNumbers {
    /**
     * Sends the numbers at once as LineageOS holds them, newest first, then again at each change.
     * It sends null when they can't be read.
     */
    val all: Flow<List<String>?>

    /**
     * Sends at once whether [number] is blocked, however it is written, then each change. It sends
     * null when that can't be read.
     */
    fun isBlocked(number: String): Flow<Boolean?>

    /**
     * Blocks [number] with its country code. It is safe to repeat. Text that holds a letter is
     * refused, because its letters would turn into someone else's number.
     */
    suspend fun block(number: String): Blocking

    /** Unblocks [number], however it was written when it was blocked. */
    suspend fun unblock(number: String): Blocking
}

/** What came of a request. The page shows [sentence], and nothing when it is null. */
internal enum class Blocking(val sentence: String?) {
    DONE(null),
    NOT_A_NUMBER("That isn't a phone number, so it can't be blocked."),
    NOT_MAIN_USER("Only the phone's main user can block a number."),
    NOT_ALLOWED("The phone refused to change its blocked numbers. Restart it and try again.")
}
