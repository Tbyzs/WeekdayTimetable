package com.example.weekdaytimetable.data

class CourseRepository(private val dao: CourseDao, private val changed: () -> Unit = {}) {
    val courses = dao.observeCourses()

    suspend fun save(course: Course): Boolean {
        require(course.weekday in 1..5)
        require(course.period > 0)
        require(course.name.isNotBlank() && course.classroom.isNotBlank())
        val start = requireNotNull(course.startMinutes)
        val end = requireNotNull(course.endMinutes)
        require(start in 0..1439 && end in 0..1439 && end > start)
        if (course.id == 0L) {
            dao.insert(course).also { changed() }
            return true
        }
        return dao.update(course).also { changed() } > 0
    }

    suspend fun delete(id: Long) = dao.delete(id).also { changed() }
}




