package io.github.glw907.semaphone.probe

import android.annotation.SuppressLint
import android.app.UiModeManager
import android.app.time.TimeManager
import android.app.usage.NetworkStatsManager
import android.app.usage.StorageStatsManager
import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.wifi.WifiManager
import android.os.BatteryManager
import android.os.Build
import android.os.Process
import android.os.storage.StorageManager
import android.provider.BlockedNumberContract.BlockedNumbers
import android.provider.BlockedNumbersManager
import android.telephony.SubscriptionManager
import android.telephony.TelephonyManager
import android.telephony.ims.ImsMmTelManager
import java.time.Duration

/** The phone the app runs on. Many of these calls are left out of the public SDK. */
// Lint wants each permission checked first. Here a refusal is an answer, and [probe] catches it.
@SuppressLint("MissingPermission")
class AndroidPhone(private val context: Context) : Phone {
    private val wifi get() = service<WifiManager>()
    private val bluetooth get() = service<BluetoothManager>().adapter
    private val telephony get() = service<TelephonyManager>()

    override fun grants(): Map<String, Boolean> {
        val info = context.packageManager.getPackageInfo(
            context.packageName,
            PackageManager.PackageInfoFlags.of(PackageManager.GET_PERMISSIONS.toLong())
        )
        val names = info.requestedPermissions.orEmpty()
        val flags = info.requestedPermissionsFlags ?: IntArray(names.size)
        return names.zip(flags.asIterable()).associate { (name, flag) ->
            name to (flag and PackageInfo.REQUESTED_PERMISSION_GRANTED != 0)
        }
    }

    override fun wifiOn() = wifi.isWifiEnabled

    // Android has no newer call that asks for a scan.
    @Suppress("DEPRECATION")
    override fun startWifiScan() = wifi.startScan()

    override fun wifiInRange() = wifi.scanResults.size

    override fun wifiSaved() = wifi.privilegedConfiguredNetworks.size

    override fun bluetoothOn() = bluetooth?.isEnabled

    override fun bluetoothPaired() = bluetooth?.bondedDevices?.size

    override fun mobileDataOn() = telephony.isDataEnabled

    // The SDK says this is never null. A Java call can still return one.
    override fun hotspotSettingsAnswered(): Boolean {
        val settings: Any? = wifi.softApConfiguration
        return settings != null
    }

    override fun activeSims() =
        service<SubscriptionManager>().activeSubscriptionInfoList.orEmpty().size

    // TYPE_MOBILE is deprecated for connections. This call still takes it.
    @Suppress("DEPRECATION")
    override fun usedMobileData(): Boolean {
        val now = System.currentTimeMillis()
        val used = service<NetworkStatsManager>().querySummaryForDevice(
            ConnectivityManager.TYPE_MOBILE,
            null, // Every SIM.
            now - Duration.ofDays(30).toMillis(),
            now
        )
        // Android's reference gives null as its answer to an app without the permission.
        if (used == null) throw SecurityException()
        return used.rxBytes + used.txBytes > 0
    }

    override fun blockedNumbers(): Int? {
        val idOnly = arrayOf(BlockedNumbers.COLUMN_ID)
        return context.contentResolver.query(BlockedNumbers.CONTENT_URI, idOnly, null, null)
            ?.use { it.count }
    }

    override fun blocksUnknownCallers() = service<BlockedNumbersManager>()
        .getBlockedNumberSetting(BlockedNumbersManager.ENHANCED_SETTING_KEY_BLOCK_UNKNOWN)

    override fun wifiCallingOn() = ImsMmTelManager
        .createForSubscriptionId(SubscriptionManager.getDefaultVoiceSubscriptionId())
        .isVoWiFiSettingEnabled

    override fun nightMode() = when (service<UiModeManager>().nightMode) {
        UiModeManager.MODE_NIGHT_YES -> NightMode.YES
        UiModeManager.MODE_NIGHT_NO -> NightMode.NO
        UiModeManager.MODE_NIGHT_AUTO -> NightMode.AUTO
        UiModeManager.MODE_NIGHT_CUSTOM -> NightMode.CUSTOM
        else -> null
    }

    override fun timeZoneAutomatic() = service<TimeManager>()
        .timeZoneCapabilitiesAndConfig.configuration.isAutoDetectionEnabled

    override fun usedStorage(): Boolean {
        val stats = service<StorageStatsManager>()
            .queryStatsForUser(StorageManager.UUID_DEFAULT, Process.myUserHandle())
        return stats.appBytes + stats.dataBytes > 0
    }

    override fun batteryHealth() = service<BatteryManager>()
        .getIntProperty(BatteryManager.BATTERY_PROPERTY_STATE_OF_HEALTH)
        .takeIf { it != Int.MIN_VALUE } // Android's word for a phone that doesn't know.

    override fun imeiAnswered() = !telephony.imei.isNullOrEmpty()

    override fun serialAnswered() = Build.getSerial() != Build.UNKNOWN

    /** @throws IllegalStateException when this phone has no such service. */
    private inline fun <reified T : Any> service(): T =
        checkNotNull(context.getSystemService(T::class.java))
}
