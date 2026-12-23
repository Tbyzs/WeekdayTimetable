package com.example.weekdaytimetable

import android.content.Context
import com.example.weekdaytimetable.data.Course

// Android Live Updates are handled by Countdown. Only the optional SDK needs an extra publisher.
internal object LessonCloud {
    @Suppress("UNUSED_PARAMETER")
    fun sync(c: Context, next: Pair<Course, Long>?) = Unit
}
