@file:Suppress("MissingPermission") // The trial's setup grants every permission before the app opens.

package com.semaphone.settings

import android.bluetooth.BluetoothDevice
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioManager
import android.media.Ringtone
import android.media.RingtoneManager
import android.net.Uri
import android.net.wifi.WifiManager
import android.os.Bundle
import android.provider.Settings
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicSecureTextField
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.semaphone.look.Background
import com.semaphone.look.DetailStyle
import com.semaphone.look.MainText
import com.semaphone.look.Ochre
import com.semaphone.look.Page
import com.semaphone.look.RowStyle
import com.semaphone.look.SecondaryText
import com.semaphone.look.Title
import com.semaphone.look.Track
import com.semaphone.look.Wisteria
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlinx.coroutines.delay

private enum class Screen { Main, Wifi, Bluetooth, Ringtone, TextSize }

private val TextSizes = listOf("Regular" to 1f, "Large" to 1.3f, "Very large" to 1.6f, "Largest" to 2f)
private const val MaxBrightness = 255
private const val BrightnessCurve = 2.2f // The eye notices small changes more on a dim screen.

class SettingsActivity : ComponentActivity() {
  private val wifi by lazy { Wifi(this) }
  private val bluetooth by lazy { Bluetooth(this) }
  private val audio by lazy { getSystemService(AudioManager::class.java) }
  private var playing: Ringtone? = null

  private var screen by mutableStateOf(Screen.Main)
  private var problem by mutableStateOf<String?>(null)
  private var tick by mutableIntStateOf(0) // Trial shortcut: every screen rereads the phone once a second.

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      LaunchedEffect(Unit) {
        while (true) {
          delay(1000)
          tick++
        }
      }
      BackHandler(screen != Screen.Main) { show(Screen.Main) }
      Page {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
          problem?.let { Text(it, Modifier.padding(top = 16.dp), style = RowStyle.copy(color = Ochre)) }
          when (screen) {
            Screen.Main -> Main()
            Screen.Wifi -> WifiScreen()
            Screen.Bluetooth -> BluetoothScreen()
            Screen.Ringtone -> RingtoneScreen()
            Screen.TextSize -> TextSizeScreen()
          }
        }
      }
    }
  }

  override fun onStop() {
    playing?.stop()
    super.onStop()
  }

  private fun show(next: Screen) {
    playing?.stop()
    problem = null
    screen = next
  }

  /** Runs a change, and shows and logs why Android refused it, which is what the trial is here to find out. */
  private fun attempt(what: String, change: () -> Unit) {
    problem = null
    runCatching(change).onFailure {
      Log.e("SettingsTrial", what, it)
      problem = "$what: ${(it.cause ?: it).message}"
    }
    tick++
  }

  private fun <T> read(what: String, fallback: T, get: () -> T): T {
    tick // Makes the caller read again on each tick.
    return runCatching(get).onFailure { Log.w("SettingsTrial", what, it) }.getOrDefault(fallback)
  }

  @Composable
  private fun Main() {
    Title("Settings")
    val wifiOn = read("Wi-Fi state", false) { wifi.isOn }
    val network = read("Wi-Fi network", null) { wifi.current() }
    val wifiDetail = if (!wifiOn) "Off" else network?.let { "Connected to $it" } ?: "Not connected"
    Line("Wi-Fi", wifiDetail, wifiOn, { attempt("Wi-Fi") { wifi.isOn = it } }) { show(Screen.Wifi) }

    val bluetoothOn = read("Bluetooth state", false) { bluetooth.isOn }
    Line("Bluetooth", if (bluetoothOn) "On" else "Off", bluetoothOn, { attempt("Bluetooth") { bluetooth.isOn = it } }) {
      show(Screen.Bluetooth)
    }

    Line("Hotspot") { open("com.android.settings.WIFI_TETHER_SETTINGS") }

    val loudest = audio.getStreamMaxVolume(AudioManager.STREAM_RING)
    Level("Volume", read("Volume", 0f) { audio.getStreamVolume(AudioManager.STREAM_RING).toFloat() / loudest }) {
      audio.setStreamVolume(AudioManager.STREAM_RING, (it * loudest).roundToInt(), 0)
    }

    Line("Ringtone", read("Ringtone", "") { RingtoneManager.getRingtone(this, ringtone()).getTitle(this) }) {
      show(Screen.Ringtone)
    }

    val brightness =
      read("Brightness", 0f) {
        val level = Settings.System.getInt(contentResolver, Settings.System.SCREEN_BRIGHTNESS)
        (level.toFloat() / MaxBrightness).pow(1 / BrightnessCurve)
      }
    Level("Brightness", brightness) {
      val level = (it.pow(BrightnessCurve) * MaxBrightness).roundToInt().coerceAtLeast(1)
      Settings.System.putInt(contentResolver, Settings.System.SCREEN_BRIGHTNESS, level)
    }

    val scale = resources.configuration.fontScale
    Line("Text size", TextSizes.minBy { (_, size) -> kotlin.math.abs(size - scale) }.first) { show(Screen.TextSize) }

    Line("Phone update") { open("android.settings.SYSTEM_UPDATE_SETTINGS") }
  }

  @Composable
  private fun WifiScreen() {
    var asking by remember { mutableStateOf<Network?>(null) }
    DisposableEffect(Unit) {
      val receiver =
        wifi.wrongPasswordReceiver {
          asking = null
          problem = "Couldn't join $it. Check the password."
        }
      registerReceiver(receiver, IntentFilter(WifiManager.SUPPLICANT_STATE_CHANGED_ACTION), RECEIVER_EXPORTED)
      attempt("Wi-Fi scan") { wifi.scan() }
      onDispose { unregisterReceiver(receiver) }
    }
    Title("Wi-Fi")
    for (network in read("Wi-Fi networks", emptyList()) { wifi.networks() }) {
      val detail = if (network.connected) "Connected" else if (network.savedId != null) "Saved" else null
      Line(network.name, detail) {
        when {
          network.security == null -> open(Settings.ACTION_WIFI_SETTINGS)
          network.savedId == null && needsPassword(network.security) -> asking = network
          else -> attempt("Join ${network.name}") { wifi.join(network, null) }
        }
      }
      if (asking?.name == network.name) {
        Password { password ->
          asking = null
          attempt("Join ${network.name}") { wifi.join(network, password) }
        }
      }
      network.savedId?.let { id -> Forget(network.name) { wifi.forget(id) } }
    }
    Line("More networks") { open(Settings.ACTION_WIFI_SETTINGS) }
  }

  @Composable
  private fun Password(onDone: (String) -> Unit) {
    val password = rememberTextFieldState()
    BasicSecureTextField(
      password,
      Modifier.fillMaxWidth().padding(vertical = 12.dp).semantics { contentDescription = "Password" },
      textStyle = RowStyle,
      cursorBrush = SolidColor(Wisteria),
      onKeyboardAction = { onDone(password.text.toString()) },
      decorator = { field ->
        Column {
          Text("Password", style = DetailStyle)
          field()
        }
      },
    )
  }

  @Composable
  private fun BluetoothScreen() {
    val found = remember { mutableStateListOf<BluetoothDevice>() }
    DisposableEffect(Unit) {
      val receiver = foundReceiver { if (it.name != null && it !in found) found += it }
      registerReceiver(receiver, IntentFilter(BluetoothDevice.ACTION_FOUND), RECEIVER_EXPORTED)
      attempt("Bluetooth scan") { bluetooth.scan() }
      onDispose {
        unregisterReceiver(receiver)
        bluetooth.stopScan()
      }
    }
    Title("Bluetooth")
    val paired = read("Paired devices", emptyList()) { bluetooth.paired() }
    for (device in paired) {
      val connected = read("Bluetooth connection", false) { bluetooth.isConnected(device) }
      Line(device.name ?: device.address, if (connected) "Connected" else "Paired") {
        attempt("Connect ${device.name}") { bluetooth.connect(device) }
      }
      Forget(device.name ?: device.address) { bluetooth.forget(device) }
    }
    for (device in found - paired.toSet()) {
      Line(device.name, "New") { attempt("Pair ${device.name}") { bluetooth.pair(device) } }
    }
  }

  private fun ringtone(): Uri? = RingtoneManager.getActualDefaultRingtoneUri(this, RingtoneManager.TYPE_RINGTONE)

  @Composable
  private fun RingtoneScreen() {
    val tones = remember {
      val manager = RingtoneManager(this).apply { setType(RingtoneManager.TYPE_RINGTONE) }
      val cursor = manager.cursor // RingtoneManager closes it with the activity.
      List(cursor.count) {
        cursor.moveToPosition(it)
        cursor.getString(RingtoneManager.TITLE_COLUMN_INDEX) to manager.getRingtoneUri(it)
      }
    }
    val current = read("Ringtone", null) { ringtone() }
    Title("Ringtone")
    for ((name, uri) in tones) {
      Choice(name, uri == current) {
        attempt("Ringtone") {
          RingtoneManager.setActualDefaultRingtoneUri(this, RingtoneManager.TYPE_RINGTONE, uri)
          playing?.stop()
          playing = RingtoneManager.getRingtone(this, uri).also(Ringtone::play)
        }
      }
    }
  }

  @Composable
  private fun TextSizeScreen() {
    val current = resources.configuration.fontScale
    Title("Text size")
    for ((name, size) in TextSizes) {
      Choice(name, size == current) {
        attempt("Text size") {
          check(Settings.System.putFloat(contentResolver, Settings.System.FONT_SCALE, size)) { "Android refused" }
        }
      }
    }
  }

  private fun open(action: String) = attempt("Open $action") { startActivity(Intent(action)) }

  @Composable
  private fun Line(
    name: String,
    detail: String? = null,
    isOn: Boolean? = null,
    onSwitch: (Boolean) -> Unit = {},
    onClick: () -> Unit,
  ) {
    Row(Modifier.fillMaxWidth().heightIn(min = 74.dp), verticalAlignment = Alignment.CenterVertically) {
      Column(Modifier.weight(1f).clickable(onClick = onClick).padding(vertical = 10.dp)) {
        Text(name, style = RowStyle)
        if (detail != null) Text(detail, style = DetailStyle)
      }
      if (isOn != null) {
        Switch(
          isOn,
          onSwitch,
          Modifier.semantics { contentDescription = name },
          colors =
            SwitchDefaults.colors(
              checkedThumbColor = Background,
              checkedTrackColor = Wisteria,
              uncheckedThumbColor = SecondaryText,
              uncheckedTrackColor = Track,
              uncheckedBorderColor = Color.Transparent,
            ),
        )
      }
    }
  }

  @Composable
  private fun Level(name: String, level: Float, onChange: (Float) -> Unit) {
    var dragged by remember { mutableFloatStateOf(-1f) }
    Column(Modifier.padding(vertical = 10.dp)) {
      Text(name, style = RowStyle)
      Slider(
        if (dragged >= 0) dragged else level,
        {
          dragged = it
          attempt(name) { onChange(it) }
        },
        Modifier.semantics { contentDescription = name },
        onValueChangeFinished = { dragged = -1f },
        colors =
          SliderDefaults.colors(thumbColor = Wisteria, activeTrackColor = Wisteria, inactiveTrackColor = Track),
      )
    }
  }

  @Composable
  private fun Choice(name: String, chosen: Boolean, onClick: () -> Unit) {
    val color = if (chosen) Wisteria else MainText
    Text(
      if (chosen) "$name ✓" else name,
      Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 14.dp),
      style = RowStyle.copy(color = color),
    )
  }

  @Composable
  private fun Forget(name: String, forget: () -> Unit) {
    Text(
      "Forget",
      Modifier.clickable { attempt("Forget $name", forget) }
        .semantics { contentDescription = "Forget $name" }
        .padding(vertical = 12.dp),
      style = DetailStyle,
    )
  }
}
