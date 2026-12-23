package com.example.weekdaytimetable.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/** ISO weekday values are Monday = 1 through Sunday = 7. */
@Entity(tableName = "courses", indices = [Index(value = ["weekday", "period"], unique = true)])
data class Course(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val weekday: Int,
    val period: Int,
    val name: String,
    val classroom: String,
    val startMinutes: Int? = null,
    val endMinutes: Int? = null,
)
