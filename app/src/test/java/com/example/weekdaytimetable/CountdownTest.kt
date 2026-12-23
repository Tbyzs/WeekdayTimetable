package com.example.weekdaytimetable
import com.example.weekdaytimetable.data.Course
import java.time.ZonedDateTime
import org.junit.Assert.*
import org.junit.Test

class CountdownTest {
    @Test fun independentWake() {
        val startMs = 10000000L
        assertEquals(startMs-WINDOW, nextWake(startMs,0L,null))
        assertEquals(startMs+3600000-WINDOW, nextWake(startMs,startMs-WINDOW,startMs+3600000))
        assertEquals(startMs,nextWake(startMs,startMs-1,startMs+600000))
        assertNull(nextWake(startMs,startMs-1,null))
    }
    @Test fun capsuleMinutes() {
        assertNull(lessonMinutes(WINDOW+1))
        assertEquals("25", lessonMinutes(WINDOW))
        assertEquals("25", lessonMinutes(WINDOW-59999))
        assertEquals("24", lessonMinutes(WINDOW-60000))
        assertEquals("1", lessonMinutes(1))
        assertNull(lessonMinutes(0))
        assertNull(lessonMinutes(-1))
    }
    private val start = ZonedDateTime.parse("2026-12-21T08:00:00+08:00")
    private val courses = listOf(Course(1,1,1,"Math","302",480,525))
    @Test fun window() {
        val now = start.minusMinutes(25)
        assertEquals(WINDOW, upcoming(courses, now)!!.second - now.toInstant().toEpochMilli())
        assertTrue(upcoming(courses, now.minusSeconds(1))!!.second - now.minusSeconds(1).toInstant().toEpochMilli() > WINDOW)
    }
    @Test fun rollover() {
        assertEquals(start.plusWeeks(1).toInstant().toEpochMilli(), upcoming(courses,start)!!.second)
        assertNull(upcoming(emptyList(),start))
    }
    @Test fun nextClass() {
        val all = courses + courses.first().copy(startMinutes=490)
        assertEquals(start.plusMinutes(10).toInstant().toEpochMilli(),upcoming(all,start)!!.second)
    }
}


