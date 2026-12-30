@file:Suppress("DEPRECATION", "MissingPermission") // Only a system app may still make these Wi-Fi calls.

package com.semaphone.settings

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.wifi.ScanResult
import android.net.wifi.WifiConfiguration
import android.net.wifi.WifiInfo
import android.net.wifi.WifiManager

data class Network(val name: String, val security: Int?, val savedId: Int?, val connected: Boolean)

class Wifi(context: Context) {
  private val manager = context.getSystemService(WifiManager::class.java)
  private var joining: Pair<Int, String>? = null

  var isOn: Boolean
    get() = manager.isWifiEnabled
    set(value) {
      check(manager.setWifiEnabled(value)) { "Android refused to switch Wi-Fi" }
    }

  fun scan() = manager.startScan()

  fun current(): String? =
    manager.connectionInfo?.ssid?.takeIf { it != WifiManager.UNKNOWN_SSID }?.removeSurrounding("\"")

  /** Saved networks in range and new ones, strongest first, with the connected one on top. */
  fun networks(): List<Network> {
    val saved = manager.configuredNetworks.associate { it.SSID.removeSurrounding("\"") to it.networkId }
    val current = current()
    return manager.scanResults
      .sortedByDescending(ScanResult::level)
      .mapNotNull { result ->
        val name = result.wifiSsid?.toString()?.removeSurrounding("\"")?.takeIf(String::isNotEmpty)
        name?.let { Network(it, joinable(result.securityTypes), saved[it], it == current) }
      }
      .distinctBy(Network::name)
      .sortedByDescending(Network::connected)
  }

  /** Joins a saved network, or saves and joins a new one. */
  fun join(network: Network, password: String?) {
    val id =
      network.savedId
        ?: manager.addNetwork(
          WifiConfiguration().apply {
            SSID = "\"${network.name}\""
            setSecurityParams(checkNotNull(network.security) { "This network needs LineageOS's screen" })
            if (password != null) preSharedKey = "\"$password\""
          }
        )
    check(id != -1) { "Android refused to save the network" }
    if (network.savedId == null) joining = id to network.name
    check(manager.enableNetwork(id, true)) { "Android refused to join the network" }
  }

  fun forget(id: Int) = check(manager.removeNetwork(id)) { "Android refused to forget the network" }

  /** Reports a wrong password for the network being joined, and forgets that network. */
  fun wrongPasswordReceiver(onWrongPassword: (String) -> Unit) =
    object : BroadcastReceiver() {
      override fun onReceive(context: Context, intent: Intent) {
        val (id, name) = joining ?: return
        if (intent.getIntExtra(WifiManager.EXTRA_SUPPLICANT_ERROR, -1) != WifiManager.ERROR_AUTHENTICATING) return
        joining = null
        manager.removeNetwork(id)
        onWrongPassword(name)
      }
    }

  private fun joinable(types: IntArray): Int? =
    listOf(WifiInfo.SECURITY_TYPE_SAE, WifiInfo.SECURITY_TYPE_PSK, WifiInfo.SECURITY_TYPE_OWE, WifiInfo.SECURITY_TYPE_OPEN)
      .firstOrNull(types::contains)
}

fun needsPassword(security: Int?) = security == WifiInfo.SECURITY_TYPE_SAE || security == WifiInfo.SECURITY_TYPE_PSK
