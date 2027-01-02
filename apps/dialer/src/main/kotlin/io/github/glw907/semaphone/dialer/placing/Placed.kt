package io.github.glw907.semaphone.dialer.placing

/** What came of asking for a call. */
internal sealed interface Placed {
    /** Telecom has the call, and the pages during a call say the rest. */
    data object Calling : Placed

    /** The number was a code, and LineageOS was given it and shows its own answer. */
    data object CodeRan : Placed

    /** The number was a code that does nothing here, so there is nothing to say. */
    data object NothingToDo : Placed
}

/** No call was placed. The page shows [sentence]. */
internal enum class NotPlaced(val sentence: String) : Placed {
    AIRPLANE_MODE("Airplane mode is on. Turn it off to call."),
    NO_SIGNAL("There is no signal here. Try again when there is."),
    NO_MAILBOX("This line has no voicemail number. Your carrier can add one."),
    NOT_A_NUMBER("That isn't a phone number. Check it and try again."),
    SAVED_CODE("That number holds a code. Type it on the keypad to call it."),
    CODE_FAILED("That code didn't work. Check it and try again."),
    NOT_ALLOWED("The phone refused the call. Restart the phone and try again.")
}
