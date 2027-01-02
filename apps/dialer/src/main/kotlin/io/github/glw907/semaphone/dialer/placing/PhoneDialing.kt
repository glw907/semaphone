package io.github.glw907.semaphone.dialer.placing

import android.annotation.SuppressLint
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.telecom.PhoneAccount
import android.telecom.TelecomManager
import android.telephony.TelephonyManager

/** Hands numbers to Telecom and codes to telephony. It works because we hold the dialer role. */
// Each call that LineageOS may refuse runs in `allowed`, which lint can't follow.
@SuppressLint("MissingPermission")
internal class PhoneDialing(private val context: Context) : Dialing {
    private val telecom = context.getSystemService(TelecomManager::class.java)
    private val telephony = context.getSystemService(TelephonyManager::class.java)

    // LineageOS throws a plain RuntimeException when telephony stops while it is answering. Nothing
    // it throws may keep an emergency number from Telecom, so this catches them all.
    override fun isEmergency(number: String): Boolean? = try {
        telephony.isEmergencyNumber(number)
    } catch (_: RuntimeException) {
        null
    }

    override fun place(number: String, line: Line?) =
        place(Uri.fromParts(PhoneAccount.SCHEME_TEL, number, null), line)

    /** Telephony finds the number itself, from the address and the line. */
    override fun placeToMailbox(line: Line?) =
        place(Uri.fromParts(PhoneAccount.SCHEME_VOICEMAIL, "", null), line)

    private fun place(address: Uri, line: Line?) = allowed {
        val extras = Bundle()
        line?.let { extras.putParcelable(TelecomManager.EXTRA_PHONE_ACCOUNT_HANDLE, it.handle) }
        telecom.placeCall(address, extras)
        true
    }

    override fun runSimPin(code: String, line: Line?) = allowed {
        if (line == null) telecom.handleMmi(code) else telecom.handleMmi(code, line.handle)
    }

    override fun runSecret(digits: String) = allowed {
        telephony.sendDialerSpecialCode(digits)
        true
    }

    override fun showRegulatory(): Boolean = try {
        context.startActivity(
            Intent(Settings.ACTION_SHOW_REGULATORY_INFO).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
        true
    } catch (_: ActivityNotFoundException) {
        false // LineageOS has the page only on phones that need it.
    }

    private fun allowed(ask: () -> Boolean): Boolean = try {
        ask()
    } catch (_: SecurityException) {
        false
    } catch (_: UnsupportedOperationException) {
        false
    }
}
