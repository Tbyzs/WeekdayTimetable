package com.example.weekdaytimetable.data

import androidx.room.Database
import androidx.room.AutoMigration
import androidx.room.RoomDatabase

@Database(
    entities = [Course::class],
    version = 2,
    exportSchema = true,
    autoMigrations = [AutoMigration(from = 1, to = 2)],
)
abstract class TimetableDatabase : RoomDatabase() {
    abstract fun courseDao(): CourseDao
}
