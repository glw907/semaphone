package io.github.glw907.semaphone.dialer.state

import android.content.Context
import android.database.sqlite.SQLiteException
import android.net.Uri
import android.provider.ContactsContract.CommonDataKinds.Phone
import android.provider.ContactsContract.PhoneLookup
import android.util.Log
import io.github.glw907.semaphone.dialer.CallService
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

/** Finds a saved number's word, such as "Mobile". Telecom reports only the name. */
internal fun interface NumberKinds {
    /** @param found gets the word on the main thread, and is never called when there is none. */
    fun find(number: String, found: (String) -> Unit)
}

internal class ContactKinds(private val context: Context) : NumberKinds {
    override fun find(number: String, found: (String) -> Unit) = reader.execute {
        val kind = kindOf(number)
        if (kind != null) context.mainExecutor.execute { found(kind) }
    }

    /** A failure here costs one word. Uncaught, it would end the process of the call. */
    internal fun kindOf(number: String): String? = try {
        read(number)
    } catch (e: SecurityException) {
        withoutKind(e)
    } catch (e: IllegalArgumentException) {
        withoutKind(e)
    } catch (e: IllegalStateException) {
        withoutKind(e)
    } catch (e: UnsupportedOperationException) {
        withoutKind(e)
    } catch (e: SQLiteException) {
        withoutKind(e)
    }

    private fun read(number: String): String? {
        val address = Uri.withAppendedPath(PhoneLookup.CONTENT_FILTER_URI, Uri.encode(number))
        val columns = arrayOf(PhoneLookup.TYPE, PhoneLookup.LABEL)
        return context.contentResolver.query(address, columns, null, null)?.use { row ->
            if (!row.moveToFirst() || row.isNull(0)) return null
            val word = Phone.getTypeLabel(context.resources, row.getInt(0), row.getString(1))
            word.toString().ifBlank { null }
        }
    }

    /** The message of [failure] stays out of the log, because it can hold the number. */
    private fun withoutKind(failure: Exception): String? {
        Log.w(CallService.TAG, "Contacts didn't answer: ${failure.javaClass.simpleName}")
        return null
    }

    private companion object {
        /** One for the process, because Telecom starts a new service for each run of calls. */
        val reader: ExecutorService by lazy { Executors.newSingleThreadExecutor() }
    }
}
