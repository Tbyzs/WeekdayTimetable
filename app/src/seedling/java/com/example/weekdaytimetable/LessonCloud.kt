package com.example.weekdaytimetable

import android.content.Context
import android.os.Bundle
import kotlinx.coroutines.launch
import kotlinx.coroutines.isActive
import kotlinx.coroutines.delay
import android.util.Log
import com.example.weekdaytimetable.data.Course
import com.oplus.pantanal.seedling.SeedlingCardWidgetProvider
import com.oplus.pantanal.seedling.bean.SeedlingCard
import com.oplus.pantanal.seedling.intelligent.IntelligentData
import com.oplus.pantanal.seedling.update.SeedlingCardOptions
import com.oplus.pantanal.seedling.util.SeedlingTool
import org.json.JSONObject
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

internal object LessonCloud {
    fun options(c: Context) = SeedlingCardOptions().apply {
        pageId = "pages/index"
        dataSourcePkgName = c.packageName
    }

    fun payload(course: Course, start: Long, now: Long): JSONObject {
        val date = Instant.ofEpochMilli(start).atZone(ZoneId.systemDefault())
        val minutes = requireNotNull(lessonMinutes(start - now))
        return JSONObject().put("course", course.name).put("room", course.classroom)
            .put("time", date.format(DateTimeFormatter.ofPattern("HH:mm", Locale.ROOT)))
            .put("target", date.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss", Locale.ROOT)))
            .put("countdown", org.json.JSONArray().put(date.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss", Locale.ROOT))).put("end")).put("minutes", minutes.toString()).put("start", start)
    }

    fun sync(c: Context, next: Pair<Course, Long>?) {
        try {
            val cfg = JSONObject(c.assets.open("lesson.json").bufferedReader().use { it.readText() })
            if (R.string.lesson_auth.let { c.getString(it) }.isBlank() || cfg.getInt("eventCode") != 20104 || cfg.getLong("intent_id") <= 0 ||
                listOf("service_id","event","policy_name").any { cfg.getString(it).isBlank() }) return
            val prefs = c.getSharedPreferences("lessonCloud", 0)
            val old = prefs.getString("instance", null)
            val id = next?.let { "${it.first.id}-${it.second}" }
            fun send(key: String, body: JSONObject?) {
                val params = JSONObject().put("service_id", cfg.getString("service_id"))
                    .put("intent_id", cfg.getLong("intent_id")).put("policy_name", cfg.getString("policy_name"))
                    .put("is_exited", body == null).put("instance_id", key)
                    .put("force_rebuild", body != null)
                SeedlingTool.updateIntelligentData(c, IntelligentData(System.currentTimeMillis(),
                    cfg.getInt("eventCode"), cfg.getString("event"), params, body, options(c), key))
            }
            if (old != null && old != id) {
                prefs.edit().remove("data").apply()
                send(old, null)
                prefs.edit().clear().apply()
            }
            if (next != null && id != null) {
                val body = payload(next.first, next.second, System.currentTimeMillis())
                prefs.edit().putString("instance", id).putString("data", body.toString()).apply()
                send(id, body)
            }
        } catch (e: Exception) { Log.w("LessonCloud","Seedling unavailable",e) }
    }
}

class LessonProvider : SeedlingCardWidgetProvider() {
    private val jobs = mutableMapOf<SeedlingCard, kotlinx.coroutines.Job>()
    private val scope = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.SupervisorJob() + kotlinx.coroutines.Dispatchers.IO)
    @Synchronized private fun stop(card: SeedlingCard) { jobs.remove(card)?.cancel() }
    @Synchronized private fun watch(c: Context, card: SeedlingCard) {
        stop(card)
        jobs[card] = scope.launch {
            while (isActive) {
                val remaining = render(c,card)
                if (remaining <= 60000L) break
                delay((remaining - 1) % 60000 + 1)
            }
        }
    }
    private fun render(c: Context, card: SeedlingCard): Long {
        val p = c.getSharedPreferences("lessonCloud",0)
        val instance = p.getString("instance", null) ?: return 0L
        if (instance != card.serviceInstanceId) return 0L
        val data = JSONObject(p.getString("data", null) ?: return 0L)
        val left = data.getLong("start") - System.currentTimeMillis()
        if (left in 1L..WINDOW && c.getSharedPreferences("timer",0).getBoolean("on",false))
            return try {
                updateData(card, data.put("minutes",lessonMinutes(left)), LessonCloud.options(c))
                left
            } catch (e: Exception) { Log.w("LessonCloud","Update failed",e); 0L }
        return 0L
    }
    override fun onCardCreate(context: Context, card: SeedlingCard) { render(context,card) }
    override fun onUpdateData(context: Context, card: SeedlingCard, data: Bundle) { render(context,card) }
    override fun onShow(context: Context, card: SeedlingCard) = watch(context,card)
    override fun onHide(context: Context, card: SeedlingCard) = stop(card)
    override fun onDestroy(context: Context, card: SeedlingCard) = stop(card)
    override fun onSubscribed(context: Context, card: SeedlingCard) {}
    override fun onUnSubscribed(context: Context, card: SeedlingCard) {}
    override fun onCardObserve(context: Context, clientName: String, cards: List<SeedlingCard>) {}
}




