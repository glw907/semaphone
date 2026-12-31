package io.github.glw907.semaphone.probe

import android.provider.BlockedNumberContract
import android.provider.BlockedNumberContract.BlockedNumbers
import android.provider.CallLog
import io.github.glw907.semaphone.probe.Outcome.Failed
import io.github.glw907.semaphone.probe.Outcome.Ok
import io.github.glw907.semaphone.probe.Outcome.Refused
import java.time.Instant

/** How the value of every made-up item starts, so that nobody could own one. */
const val MADE_UP = "semaphone-probe-"

/**
 * An item the app may add, and then remove by the id the phone gave it.
 *
 * Nothing but [add] makes an id, and nothing but [remove] deletes.
 */
interface Item<Id : Any> {
    /** The new item's id, or null when the phone added nothing. */
    fun add(phone: Phone, value: String): Id?

    /** Tries what else the item can show. False when the phone wouldn't. */
    fun use(phone: Phone, id: Id): Boolean = true

    /** The value of the item with this [id] now, or null when it has none or more than one. */
    fun read(phone: Phone, id: Id): String?

    /** False when nothing was removed. */
    fun remove(phone: Phone, id: Id): Boolean
}

/**
 * Adds a made-up [item], tries it, and removes it.
 *
 * The item is read back before the delete, which is made only when it holds the made-up value. An
 * item that may still be there is named in the line by its id, so that a person can remove it.
 */
class MadeUp<Id : Any>(override val name: String, private val item: Item<Id>) : Call {
    override fun make(phone: Phone, line: Line) = line(
        name,
        attempt {
            val value = MADE_UP + randomLetters()
            val id = item.add(phone, value) ?: return@attempt Failed("not-added")
            val used = attempt { if (item.use(phone, id)) Ok("used") else Failed("not-used") }
            when (val removed = attempt { remove(phone, id, value) }) {
                is Ok -> if (used is Ok) removed else used
                is Refused -> Refused("left $id ${removed.detail}")
                else -> Failed("left $id ${removed.detail}")
            }
        }
    )

    private fun remove(phone: Phone, id: Id, value: String) = when {
        item.read(phone, id) != value -> Failed("value-differs")
        item.remove(phone, id) -> Ok("added-and-removed")
        else -> Failed("not-removed")
    }
}

/** Short enough for a network's name, which holds 32 bytes. Letters can't be dialed. */
private fun randomLetters() = List(12) { ('a'..'z').random() }.joinToString("")

/**
 * One row of a [table], by its [id]. Some of Android's tables take the id only in the address, and
 * some only in a `where`. A row can't be named without an id, so no delete can take a whole table.
 */
class Row(table: String, id: Long, byWhere: Boolean) {
    val address = if (byWhere) table else "$table/$id"
    val where = if (byWhere) "_id = $id" else null
}

/**
 * A row of the [table] at this address, with the made-up value in its [column] and the [others] as
 * they are. A [Row] says what [byWhere] means.
 */
class MadeUpRow(
    private val table: String,
    private val column: String,
    private val others: Map<String, String> = emptyMap(),
    private val byWhere: Boolean
) : Item<Long> {
    override fun add(phone: Phone, value: String): Long? {
        val address = phone.addRow(table, others + (column to value)) ?: return null
        // An add that failed can answer with the table's address, or with one that ends in -1.
        return address.substringAfterLast('/').toLongOrNull()
            ?.takeIf { it > 0 && address == "$table/$it" }
    }

    override fun read(phone: Phone, id: Long) =
        phone.valuesIn(Row(table, id, byWhere), column).singleOrNull()

    override fun remove(phone: Phone, id: Long) = phone.deleteRow(Row(table, id, byWhere)) == 1
}

/** Android's blocked list takes an id only in the address, with no `where`. */
val BLOCKED_ENTRY = MadeUpRow(
    table = "content://${BlockedNumberContract.AUTHORITY}/blocked",
    column = BlockedNumbers.COLUMN_ORIGINAL_NUMBER,
    byWhere = false
)

/**
 * An outgoing call of no length, already seen, and old enough to sort last. Android's call log
 * deletes only by a `where`.
 */
val CALL_LOG_ROW = MadeUpRow(
    table = "content://${CallLog.AUTHORITY}/calls",
    column = CallLog.Calls.NUMBER,
    others = mapOf(
        CallLog.Calls.TYPE to "${CallLog.Calls.OUTGOING_TYPE}",
        CallLog.Calls.DURATION to "0",
        CallLog.Calls.DATE to "${Instant.parse("2000-01-01T00:00:00Z").toEpochMilli()}",
        CallLog.Calls.NEW to "0",
        CallLog.Calls.IS_READ to "1"
    ),
    byWhere = true
)

/** A network nobody has. It is marked for use, and the phone is never asked to join it. */
object MadeUpNetwork : Item<Int> {
    override fun add(phone: Phone, value: String) = phone.addNetwork(value)

    override fun use(phone: Phone, id: Int) = phone.enableNetwork(id)

    override fun read(phone: Phone, id: Int) = phone.networkNames(id).distinct().singleOrNull()

    override fun remove(phone: Phone, id: Int) = phone.removeNetwork(id)
}

/**
 * A do-not-disturb rule that is off and stays off, so it can silence nothing. Android wants a rule to
 * name one of its app's screens, and [Run] is the only one.
 */
object MadeUpRule : Item<String> {
    override fun add(phone: Phone, value: String) =
        phone.addRule(Rule(value, phone.ownPackage(), Run::class.java.name, enabled = false))

    override fun read(phone: Phone, id: String) = phone.rules()[id]?.name

    override fun remove(phone: Phone, id: String) = phone.removeRule(id)
}

/**
 * Removes each made-up rule that an earlier run left, because no command on the laptop can.
 *
 * This is the one delete whose id didn't come from an add in the same run. It takes only a rule of
 * this app with a made-up name.
 */
class RemoveLeftRules(override val name: String) : Call {
    override fun make(phone: Phone, line: Line) = line(
        name,
        attempt {
            val own = phone.ownPackage()
            val left = phone.rules()
                .filterValues { it.packageName == own && it.name.startsWith(MADE_UP) }
            val stuck = left.keys.filterNot { id ->
                attempt { if (MadeUpRule.remove(phone, id)) Ok(id) else Failed(id) } is Ok
            }
            if (stuck.isEmpty()) Ok("${left.size}") else Failed("left ${stuck.joinToString(" ")}")
        }
    )
}
