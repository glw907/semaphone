package io.github.glw907.semaphone.probe

import io.github.glw907.semaphone.probe.Outcome.Failed
import io.github.glw907.semaphone.probe.Outcome.Ok
import io.github.glw907.semaphone.probe.Outcome.Skipped

/**
 * Writes to a [setting] the value it already has, which shows whether the phone allows the write and
 * changes nothing.
 *
 * A second line, `NAME.restore`, says whether the first value is there at the end. A setting with no
 * value is left alone, because a write would create it.
 */
class Rewrite(override val name: String, private val setting: Setting) : Call {
    override fun make(phone: Phone, line: Line) {
        var restored: Outcome? = null
        val written = attempt {
            val first = phone.setting(setting)
                ?: return@attempt Skipped("it has no value yet, and a write would create one")
            try {
                write(phone, first)
            } finally {
                restored = attempt { restore(phone, first) }
            }
        }
        line(name, written)
        restored?.let { line("$name.restore", if (it is Ok) it else Failed(it.detail)) }
    }

    private fun write(phone: Phone, first: String) = when {
        !phone.writeSetting(setting, first) -> Failed("not-written")
        phone.setting(setting) != first -> Failed("differs")
        else -> Ok("same")
    }

    private fun restore(phone: Phone, first: String): Outcome {
        if (holds { phone.setting(setting) == first }) return Ok("same")
        phone.writeSetting(setting, first)
        return if (phone.setting(setting) == first) Ok("written-back") else Failed("differs")
    }
}
