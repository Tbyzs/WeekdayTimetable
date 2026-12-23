package com.example.weekdaytimetable

import android.app.*
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect

@Composable
fun TimerControl() {
    val c = LocalContext.current
    val prefs = remember { c.getSharedPreferences("timer", 0) }
    var enabled by remember { mutableStateOf(prefs.getBoolean("on", false)) }
    var status by remember { mutableStateOf("") }
    fun check() {
        val nm = c.getSystemService(NotificationManager::class.java)!!
        status = when {
            !nm.areNotificationsEnabled() || nm.getNotificationChannel("classes")?.importance == 0 -> "允许通知"
            Build.VERSION.SDK_INT >= 31 && !c.getSystemService(AlarmManager::class.java)!!.canScheduleExactAlarms() -> "允许准时提醒"
            Build.VERSION.SDK_INT >= 36 && !nm.canPostPromotedNotifications() -> "检查实时通知"
            else -> ""
        }
        Countdown.refresh(c)
    }
    LifecycleResumeEffect(Unit) {
        check()
        onPauseOrDispose {}
    }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { check() }
    OutlinedCard(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("课前倒计时", style = MaterialTheme.typography.titleMedium)
                Text("课前 25 分钟自动提醒 · 系统可能显示下次闹钟", style = MaterialTheme.typography.bodySmall)
                if (enabled && status.isNotEmpty()) {
                    TextButton(onClick = {
                        val uri = Uri.parse("package:" + c.packageName)
                        val intent = when (status) {
                            "允许准时提醒" -> Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, uri)
                            "检查实时通知" -> Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                                .putExtra(Settings.EXTRA_APP_PACKAGE, c.packageName)
                            else -> Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                                .putExtra(Settings.EXTRA_APP_PACKAGE, c.packageName)
                        }
                        runCatching { c.startActivity(intent) }.onFailure {
                            c.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, uri))
                        }
                    }) { Text(status) }
                }
            }
            Switch(checked = enabled, onCheckedChange = {
                enabled = it
                prefs.edit().putBoolean("on", it).apply()
                if (it && Build.VERSION.SDK_INT >= 33 &&
                    !c.getSystemService(NotificationManager::class.java)!!.areNotificationsEnabled())
                    permission.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                check()
            })
        }
    }
}


