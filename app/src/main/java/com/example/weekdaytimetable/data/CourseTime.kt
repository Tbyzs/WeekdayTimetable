package com.example.weekdaytimetable.data

import java.util.Locale

/** Minutes since local midnight, using a 24-hour clock. */
fun parseCourseTime(value: String): Int? {
    val time = value.trim()
    if (!Regex("(?:[01]?[0-9]|2[0-3]):[0-5][0-9]").matches(time)) return null
    val (hour, minute) = time.split(':')
    return hour.toInt() * 60 + minute.toInt()
}

fun formatCourseTime(minutes: Int): String {
    require(minutes in 0..1439)
    return String.format(Locale.ROOT, "%02d:%02d", minutes / 60, minutes % 60)
}
