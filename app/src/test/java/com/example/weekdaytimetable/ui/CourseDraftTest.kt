package com.example.weekdaytimetable.ui

import com.example.weekdaytimetable.R
import com.example.weekdaytimetable.data.formatCourseTime
import com.example.weekdaytimetable.data.parseCourseTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CourseDraftTest {
    private val validDraft = CourseDraft(
        weekday = 1, period = "1", name = "高等数学", classroom = "教学楼 A201",
        startTime = "08:00", endTime = "08:45",
    )

    @Test
    fun acceptsAllTeachingDays() {
        (1..5).forEach { assertNull(validDraft.copy(weekday = it).validationError()) }
    }

    @Test
    fun rejectsWeekendsAndInvalidDays() {
        listOf(0, 6, 7, 8).forEach {
            assertEquals(R.string.invalid_weekday, validDraft.copy(weekday = it).validationError())
        }
    }

    @Test
    fun rejectsInvalidPeriodWithoutOverflow() {
        listOf("", "0", "-1", "1.5", "abc", "99999999999999999999").forEach {
            assertEquals(R.string.invalid_period, validDraft.copy(period = it).validationError())
        }
    }

    @Test
    fun requiresNameAndClassroom() {
        assertEquals(R.string.invalid_name, validDraft.copy(name = "  ").validationError())
        assertEquals(R.string.invalid_room, validDraft.copy(classroom = "\n").validationError())
    }

    @Test
    fun requiresBothTimesForNewAndExistingCourses() {
        assertEquals(R.string.invalid_start_time, validDraft.copy(startTime = "").validationError())
        assertEquals(R.string.invalid_end_time, validDraft.copy(endTime = "").validationError())
        assertEquals(R.string.invalid_start_time, validDraft.copy(id = 1, startTime = "", endTime = "").validationError())
    }

    @Test
    fun rejectsEqualReversedAndOvernightTimes() {
        assertEquals(R.string.invalid_time_range, validDraft.copy(endTime = "08:00").validationError())
        assertEquals(R.string.invalid_time_range, validDraft.copy(endTime = "07:59").validationError())
        assertEquals(R.string.invalid_time_range, validDraft.copy(startTime = "23:00", endTime = "00:30").validationError())
    }

    @Test
    fun validatesTimeFormatAndBounds() {
        listOf("24:00", "08:60", "-1:00", "008:00", "08:0", "12:30:00", "abcd", "").forEach {
            assertNull(parseCourseTime(it))
        }
        assertEquals(0, parseCourseTime("00:00"))
        assertEquals(1439, parseCourseTime("23:59"))
        assertEquals(485, parseCourseTime("8:05"))
        assertEquals(485, parseCourseTime(" 08:05 "))
        assertNull(validDraft.copy(startTime = "00:00", endTime = "23:59").validationError())
    }

    @Test
    fun formatsAndParsesEveryMinute() {
        (0..1439).forEach { assertEquals(it, parseCourseTime(formatCourseTime(it))) }
        assertEquals("08:05", formatCourseTime(485))
    }
}
