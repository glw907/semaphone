@file:Suppress("DEPRECATION", "MissingPermission") // Only a system app may still switch Bluetooth.

package com.semaphone.settings

import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class Bluetooth(context: Context) {
  private val adapter = context.getSystemService(BluetoothManager::class.java).adapter

  var isOn: Boolean
    get() = adapter.isEnabled
    set(value) = check(if (value) adapter.enable() else adapter.disable()) { "Android refused to switch Bluetooth" }

  fun paired(): List<BluetoothDevice> = adapter.bondedDevices.orEmpty().sortedBy { it.name }

  fun scan() = check(adapter.startDiscovery()) { "Android refused to look for devices" }

  fun stopScan() = adapter.cancelDiscovery()

  fun pair(device: BluetoothDevice) {
    adapter.cancelDiscovery()
    check(device.createBond()) { "Android refused to pair" }
  }

  fun isConnected(device: BluetoothDevice) = device.system("isConnected") as Boolean

  fun connect(device: BluetoothDevice) = device.system("connect")

  fun forget(device: BluetoothDevice) = check(device.system("removeBond") as Boolean) { "Android refused to forget it" }

  // These calls are open to system apps but are missing from the public SDK.
  private fun BluetoothDevice.system(call: String) = BluetoothDevice::class.java.getMethod(call).invoke(this)
}

fun foundReceiver(onFound: (BluetoothDevice) -> Unit) =
  object : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
      intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE, BluetoothDevice::class.java)?.let(onFound)
    }
  }
