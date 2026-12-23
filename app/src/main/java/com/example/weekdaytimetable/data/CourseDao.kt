package com.example.weekdaytimetable.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface CourseDao {
    @Query("SELECT * FROM courses ORDER BY weekday, period, id")
    fun observeCourses(): Flow<List<Course>>

    @Insert
    suspend fun insert(course: Course): Long

    @Update
    suspend fun update(course: Course): Int

    @Query("DELETE FROM courses WHERE id = :id")
    suspend fun delete(id: Long)
}
