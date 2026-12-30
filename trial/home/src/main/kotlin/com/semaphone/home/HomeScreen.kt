package com.semaphone.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.semaphone.look.AppNameStyle
import com.semaphone.look.DateStyle
import com.semaphone.look.MoreStyle
import com.semaphone.look.Ochre
import com.semaphone.look.Page
import com.semaphone.look.RowStyle
import com.semaphone.look.SecondaryText
import com.semaphone.look.TimeStyle

private const val LowBattery = 15

data class HomeApp(val name: String, val missed: Boolean)

@Composable
fun HomeScreen(
  battery: Int?,
  time: String,
  date: String,
  apps: List<HomeApp>,
  onOpen: (Int) -> Unit,
  onMore: () -> Unit,
) {
  Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
    battery?.let {
      val color = if (it <= LowBattery) Ochre else SecondaryText
      Text("$it%", Modifier.align(Alignment.End), style = RowStyle.copy(color = color))
    }
    Text(time, Modifier.padding(top = 24.dp), style = TimeStyle)
    Text(date, style = DateStyle)
    Column(Modifier.padding(top = 56.dp, bottom = 32.dp)) {
      apps.forEachIndexed { index, app -> AppRow(app) { onOpen(index) } }
    }
    Text("More", Modifier.fillMaxWidth().clickable(onClick = onMore).padding(vertical = 12.dp), style = MoreStyle)
  }
}

@Composable
private fun AppRow(app: HomeApp, onClick: () -> Unit) {
  val label = if (app.missed) "${app.name}, something missed" else app.name
  Row(
    Modifier.fillMaxWidth()
      .clickable(onClick = onClick)
      .semantics(mergeDescendants = true) { contentDescription = label }
      .padding(vertical = 6.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(app.name, style = AppNameStyle)
    if (app.missed) Box(Modifier.padding(start = 14.dp).size(10.dp).background(Ochre, CircleShape))
  }
}

@Preview(device = "id:pixel_8")
@Preview(device = "id:pixel_8", fontScale = 2f)
@Composable
fun HomePreview() = Page {
  val apps = listOf(HomeApp("Phone", true), HomeApp("Messages", false), HomeApp("Music", false), HomeApp("Camera", false))
  HomeScreen(battery = 82, time = "2:29 PM", date = "Wed, Dec 30", apps = apps, onOpen = {}, onMore = {})
}
