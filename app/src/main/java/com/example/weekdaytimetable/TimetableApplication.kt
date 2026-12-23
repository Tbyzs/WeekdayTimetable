package com.example.weekdaytimetable

import android.app.Application
import androidx.room.Room
import com.example.weekdaytimetable.data.CourseRepository
import com.example.weekdaytimetable.data.TimetableDatabase

class TimetableApplication : Application() {
    private val database by lazy {
        Room.databaseBuilder(applicationContext, TimetableDatabase::class.java, "timetable.db").build()
    }
    val repository by lazy { CourseRepository(database.courseDao()) { Countdown.refresh(this) } }
}

