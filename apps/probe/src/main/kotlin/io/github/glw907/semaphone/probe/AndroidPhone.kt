package io.github.glw907.semaphone.probe

import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.AutomaticZenRule
import android.app.NotificationManager
import android.app.UiModeManager
import android.app.time.TimeManager
import android.app.time.TimeZoneConfiguration
import android.app.usage.NetworkStatsManager
import android.app.usage.StorageStatsManager
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.content.ComponentName
import android.content.ContentValues
import android.content.Context
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.media.AudioManager
import android.media.RingtoneManager
import android.net.ConnectivityManager
import android.net.TetheringManager
import android.net.TetheringManager.TetheringRequest
import android.net.Uri
import android.net.wifi.WifiConfiguration
import android.net.wifi.WifiManager
import android.os.BatteryManager
import android.os.Build
import android.os.Process
import android.os.SystemClock
import android.os.storage.StorageManager
import android.provider.BlockedNumberContract.BlockedNumbers
import android.provider.BlockedNumbersManager
import android.provider.Settings
import android.telephony.SubscriptionManager
import android.telephony.TelephonyManager
import android.telephony.ims.ImsMmTelManager
import java.time.Duration
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.TimeUnit

/** How long the hotspot may take to start, and to stop. */
private val HOTSPOT_WAIT = Duration.ofSeconds(30)

/** The phone the app runs on. Many of these calls are left out of the public SDK. */
// Lint wants each permission checked first. Here a refusal is an answer, and [probe] catches it.
@SuppressLint("MissingPermission")
class AndroidPhone(private val context: Context) : Phone {
    private val wifi get() = service<WifiManager>()
    private val bluetooth get() = service<BluetoothManager>().adapter
    private val telephony get() = service<TelephonyManager>()
    private val nights get() = service<UiModeManager>()
    private val time get() = service<TimeManager>()
    private val notifications get() = service<NotificationManager>()
    private val sound get() = service<AudioManager>()
    private val tethering get() = service<TetheringManager>()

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

    override fun wifiOn() = when (wifi.wifiState) {
        WifiManager.WIFI_STATE_ENABLED -> true
        WifiManager.WIFI_STATE_DISABLED -> false
        else -> null
    }

    // Android has no newer call that asks for a scan.
    @Suppress("DEPRECATION")
    override fun startWifiScan() = wifi.startScan()

    override fun wifiInRange() = wifi.scanResults.size

    override fun wifiSaved() = wifi.privilegedConfiguredNetworks.size

    override fun bluetoothOn() = when (bluetooth?.state) {
        BluetoothAdapter.STATE_ON -> true
        BluetoothAdapter.STATE_OFF -> false
        else -> null
    }

    override fun bluetoothPaired() = bluetooth?.bondedDevices?.size

    // The plain `isDataEnabled` answers false when Android's phone service isn't up.
    override fun mobileDataOn() =
        telephony.isDataEnabledForReason(TelephonyManager.DATA_ENABLED_REASON_USER)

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

    override fun nightMode() = when (nights.nightMode) {
        UiModeManager.MODE_NIGHT_YES -> NightMode.YES

        UiModeManager.MODE_NIGHT_NO -> NightMode.NO

        UiModeManager.MODE_NIGHT_AUTO -> NightMode.AUTO

        UiModeManager.MODE_NIGHT_CUSTOM -> when (nights.nightModeCustomType) {
            UiModeManager.MODE_NIGHT_CUSTOM_TYPE_BEDTIME -> NightMode.BEDTIME
            else -> NightMode.CUSTOM
        }

        else -> null
    }

    override fun timeZoneAutomatic() = time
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

    override fun setting(setting: Setting): String? = when (setting.table) {
        SettingTable.SYSTEM -> Settings.System.getString(context.contentResolver, setting.key)
        SettingTable.SECURE -> Settings.Secure.getString(context.contentResolver, setting.key)
    }

    override fun writeSetting(setting: Setting, value: String) = when (setting.table) {
        SettingTable.SYSTEM ->
            Settings.System.putString(context.contentResolver, setting.key, value)

        SettingTable.SECURE ->
            Settings.Secure.putString(context.contentResolver, setting.key, value)
    }

    override fun addRow(table: String, values: Map<String, String>): String? {
        val row = ContentValues()
        for ((column, value) in values) row.put(column, value)
        return context.contentResolver.insert(table.asUri(), row)?.toString()
    }

    override fun valuesIn(rows: Rows, column: String): List<String?> {
        val found = context.contentResolver
            .query(rows.address.asUri(), arrayOf(column), rows.where, null, null)
        return found?.use { buildList { while (it.moveToNext()) add(it.getString(0)) } }.orEmpty()
    }

    override fun deleteRows(rows: Rows) =
        context.contentResolver.delete(rows.address.asUri(), rows.where, null)

    // Android closed these three to other apps. A system app may still call them.
    @Suppress("DEPRECATION")
    override fun addNetwork(name: String): Int? {
        val network = WifiConfiguration().apply {
            SSID = "\"$name\""
            setSecurityParams(WifiConfiguration.SECURITY_TYPE_OPEN)
        }
        return wifi.addNetwork(network).takeIf { it >= 0 }
    }

    @Suppress("DEPRECATION")
    override fun enableNetwork(id: Int): Boolean {
        val joinNow = false
        return wifi.enableNetwork(id, joinNow)
    }

    @Suppress("DEPRECATION")
    override fun removeNetwork(id: Int) = wifi.removeNetwork(id)

    override fun networkName(id: Int) = wifi.privilegedConfiguredNetworks
        .singleOrNull { it.networkId == id }?.SSID?.removeSurrounding("\"")

    override fun ownPackage(): String = context.packageName

    override fun rules() = notifications.automaticZenRules.mapValues { (_, rule) ->
        val screen = rule.configurationActivity
        Rule(
            rule.name.orEmpty(),
            screen?.packageName.orEmpty(),
            screen?.className.orEmpty(),
            rule.isEnabled
        )
    }

    override fun addRule(rule: Rule): String? {
        val condition = "semaphone-probe://made-up".asUri()
        val made = AutomaticZenRule.Builder(rule.name, condition)
            .setConfigurationActivity(ComponentName(rule.packageName, rule.activity))
            .setEnabled(rule.enabled)
            .build()
        return notifications.addAutomaticZenRule(made)
    }

    override fun removeRule(id: String) = notifications.removeAutomaticZenRule(id)

    @Suppress("DEPRECATION")
    override fun setWifi(on: Boolean) = wifi.setWifiEnabled(on)

    @Suppress("DEPRECATION")
    override fun setBluetooth(on: Boolean): Boolean {
        val adapter = checkNotNull(bluetooth)
        return if (on) adapter.enable() else adapter.disable()
    }

    override fun setMobileData(on: Boolean) =
        telephony.setDataEnabledForReason(TelephonyManager.DATA_ENABLED_REASON_USER, on)

    override fun volume(volume: Volume) = sound.getStreamVolume(streamOf(volume))

    override fun setVolume(volume: Volume, index: Int) =
        sound.setStreamVolume(streamOf(volume), index, 0)

    private fun streamOf(volume: Volume) = when (volume) {
        Volume.RING -> AudioManager.STREAM_RING
        Volume.ALARM -> AudioManager.STREAM_ALARM
        Volume.MUSIC -> AudioManager.STREAM_MUSIC
    }

    override fun ringtone() = RingtoneManager
        .getActualDefaultRingtoneUri(context, RingtoneManager.TYPE_RINGTONE)?.toString()

    override fun soundType(address: String) = context.contentResolver.getType(address.asUri())

    override fun setRingtone(address: String) = RingtoneManager
        .setActualDefaultRingtoneUri(context, RingtoneManager.TYPE_RINGTONE, address.asUri())

    override fun timeZone() = Zone(time.timeZoneState.id, timeZoneAutomatic())

    override fun setTimeZone(id: String) = service<AlarmManager>().setTimeZone(id)

    // Only this one choice, because Android refuses the whole configuration when the phone lacks any
    // part of it, such as finding the zone by location.
    override fun setTimeZoneAutomatic(automatic: Boolean) = time.updateTimeZoneConfiguration(
        TimeZoneConfiguration.Builder().setAutoDetectionEnabled(automatic).build()
    )

    override fun setNightMode(mode: NightMode) = when (mode) {
        NightMode.YES -> nights.nightMode = UiModeManager.MODE_NIGHT_YES

        NightMode.NO -> nights.nightMode = UiModeManager.MODE_NIGHT_NO

        NightMode.AUTO -> nights.nightMode = UiModeManager.MODE_NIGHT_AUTO

        NightMode.CUSTOM -> nights.nightMode = UiModeManager.MODE_NIGHT_CUSTOM

        NightMode.BEDTIME ->
            nights.nightModeCustomType = UiModeManager.MODE_NIGHT_CUSTOM_TYPE_BEDTIME
    }

    override fun hotspotOn() = when (wifi.wifiApState) {
        WifiManager.WIFI_AP_STATE_ENABLED -> true
        WifiManager.WIFI_AP_STATE_DISABLED, WifiManager.WIFI_AP_STATE_FAILED -> false
        else -> null
    }

    override fun startHotspot(): HotspotAnswer? {
        val answers = LinkedBlockingQueue<HotspotAnswer>()
        val callback = object : TetheringManager.StartTetheringCallback {
            override fun onTetheringStarted() = answers.put(HotspotAnswer.STARTED)

            override fun onTetheringFailed(error: Int) = answers.put(
                when (error) {
                    TetheringManager.TETHER_ERROR_NO_CHANGE_TETHERING_PERMISSION ->
                        HotspotAnswer.NOT_ALLOWED

                    else -> HotspotAnswer.FAILED
                }
            )
        }
        val request = TetheringRequest.Builder(TetheringManager.TETHERING_WIFI)
            .setShouldShowEntitlementUi(false)
            .build()
        tethering.startTethering(request, Runnable::run, callback)
        return answers.poll(HOTSPOT_WAIT.toSeconds(), TimeUnit.SECONDS)
    }

    // Android gives no answer to this form of the call, so the state has to be watched.
    override fun stopHotspot(): Boolean {
        tethering.stopTethering(TetheringManager.TETHERING_WIFI)
        val end = SystemClock.elapsedRealtime() + HOTSPOT_WAIT.toMillis()
        while (hotspotOn() != false) {
            if (SystemClock.elapsedRealtime() > end) return false
            Thread.sleep(200)
        }
        return true
    }

    /** @throws IllegalStateException when this phone has no such service. */
    private inline fun <reified T : Any> service(): T =
        checkNotNull(context.getSystemService(T::class.java))
}

private fun String.asUri() = Uri.parse(this)
