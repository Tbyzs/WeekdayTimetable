package com.example.weekdaytimetable.ui

import android.database.sqlite.SQLiteConstraintException
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.weekdaytimetable.R
import com.example.weekdaytimetable.TimetableApplication
import com.example.weekdaytimetable.data.Course
import com.example.weekdaytimetable.data.CourseRepository
import com.example.weekdaytimetable.data.formatCourseTime
import com.example.weekdaytimetable.data.parseCourseTime
import java.time.LocalDate
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

data class CourseListState(
    val courses: List<Course> = emptyList(),
    val loading: Boolean = true,
    val failed: Boolean = false,
)

class TimetableViewModel(
    private val repository: CourseRepository,
    private val savedState: SavedStateHandle,
) : ViewModel() {
    private val _today = MutableStateFlow(LocalDate.now())
    val today = _today.asStateFlow()
    val selectedDay = savedState.getStateFlow("selectedDay", _today.value.dayOfWeek.value)
    val editor = savedState.getStateFlow<CourseDraft?>("editor", null)
    private val _listState = MutableStateFlow(CourseListState())
    val listState = _listState.asStateFlow()
    private val _saving = MutableStateFlow(false)
    val saving: StateFlow<Boolean> = _saving.asStateFlow()
    private val _editorError = MutableStateFlow<Int?>(null)
    val editorError = _editorError.asStateFlow()
    private val messageChannel = Channel<Int>(Channel.BUFFERED)
    val messages = messageChannel.receiveAsFlow()
    private var loadJob: Job? = null

    init {
        refreshDate()
        loadCourses()
    }

    fun loadCourses() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _listState.value = _listState.value.copy(loading = true, failed = false)
            try {
                repository.courses.collect { _listState.value = CourseListState(courses = it, loading = false) }
            } catch (exception: CancellationException) {
                throw exception
            } catch (_: Exception) {
                _listState.value = _listState.value.copy(loading = false, failed = true)
            }
        }
    }

    fun refreshDate() {
        val currentDate = LocalDate.now()
        _today.value = currentDate
        if (savedState.get<Boolean>("followsToday") != false) {
            savedState["selectedDay"] = currentDate.dayOfWeek.value
        }
    }

    fun selectDay(day: Int) {
        require(day in 1..7)
        savedState["selectedDay"] = day
        savedState["followsToday"] = day == today.value.dayOfWeek.value
    }

    fun openEditor(course: Course? = null) {
        if (_saving.value) return
        savedState["editor"] = course?.let {
            CourseDraft(
                id = it.id,
                weekday = it.weekday,
                period = it.period.toString(),
                name = it.name,
                classroom = it.classroom,
                startTime = it.startMinutes?.let(::formatCourseTime).orEmpty(),
                endTime = it.endMinutes?.let(::formatCourseTime).orEmpty(),
            )
        } ?: CourseDraft(weekday = selectedDay.value.takeIf { it <= 5 } ?: 1)
        _editorError.value = null
    }

    fun updateDraft(draft: CourseDraft) {
        if (_saving.value) return
        savedState["editor"] = draft
        _editorError.value = null
    }

    fun closeEditor() {
        if (_saving.value) return
        savedState["editor"] = null
        _editorError.value = null
    }

    fun saveCourse() {
        if (_saving.value) return
        val draft = editor.value ?: return
        _editorError.value = draft.validationError()
        if (_editorError.value != null) return
        _saving.value = true
        viewModelScope.launch {
            try {
                val course = Course(
                    id = draft.id,
                    weekday = draft.weekday,
                    period = draft.period.toInt(),
                    name = draft.name.trim(),
                    classroom = draft.classroom.trim(),
                    startMinutes = parseCourseTime(draft.startTime),
                    endMinutes = parseCourseTime(draft.endTime),
                )
                if (repository.save(course)) {
                    selectDay(draft.weekday)
                    savedState["editor"] = null
                    messageChannel.send(R.string.saved)
                } else {
                    _editorError.value = R.string.course_missing
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (_: SQLiteConstraintException) {
                _editorError.value = R.string.duplicate_period
            } catch (_: Exception) {
                _editorError.value = R.string.save_failed
            } finally {
                _saving.value = false
            }
        }
    }

    fun deleteCourse(id: Long) {
        viewModelScope.launch {
            try {
                repository.delete(id)
                messageChannel.send(R.string.deleted)
            } catch (exception: CancellationException) {
                throw exception
            } catch (_: Exception) {
                messageChannel.send(R.string.delete_failed)
            }
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as TimetableApplication
                TimetableViewModel(app.repository, createSavedStateHandle())
            }
        }
    }
}
