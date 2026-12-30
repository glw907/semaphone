package com.semaphone.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.semaphone.look.Background
import com.semaphone.look.DetailStyle
import com.semaphone.look.MainText
import com.semaphone.look.Page
import com.semaphone.look.RowStyle
import com.semaphone.look.SecondaryText
import com.semaphone.look.Title
import com.semaphone.look.Track
import com.semaphone.look.Wisteria

enum class Screen { Main, Wifi, Bluetooth, Ringtone, TextSize }

@Composable
fun MainScreen(
  wifiOn: Boolean,
  network: String?,
  bluetoothOn: Boolean,
  volume: Float,
  ringtone: String,
  brightness: Float,
  textSize: String,
  onWifi: (Boolean) -> Unit,
  onBluetooth: (Boolean) -> Unit,
  onVolume: (Float) -> Unit,
  onBrightness: (Float) -> Unit,
  onOpen: (Screen) -> Unit,
  onHotspot: () -> Unit,
  onUpdate: () -> Unit,
) {
  Title("Settings")
  val wifiDetail = if (!wifiOn) "Off" else network?.let { "Connected to $it" } ?: "Not connected"
  Line("Wi-Fi", wifiDetail, wifiOn, onWifi) { onOpen(Screen.Wifi) }
  Line("Bluetooth", if (bluetoothOn) "On" else "Off", bluetoothOn, onBluetooth) { onOpen(Screen.Bluetooth) }
  Line("Hotspot", onClick = onHotspot)
  Level("Volume", volume, onVolume)
  Line("Ringtone", ringtone) { onOpen(Screen.Ringtone) }
  Level("Brightness", brightness, onBrightness)
  Line("Text size", textSize) { onOpen(Screen.TextSize) }
  Line("Phone update", onClick = onUpdate)
}

@Composable
fun Line(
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

/** A thin line filled up to the level, with no handle. Material's slider still does the dragging and the accessibility. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Level(name: String, level: Float, onChange: (Float) -> Unit) {
  var dragged by remember { mutableFloatStateOf(-1f) }
  Column(Modifier.padding(vertical = 10.dp)) {
    Text(name, style = RowStyle)
    Slider(
      if (dragged >= 0) dragged else level,
      {
        dragged = it
        onChange(it)
      },
      Modifier.semantics { contentDescription = name },
      onValueChangeFinished = { dragged = -1f },
      thumb = {},
      track = { slider ->
        Box(Modifier.fillMaxWidth().height(5.dp).background(Track, CircleShape)) {
          Box(Modifier.fillMaxWidth(slider.value).fillMaxHeight().background(Wisteria, CircleShape))
        }
      },
    )
  }
}

@Composable
fun Choice(name: String, chosen: Boolean, onClick: () -> Unit) {
  val color = if (chosen) Wisteria else MainText
  Text(
    if (chosen) "$name ✓" else name,
    Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 14.dp),
    style = RowStyle.copy(color = color),
  )
}

@Preview(device = "id:pixel_8")
@Preview(device = "id:pixel_8", fontScale = 2f)
@Composable
fun MainPreview() = Page {
  Column(Modifier.verticalScroll(rememberScrollState())) {
    MainScreen(
      wifiOn = true,
      network = "Home",
      bluetoothOn = false,
      volume = 0.6f,
      ringtone = "Bell",
      brightness = 0.4f,
      textSize = "Regular",
      onWifi = {},
      onBluetooth = {},
      onVolume = {},
      onBrightness = {},
      onOpen = {},
      onHotspot = {},
      onUpdate = {},
    )
  }
}
