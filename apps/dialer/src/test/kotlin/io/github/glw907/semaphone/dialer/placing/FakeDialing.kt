package io.github.glw907.semaphone.dialer.placing

/** Keeps what it was asked to do. [works] says whether LineageOS takes it. */
internal class FakeDialing : Dialing {
    var emergency: Boolean? = false
    var works = true
    val asked = mutableListOf<Asked>()

    override fun isEmergency(number: String) = emergency

    override fun place(number: String, line: Line?) = keep(Asked.Call(number, line))

    override fun placeToMailbox(line: Line?) = keep(Asked.Mailbox(line))

    override fun runSimPin(code: String, line: Line?) = keep(Asked.SimPin(code, line))

    override fun runSecret(digits: String) = keep(Asked.Secret(digits))

    override fun showRegulatory() = keep(Asked.Regulatory)

    private fun keep(one: Asked): Boolean {
        asked += one
        return works
    }
}

internal sealed interface Asked {
    data class Call(val number: String, val line: Line?) : Asked

    data class Mailbox(val line: Line?) : Asked

    data class SimPin(val code: String, val line: Line?) : Asked

    data class Secret(val digits: String) : Asked

    data object Regulatory : Asked
}
