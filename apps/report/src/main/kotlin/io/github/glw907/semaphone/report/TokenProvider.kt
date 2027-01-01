package io.github.glw907.semaphone.report

import android.Manifest.permission.DUMP
import android.content.ContentProvider
import android.content.ContentValues
import android.content.pm.PackageManager.PERMISSION_GRANTED
import android.database.Cursor
import android.net.Uri
import android.os.Bundle
import android.os.ParcelFileDescriptor

/** Takes the token from `adb shell content write`, and answers nothing else. */
open class TokenProvider : ContentProvider() {
    override fun onCreate() = true

    /** The file is opened for writing only, so the caller can't read it back through this. */
    override fun openFile(uri: Uri, mode: String): ParcelFileDescriptor {
        checkWrite(uri.path, mode)
        checkCaller(callerHoldsDump())
        return ParcelFileDescriptor.open(
            tokenFile(requireContext()),
            ParcelFileDescriptor.MODE_WRITE_ONLY or
                ParcelFileDescriptor.MODE_CREATE or
                ParcelFileDescriptor.MODE_TRUNCATE
        )
    }

    /** Open so that a test can stand in a caller. */
    internal open fun callerHoldsDump() =
        requireContext().checkCallingPermission(DUMP) == PERMISSION_GRANTED

    override fun getType(uri: Uri): String? = null

    override fun query(
        uri: Uri,
        projection: Array<out String>?,
        selection: String?,
        selectionArgs: Array<out String>?,
        sortOrder: String?
    ): Cursor = refuse()

    override fun insert(uri: Uri, values: ContentValues?): Uri = refuse()

    override fun update(
        uri: Uri,
        values: ContentValues?,
        selection: String?,
        selectionArgs: Array<out String>?
    ): Int = refuse()

    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?): Int =
        refuse()

    override fun call(method: String, arg: String?, extras: Bundle?): Bundle = refuse()

    private fun refuse(): Nothing =
        throw UnsupportedOperationException("the token can only be written")
}
