package com.example.weekdaytimetable.ui

import android.os.Parcelable
import com.example.weekdaytimetable.R
import com.example.weekdaytimetable.data.parseCourseTime
import kotlinx.parcelize.Parcelize

@Parcelize
data class CourseDraft(
    val id: Long = 0,
    val weekday: Int = 1,
    val period: String = "",
    val name: String = "",
    val classroom: String = "",
    val startTime: String = "",
    val endTime: String = "",
) : Parcelable

fun CourseDraft.validationError(): Int? {
    val start = parseCourseTime(startTime)
    val end = parseCourseTime(endTime)
    return when {
        weekday !in 1..5 -> R.string.invalid_weekday
        period.toIntOrNull()?.let { it > 0 } != true -> R.string.invalid_period
        name.isBlank() -> R.string.invalid_name
        classroom.isBlank() -> R.string.invalid_room
        start == null -> R.string.invalid_start_time
        end == null -> R.string.invalid_end_time
        end <= start -> R.string.invalid_time_range
        else -> null
    }
}
