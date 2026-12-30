package com.semaphone.home

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.LauncherActivityInfo
import android.content.pm.LauncherApps
import android.database.ContentObserver
import android.os.BatteryManager
import android.os.Bundle
import android.os.Process
import android.os.UserHandle
import android.provider.Settings
import android.text.format.DateFormat
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.semaphone.look.MainText
import com.semaphone.look.MoreStyle
import com.semaphone.look.Page
import com.semaphone.look.Title
import java.util.Date

private const val LayoutKey = "semaphone_layout"

class HomeActivity : ComponentActivity() {
  private val launcherApps by lazy { getSystemService(LauncherApps::class.java) }

  private var layout by mutableStateOf(DefaultLayout)
  private var apps by mutableStateOf(emptyList<LauncherActivityInfo>())
  private var now by mutableStateOf(Date())
  private var battery by mutableStateOf<Int?>(null)
  private var showMore by mutableStateOf(false)

  private val packages =
    object : LauncherApps.Callback() {
      override fun onPackageAdded(name: String, user: UserHandle) = loadApps()

      override fun onPackageRemoved(name: String, user: UserHandle) = loadApps()

      override fun onPackageChanged(name: String, user: UserHandle) = loadApps()

      override fun onPackagesAvailable(names: Array<String>, user: UserHandle, replacing: Boolean) = loadApps()

      override fun onPackagesUnavailable(names: Array<String>, user: UserHandle, replacing: Boolean) = loadApps()
    }

  private val layoutObserver =
    object : ContentObserver(null) {
      override fun onChange(selfChange: Boolean) = runOnUiThread(::loadLayout)
    }

  private val clock =
    object : BroadcastReceiver() {
      override fun onReceive(context: Context, intent: Intent) {
        now = Date()
      }
    }

  private val batteryReceiver =
    object : BroadcastReceiver() {
      override fun onReceive(context: Context, intent: Intent) {
        val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 0)
        battery = if (level >= 0 && scale > 0) level * 100 / scale else null
      }
    }

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    crashIfAsked(intent)
    enableEdgeToEdge()
    loadLayout()
    loadApps()
    launcherApps.registerCallback(packages)
    contentResolver.registerContentObserver(Settings.Secure.getUriFor(LayoutKey), false, layoutObserver)
    setContent { Page { if (showMore) More() else Home() } }
  }

  override fun onStart() {
    super.onStart()
    now = Date()
    val clockEvents =
      IntentFilter(Intent.ACTION_TIME_TICK).apply {
        addAction(Intent.ACTION_TIME_CHANGED)
        addAction(Intent.ACTION_TIMEZONE_CHANGED)
      }
    registerReceiver(clock, clockEvents, RECEIVER_NOT_EXPORTED)
    registerReceiver(batteryReceiver, IntentFilter(Intent.ACTION_BATTERY_CHANGED), RECEIVER_NOT_EXPORTED)
  }

  override fun onStop() {
    unregisterReceiver(clock)
    unregisterReceiver(batteryReceiver)
    super.onStop()
  }

  override fun onDestroy() {
    contentResolver.unregisterContentObserver(layoutObserver)
    launcherApps.unregisterCallback(packages)
    super.onDestroy()
  }

  override fun onNewIntent(intent: Intent) {
    super.onNewIntent(intent)
    crashIfAsked(intent)
    showMore = false
  }

  /** Lets the trial crash the home screen on purpose, to see whether the phone keeps it as home. */
  private fun crashIfAsked(intent: Intent) {
    if (intent.getBooleanExtra("crash", false)) error("Crash asked for by the trial")
  }

  private fun loadLayout() {
    val text = Settings.Secure.getString(contentResolver, LayoutKey) ?: return
    val parsed = parseLayout(text)
    if (parsed == null) Log.w("Slauncher", "Kept the last good layout: the new one is malformed") else layout = parsed
  }

  private fun loadApps() {
    apps = launcherApps.getActivityList(null, Process.myUserHandle())
  }

  private fun open(app: LauncherActivityInfo) = launcherApps.startMainActivity(app.componentName, app.user, null, null)

  @Composable
  private fun Home() {
    val missed by MissedListener.missed.collectAsState()
    val pattern = DateFormat.getBestDateTimePattern(resources.configuration.locales[0], "EEEMMMd")
    val shown = layout.home.mapNotNull { entry ->
      apps.firstOrNull { it.componentName.packageName == entry.packageName }?.let { entry to it }
    }
    HomeScreen(
      battery = battery,
      time = DateFormat.getTimeFormat(this).format(now),
      date = DateFormat.format(pattern, now).toString(),
      apps = shown.map { (entry, _) -> HomeApp(entry.name, entry.packageName in missed) },
      onOpen = { open(shown[it].second) },
      onMore = { showMore = true },
    )
  }

  @Composable
  private fun More() {
    BackHandler { showMore = false }
    val onHome = layout.home.mapTo(mutableSetOf(), Entry::packageName)
    val listed =
      apps
        .filter { it.componentName.packageName.let { name -> name !in onHome && name !in layout.hidden } }
        .map { (layout.names[it.componentName.packageName] ?: it.label.toString()) to it }
        .sortedBy { it.first.lowercase() }
    LazyColumn(Modifier.fillMaxSize()) {
      item { Title("More") }
      items(listed) { (name, app) ->
        Text(
          name,
          Modifier.fillMaxWidth().clickable { open(app) }.padding(vertical = 12.dp),
          style = MoreStyle.copy(color = MainText),
        )
      }
    }
  }
}
