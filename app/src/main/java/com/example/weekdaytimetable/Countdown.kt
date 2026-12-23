package com.example.weekdaytimetable

import android.app.*
import android.content.*
import android.os.Build
import android.util.Log
import com.example.weekdaytimetable.data.Course
import java.time.ZonedDateTime
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

internal const val WINDOW = 25 * 60000L

internal fun nextWake(start: Long, now: Long, following: Long?): Long? =
    if (start - now > WINDOW) start - WINDOW
    else following?.let { maxOf(start, it - WINDOW) }

internal fun lessonMinutes(left: Long): String? =
    if (left in 1L..WINDOW) ((left + 59999) / 60000).toString() else null

internal fun upcoming(courses: List<Course>, now: ZonedDateTime) =
    (0L..7L).flatMap { offset ->
        val date = now.toLocalDate().plusDays(offset)
        courses.filter { it.weekday == date.dayOfWeek.value }.mapNotNull { course ->
            val minute = course.startMinutes ?: return@mapNotNull null
            val start = date.atTime(minute / 60, minute % 60).atZone(now.zone)
            if (start > now) course to start.toInstant().toEpochMilli() else null
        }
    }.minByOrNull { it.second }

class Countdown : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pending = goAsync()
        refresh(context) { pending.finish() }
    }

    companion object {
        private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        private val mutex = Mutex()
        private var refreshJob: Job? = null
        fun refresh(context: Context, done: () -> Unit = {}) {
            val app = context.applicationContext as TimetableApplication
            scope.launch {
                try {
                    mutex.withLock { schedule(app) }
                } catch (e: Exception) {
                    Log.e("Countdown", "Scheduling failed", e)
                } finally { done() }
            }
        }

        private suspend fun schedule(app: TimetableApplication) {
            refreshJob?.cancel()
            val alarms = app.getSystemService(AlarmManager::class.java)!!
            val manager = app.getSystemService(NotificationManager::class.java)!!
            val tick = PendingIntent.getBroadcast(app, 25, Intent(app, Countdown::class.java),
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
            val enabled = app.getSharedPreferences("timer", 0).getBoolean("on", false)
            val wake = PendingIntent.getBroadcast(app, 26, Intent(app, Countdown::class.java)
                .setAction("com.example.weekdaytimetable.START_LESSON_TIMER"),
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
            val courses = if (enabled && manager.areNotificationsEnabled())
                app.repository.courses.first() else emptyList()
            val now = ZonedDateTime.now()
            val next = upcoming(courses, now)
            if (next == null) {
                LessonCloud.sync(app, null)
                alarms.cancel(tick)
                alarms.cancel(wake)
                manager.cancel(25)
                return
            }
            val (course, start) = next
            val epoch = now.toInstant().toEpochMilli()
            val remaining = start - epoch
            val active = remaining <= WINDOW
            val step = ((remaining - 1) % 60000) + 1
            val following = if (active) upcoming(courses, java.time.Instant.ofEpochMilli(start)
                .atZone(now.zone))?.second else null
            val first = nextWake(start, epoch, following)
            val show = PendingIntent.getActivity(app, 26, Intent(app, MainActivity::class.java),
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
            fun arm(at: Long, operation: PendingIntent, initial: Boolean) {
                try {
                    if (Build.VERSION.SDK_INT < 31 || alarms.canScheduleExactAlarms()) {
                        if (initial) alarms.setAlarmClock(AlarmManager.AlarmClockInfo(at, show), operation)
                        else alarms.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, operation)
                        return
                    }
                } catch (e: SecurityException) {
                    Log.w("Countdown", "Exact alarm unavailable", e)
                }
                alarms.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, operation)
            }
            // Minute updates must never replace the next class wake-up.
            if (first != null) arm(first, wake, true) else alarms.cancel(wake)
            if (active) arm(epoch + step, tick, false) else alarms.cancel(tick)
            LessonCloud.sync(app, next.takeIf { active && remaining > 0 })
            if (!active || remaining <= 0) {
                manager.cancel(25)
                return
            }
            manager.createNotificationChannel(NotificationChannel("classes", "课前倒计时",
                NotificationManager.IMPORTANCE_DEFAULT))
            val minute = course.startMinutes!!
            val time = "%02d:%02d".format(minute / 60, minute % 60)
            val open = PendingIntent.getActivity(app, 0, Intent(app, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP),
                PendingIntent.FLAG_IMMUTABLE)
            val minutes = lessonMinutes(remaining) ?: return
            val builder = androidx.core.app.NotificationCompat.Builder(app, "classes")
                .setSmallIcon(R.drawable.ic_lesson)
                .setContentTitle(course.name + " · 距离上课" + minutes + "分钟")
                .setContentText(course.classroom + "  ·  " + time + " 上课")
                .setContentIntent(open).setShowWhen(false)
                .setShortCriticalText("距离上课" + minutes + "分")
                .setOngoing(true).setOnlyAlertOnce(true).setTimeoutAfter(remaining)
            if (Build.VERSION.SDK_INT >= 36) builder.setRequestPromotedOngoing(true)
            manager.notify(25, builder.build())
            refreshJob = scope.launch {
                delay(step + 150)
                refresh(app)
            }
        }
    }
}








