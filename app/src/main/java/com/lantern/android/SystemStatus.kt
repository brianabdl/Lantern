package com.lantern.android

import android.app.ActivityManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Environment
import android.os.StatFs
import android.os.SystemClock
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import java.util.Locale

fun batteryPercent(context: Context): Int =
    (context.getSystemService(Context.BATTERY_SERVICE) as BatteryManager)
        .getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)

/** Battery level, kept current while composed (the launcher can sit on screen for hours). */
@Composable
fun rememberBatteryPercent(): Int {
    val context = LocalContext.current
    var percent by remember { mutableIntStateOf(batteryPercent(context)) }
    DisposableEffect(context) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                percent = batteryPercent(context)
            }
        }
        ContextCompat.registerReceiver(
            context, receiver, IntentFilter(Intent.ACTION_BATTERY_CHANGED), ContextCompat.RECEIVER_NOT_EXPORTED,
        )
        onDispose { context.unregisterReceiver(receiver) }
    }
    return percent
}

class SystemStats(
    val ramUsed: Long,
    val ramTotal: Long,
    val diskUsed: Long,
    val diskTotal: Long,
    val uptime: String,
)

fun readSystemStats(context: Context): SystemStats {
    val mem = ActivityManager.MemoryInfo()
    (context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager).getMemoryInfo(mem)
    val disk = StatFs(Environment.getDataDirectory().path)
    val minutes = SystemClock.elapsedRealtime() / 60_000
    val uptime = when {
        minutes >= 1440 -> "${minutes / 1440}d ${minutes % 1440 / 60}h"
        else -> "${minutes / 60}h ${minutes % 60}m"
    }
    return SystemStats(
        ramUsed = mem.totalMem - mem.availMem,
        ramTotal = mem.totalMem,
        diskUsed = disk.totalBytes - disk.availableBytes,
        diskTotal = disk.totalBytes,
        uptime = uptime,
    )
}

// One decimal for small values; whole numbers once they reach 3 digits, to keep lines short.
fun gb(bytes: Long) = (bytes / 1e9).let { String.format(Locale.US, if (it >= 100) "%.0f" else "%.1f", it) }
