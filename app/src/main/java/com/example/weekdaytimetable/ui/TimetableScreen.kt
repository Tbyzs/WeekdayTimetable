package com.example.weekdaytimetable.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.gestures.AnchoredDraggableState
import androidx.compose.foundation.gestures.DraggableAnchors
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.anchoredDraggable
import androidx.compose.foundation.gestures.snapTo
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.IconButton
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.IntOffset
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.example.weekdaytimetable.R
import com.example.weekdaytimetable.data.Course
import com.example.weekdaytimetable.data.formatCourseTime
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

@Composable
fun TimetableScreen(viewModel: TimetableViewModel) {
    var settingsOpen by rememberSaveable { mutableStateOf(false) }
    if (settingsOpen) ReminderSettings { settingsOpen = false }
    val today by viewModel.today.collectAsStateWithLifecycle()
    val selectedDay by viewModel.selectedDay.collectAsStateWithLifecycle()
    val listState by viewModel.listState.collectAsStateWithLifecycle()
    val draft by viewModel.editor.collectAsStateWithLifecycle()
    val saving by viewModel.saving.collectAsStateWithLifecycle()
    val editorError by viewModel.editorError.collectAsStateWithLifecycle()
    val weekdays = stringArrayResource(R.array.weekdays)
    val snackbar = remember { SnackbarHostState() }
    val resources = LocalResources.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var deletingId by rememberSaveable { mutableStateOf<Long?>(null) }
    val deletingCourse = listState.courses.find { it.id == deletingId }
    val courses = listState.courses.filter { it.weekday == selectedDay }

    LaunchedEffect(viewModel, lifecycleOwner, resources) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            viewModel.messages.collect { snackbar.showSnackbar(resources.getString(it)) }
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(snackbar) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { viewModel.openEditor() },
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text(stringResource(R.string.add_course)) },
            )
        },
    ) { insets ->
        Box(Modifier.fillMaxSize().padding(insets), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier.widthIn(max = 760.dp).fillMaxWidth(),
                contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 24.dp, bottom = 112.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {

                item(key = "header") {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f).padding(horizontal = 8.dp)) {
                            Text(stringResource(R.string.timetable_title), style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(8.dp))
                            val date = today.format(DateTimeFormatter.ofPattern("yyyy年M月d日", Locale.SIMPLIFIED_CHINESE))
                            Text("$date · ${weekdays[today.dayOfWeek.value - 1]}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        TextButton(onClick = { viewModel.selectDay(today.dayOfWeek.value) }) {
                            Text(stringResource(R.string.today))
                        }
                        IconButton(onClick = { settingsOpen = true }) {
                            Icon(Icons.Default.Settings, contentDescription = "设置")
                        }
                    }
                }
                item(key = "week") {
                    WeekSelector(today, selectedDay, viewModel::selectDay)
                }
                item(key = "day_title") {
                    Column(Modifier.padding(horizontal = 8.dp, vertical = 8.dp)) {
                        Text(stringResource(R.string.day_courses, weekdays[selectedDay - 1]), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                        if (!listState.loading && !listState.failed) {
                            Text(stringResource(R.string.course_count, courses.size), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                when {
                    listState.loading -> item(key = "loading") {
                        Column(Modifier.fillMaxWidth().padding(40.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            CircularProgressIndicator()
                            Text(stringResource(R.string.loading))
                        }
                    }
                    listState.failed -> item(key = "failed") {
                        Column(Modifier.fillMaxWidth().padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(stringResource(R.string.load_failed))
                            Button(onClick = viewModel::loadCourses) { Text(stringResource(R.string.retry)) }
                        }
                    }
                    courses.isEmpty() -> item(key = "empty") {
                        EmptyDay(weekend = selectedDay >= 6)
                    }
                    else -> items(courses, key = { it.id }) { course ->
                        CourseCard(course, onEdit = { viewModel.openEditor(course) }, onDelete = { deletingId = course.id })
                    }
                }
            }
        }
    }

    draft?.let {
        CourseEditor(
            draft = it,
            saving = saving,
            error = editorError,
            onChange = viewModel::updateDraft,
            onDismiss = viewModel::closeEditor,
            onSave = viewModel::saveCourse,
        )
    }
    deletingCourse?.let { course ->
        AlertDialog(
            onDismissRequest = { deletingId = null },
            title = { Text(stringResource(R.string.delete_title)) },
            text = { Text(stringResource(R.string.delete_message, weekdays[course.weekday - 1], course.period, course.name, course.classroom)) },
            confirmButton = {
                TextButton(onClick = {
                    deletingId = null
                    viewModel.deleteCourse(course.id)
                }) { Text(stringResource(R.string.delete), color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { deletingId = null }) { Text(stringResource(R.string.cancel)) } },
        )
    }
}

@Composable
private fun WeekSelector(today: LocalDate, selectedDay: Int, onSelect: (Int) -> Unit) {
    val shortDays = stringArrayResource(R.array.weekdays_short)
    val monday = today.with(DayOfWeek.MONDAY)
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val dayWidth = (maxWidth / 7).coerceAtLeast(48.dp)
        val availableWidth = maxWidth
        val scrollState = rememberScrollState()
        val density = LocalDensity.current
        LaunchedEffect(selectedDay, dayWidth, availableWidth, density) {
            val offset = with(density) { (dayWidth * selectedDay - availableWidth).roundToPx() }
            scrollState.animateScrollTo(offset.coerceAtLeast(0))
        }
        Row(Modifier.horizontalScroll(scrollState).selectableGroup()) {
            (1..7).forEach { day ->
                val selected = selectedDay == day
                Surface(
                    modifier = Modifier.width(dayWidth).padding(2.dp),
                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                    contentColor = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                    shape = RoundedCornerShape(18.dp),
                ) {
                    Column(
                        modifier = Modifier.selectable(selected = selected, role = Role.Tab, onClick = { onSelect(day) }).padding(vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(shortDays[day - 1], style = MaterialTheme.typography.labelLarge)
                        Text(monday.plusDays(day - 1L).dayOfMonth.toString(), style = MaterialTheme.typography.titleMedium)
                        if (day == today.dayOfWeek.value) {
                            Text(stringResource(R.string.today_marker), style = MaterialTheme.typography.labelSmall)
                        } else {
                            Spacer(Modifier.height(16.dp))
                        }
                    }
                }
            }
        }
    }
}

private enum class CourseSwipeState { Closed, Revealed }

@Composable
private fun CourseCard(course: Course, onEdit: () -> Unit, onDelete: () -> Unit) {
    val actionWidth = with(LocalDensity.current) { 144.dp.toPx() }
    val anchors = remember(actionWidth) {
        DraggableAnchors {
            CourseSwipeState.Closed at 0f
            CourseSwipeState.Revealed at -actionWidth
        }
    }
    val swipeState = remember { AnchoredDraggableState(CourseSwipeState.Closed, anchors) }
    val actionsVisible by remember { derivedStateOf { swipeState.offset < 0f } }
    SideEffect { swipeState.updateAnchors(anchors) }
    val scope = rememberCoroutineScope()
    val edit: () -> Unit = {
        scope.launch {
            swipeState.snapTo(CourseSwipeState.Closed)
            onEdit()
        }
    }
    val delete: () -> Unit = {
        scope.launch {
            swipeState.snapTo(CourseSwipeState.Closed)
            onDelete()
        }
    }
    val editLabel = stringResource(R.string.edit_named_course, course.name)
    val deleteLabel = stringResource(R.string.delete_named_course, course.name)
    Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp))) {
        if (actionsVisible) {
            Row(Modifier.matchParentSize(), horizontalArrangement = Arrangement.End) {
                Surface(
                    onClick = edit,
                    modifier = Modifier.width(72.dp).fillMaxHeight(),
                    color = MaterialTheme.colorScheme.primaryContainer,
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically), horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.Edit, contentDescription = null)
                        Text(stringResource(R.string.edit))
                    }
                }
                Surface(
                    onClick = delete,
                    modifier = Modifier.width(72.dp).fillMaxHeight(),
                    color = MaterialTheme.colorScheme.errorContainer,
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically), horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.Delete, contentDescription = null)
                        Text(stringResource(R.string.delete))
                    }
                }
            }
        }
        Card(
            modifier = Modifier.fillMaxWidth()
                .offset { IntOffset(swipeState.requireOffset().roundToInt(), 0) }
                .anchoredDraggable(swipeState, Orientation.Horizontal)
                .semantics(mergeDescendants = true) {
                    customActions = listOf(
                        CustomAccessibilityAction(editLabel) {
                            edit()
                            true
                        },
                        CustomAccessibilityAction(deleteLabel) {
                            delete()
                            true
                        },
                    )
                },
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        ) {
            Column(Modifier.padding(20.dp)) {
                Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(8.dp)) {
                    Text(stringResource(R.string.period_number, course.period), Modifier.padding(horizontal = 10.dp, vertical = 6.dp), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onPrimaryContainer)
                }
                Spacer(Modifier.height(8.dp))
                Text(course.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(10.dp))
                val start = course.startMinutes
                val end = course.endMinutes
                val timeLabel = if (start != null && end != null) {
                    stringResource(R.string.course_time_range, formatCourseTime(start), formatCourseTime(end))
                } else {
                    stringResource(R.string.course_time_missing)
                }
                Text(timeLabel, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(10.dp))
                Text(stringResource(R.string.classroom_label, course.classroom), style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun EmptyDay(weekend: Boolean) {
    Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp), color = MaterialTheme.colorScheme.surfaceContainerLow) {
        Column(Modifier.padding(horizontal = 28.dp, vertical = 40.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(stringResource(if (weekend) R.string.weekend_title else R.string.no_courses), style = MaterialTheme.typography.titleLarge)
            Text(stringResource(if (weekend) R.string.weekend_hint else R.string.no_courses_hint), style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CourseEditor(
    draft: CourseDraft,
    saving: Boolean,
    error: Int?,
    onChange: (CourseDraft) -> Unit,
    onDismiss: () -> Unit,
    onSave: () -> Unit,
) {
    val weekdays = stringArrayResource(R.array.weekdays)
    var expanded by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(if (draft.id == 0L) R.string.add_course else R.string.edit_course)) },
        text = {
            Column(Modifier.heightIn(max = 440.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { if (!saving) expanded = it }) {
                    OutlinedTextField(
                        value = weekdays[draft.weekday - 1],
                        onValueChange = {},
                        readOnly = true,
                        enabled = !saving,
                        label = { Text(stringResource(R.string.course_day)) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
                        modifier = Modifier.fillMaxWidth().menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable, enabled = !saving),
                    )
                    ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        (1..5).forEach { day ->
                            DropdownMenuItem(text = { Text(weekdays[day - 1]) }, onClick = {
                                onChange(draft.copy(weekday = day))
                                expanded = false
                            })
                        }
                    }
                }
                OutlinedTextField(
                    value = draft.period,
                    onValueChange = { onChange(draft.copy(period = it)) },
                    label = { Text(stringResource(R.string.course_period)) },
                    supportingText = { Text(stringResource(R.string.period_hint)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
                    singleLine = true,
                    enabled = !saving,
                    isError = error == R.string.invalid_period,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = draft.name,
                    onValueChange = { onChange(draft.copy(name = it)) },
                    label = { Text(stringResource(R.string.course_name)) },
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Next),
                    singleLine = true,
                    enabled = !saving,
                    isError = error == R.string.invalid_name,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = draft.classroom,
                    onValueChange = { onChange(draft.copy(classroom = it)) },
                    label = { Text(stringResource(R.string.course_room)) },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    singleLine = true,
                    enabled = !saving,
                    isError = error == R.string.invalid_room,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = draft.startTime,
                    onValueChange = { onChange(draft.copy(startTime = it)) },
                    label = { Text(stringResource(R.string.course_start_time)) },
                    supportingText = { Text(stringResource(R.string.time_input_hint)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii, imeAction = ImeAction.Next),
                    singleLine = true,
                    enabled = !saving,
                    isError = error == R.string.invalid_start_time || error == R.string.invalid_time_range,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = draft.endTime,
                    onValueChange = { onChange(draft.copy(endTime = it)) },
                    label = { Text(stringResource(R.string.course_end_time)) },
                    supportingText = { Text(stringResource(R.string.time_input_hint)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii, imeAction = ImeAction.Done),
                    singleLine = true,
                    enabled = !saving,
                    isError = error == R.string.invalid_end_time || error == R.string.invalid_time_range,
                    modifier = Modifier.fillMaxWidth(),
                )
                error?.let {
                    Text(stringResource(it), color = MaterialTheme.colorScheme.error, modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
                }
            }
        },
        confirmButton = { TextButton(onClick = onSave, enabled = !saving) { Text(stringResource(if (saving) R.string.saving else R.string.save)) } },
        dismissButton = { TextButton(onClick = onDismiss, enabled = !saving) { Text(stringResource(R.string.cancel)) } },
    )
}



@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
private fun ReminderSettings(close: () -> Unit) {
    androidx.compose.material3.ModalBottomSheet(onDismissRequest = close) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("设置", Modifier.weight(1f), style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold)
                TextButton(onClick = close) { Text("完成") }
            }
            Spacer(Modifier.height(16.dp))
            com.example.weekdaytimetable.TimerControl()
            Spacer(Modifier.height(24.dp))
        }
    }
}
