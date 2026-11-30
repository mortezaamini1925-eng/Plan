package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EventNote
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.data.local.ScheduleBlockEntity
import com.example.data.local.TaskEntity
import com.example.ui.SamanUiState
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.FocusTimerCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.TaskItemCard
import com.example.util.JalaliDate
import com.example.util.LocalUsePersianDigits
import com.example.util.localize

@Composable
fun PlanningScreen(
    state: SamanUiState,
    onSelectDate: (JalaliDate) -> Unit,
    onAddSchedule: (JalaliDate) -> Unit,
    onEditSchedule: (ScheduleBlockEntity) -> Unit,
    onToggleSchedule: (ScheduleBlockEntity) -> Unit,
    onDeleteSchedule: (ScheduleBlockEntity) -> Unit,
    onEditTask: (TaskEntity) -> Unit,
    onToggleTask: (TaskEntity) -> Unit,
    onDeleteTask: (TaskEntity) -> Unit,
    onFocusStartPause: () -> Unit,
    onFocusReset: () -> Unit,
    onFocusCompleteEarly: () -> Unit,
    onFocusSelectPreset: (Int) -> Unit,
    onFocusLabelChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val usePersianDigits = LocalUsePersianDigits.current
    val selectedDate = state.selectedPlanningDate
    val selectedKey = selectedDate.toDateKey()

    var showMonthCalendar by remember { mutableStateOf(false) }
    var displayYear by remember(selectedDate) { mutableIntStateOf(selectedDate.year) }
    var displayMonth by remember(selectedDate) { mutableIntStateOf(selectedDate.month) }

    val daySchedules = remember(state.schedules, selectedKey) {
        state.schedules.filter { it.dateKey == selectedKey }.sortedBy { it.startMinutes }
    }
    val dayTasks = remember(state.tasks, selectedKey) {
        state.tasks.filter { it.dueDateKey == selectedKey }
    }
    val activeDateKeys = remember(state.schedules, state.tasks) {
        (state.schedules.map { it.dateKey } + state.tasks.map { it.dueDateKey }).toSet()
    }

    val startOfWeekOffset = selectedDate.dayOfWeek()
    val weekDates = remember(selectedDate) {
        (0..6).map { selectedDate.plusDays(it - startOfWeekOffset) }
    }

    Scaffold(
        modifier = modifier.fillMaxSize().testTag("planning_screen"),
        floatingActionButton = {
            FloatingActionButton(
                onClick = { onAddSchedule(selectedDate) },
                modifier = Modifier.testTag("planning_add_fab")
            ) {
                Icon(Icons.Default.Add, contentDescription = "افزودن فعالیت برنامه‌ریزی")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "برنامه‌ریزی و تقویم جلالی",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = selectedDate.formatFull(usePersianDigits),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Row {
                        if (selectedDate != state.today) {
                            TextButton(onClick = { onSelectDate(state.today) }) {
                                Text("امروز")
                            }
                        }
                        IconButton(
                            onClick = { showMonthCalendar = !showMonthCalendar },
                            modifier = Modifier.testTag("planning_toggle_calendar_btn")
                        ) {
                            Icon(
                                imageVector = if (showMonthCalendar) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                contentDescription = "نمایش تقویم ماهانه"
                            )
                        }
                    }
                }
            }

            // Week Strip or Expandable Month Calendar
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        if (!showMonthCalendar) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Default.CalendarMonth,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = "${selectedDate.monthName()} ${selectedDate.year.localize(usePersianDigits)}",
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                }
                                TextButton(onClick = { showMonthCalendar = true }) {
                                    Text("تقویم ماه")
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                weekDates.forEach { date ->
                                    val isSelected = date == selectedDate
                                    val isToday = date == state.today
                                    val hasEvents = date.toDateKey() in activeDateKeys
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(
                                                when {
                                                    isSelected -> MaterialTheme.colorScheme.primary
                                                    isToday -> MaterialTheme.colorScheme.primaryContainer
                                                    else -> MaterialTheme.colorScheme.surface
                                                }
                                            )
                                            .clickable { onSelectDate(date) }
                                            .padding(vertical = 8.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = date.dayOfWeekShort(),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = date.day.localize(usePersianDigits),
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        Box(
                                            modifier = Modifier
                                                .size(5.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    when {
                                                        hasEvents && isSelected -> MaterialTheme.colorScheme.onPrimary
                                                        hasEvents -> MaterialTheme.colorScheme.secondary
                                                        else -> MaterialTheme.colorScheme.surface.copy(alpha = 0f)
                                                    }
                                                )
                                        )
                                    }
                                }
                            }
                        }

                        AnimatedVisibility(visible = showMonthCalendar) {
                            JalaliMonthGrid(
                                displayYear = displayYear,
                                displayMonth = displayMonth,
                                selectedDate = selectedDate,
                                today = state.today,
                                activeDateKeys = activeDateKeys,
                                onPrevMonth = {
                                    if (displayMonth == 1) {
                                        displayMonth = 12
                                        displayYear--
                                    } else displayMonth--
                                },
                                onNextMonth = {
                                    if (displayMonth == 12) {
                                        displayMonth = 1
                                        displayYear++
                                    } else displayMonth++
                                },
                                onSelectDate = onSelectDate
                            )
                        }
                    }
                }
            }

            // Day Schedule Blocks
            item {
                SectionHeader(
                    title = "برنامه زمانی روز",
                    actionLabel = "+ افزودن",
                    onAction = { onAddSchedule(selectedDate) }
                )
            }

            if (daySchedules.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Default.EventNote,
                        title = "برنامه‌ای برای این روز ثبت نشده",
                        subtitle = "زمان‌های کار، جلسه یا مطالعه این روز را برنامه‌ریزی کنید.",
                        actionLabel = "ثبت فعالیت زمان‌بندی‌شده",
                        onAction = { onAddSchedule(selectedDate) },
                        testTag = "planning_empty_add_btn"
                    )
                }
            } else {
                items(daySchedules, key = { it.id }) { block ->
                    ScheduleBlockCard(
                        block = block,
                        onToggle = { onToggleSchedule(block) },
                        onEdit = { onEditSchedule(block) },
                        onDelete = { onDeleteSchedule(block) }
                    )
                }
            }

            // Tasks due on selected day
            if (dayTasks.isNotEmpty()) {
                item {
                    SectionHeader(title = "وظایف این تاریخ")
                }
                items(dayTasks, key = { "plan_task_${it.id}" }) { task ->
                    TaskItemCard(
                        task = task,
                        onToggleComplete = { onToggleTask(task) },
                        onEdit = { onEditTask(task) },
                        onDelete = { onDeleteTask(task) }
                    )
                }
            }

            // Focus Session Section
            item {
                SectionHeader(title = "جلسه تمرکز و پومودورو")
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = state.focusTimer.label,
                    onValueChange = onFocusLabelChange,
                    label = { Text("موضوع جلسه تمرکز") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp)
                )
                FocusTimerCard(
                    timer = state.focusTimer,
                    onStartPause = onFocusStartPause,
                    onReset = onFocusReset,
                    onCompleteEarly = onFocusCompleteEarly,
                    onSelectPreset = onFocusSelectPreset
                )
            }

            // Recent Focus Sessions
            if (state.focusSessions.isNotEmpty()) {
                item {
                    SectionHeader(title = "جلسات تمرکز ثبت‌شده")
                }
                items(state.focusSessions.take(5), key = { "focus_${it.id}" }) { session ->
                    val jDate = JalaliDate.parseDateKey(session.dateKey)
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(session.label, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = jDate?.formatFull(usePersianDigits) ?: session.dateKey,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(
                                    text = "${session.durationMinutes.localize(usePersianDigits)} دقیقه",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun JalaliMonthGrid(
    displayYear: Int,
    displayMonth: Int,
    selectedDate: JalaliDate,
    today: JalaliDate,
    activeDateKeys: Set<String>,
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onSelectDate: (JalaliDate) -> Unit
) {
    val usePersianDigits = LocalUsePersianDigits.current
    val daysInMonth = JalaliDate.daysInMonth(displayYear, displayMonth)
    val firstDayOffset = JalaliDate(displayYear, displayMonth, 1).dayOfWeek()

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onPrevMonth) {
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "ماه قبل")
            }
            Text(
                text = "${JalaliDate.MONTH_NAMES[displayMonth - 1]} ${displayYear.localize(usePersianDigits)}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            IconButton(onClick = onNextMonth) {
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "ماه بعد")
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            JalaliDate.WEEKDAY_SHORT_NAMES.forEach {
                Text(
                    text = it,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        val rows = (firstDayOffset + daysInMonth + 6) / 7
        for (r in 0 until rows) {
            Row(modifier = Modifier.fillMaxWidth()) {
                for (c in 0 until 7) {
                    val dayNum = r * 7 + c - firstDayOffset + 1
                    if (dayNum in 1..daysInMonth) {
                        val date = JalaliDate(displayYear, displayMonth, dayNum)
                        val isSelected = date == selectedDate
                        val isToday = date == today
                        val hasEvents = date.toDateKey() in activeDateKeys
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .padding(2.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        isSelected -> MaterialTheme.colorScheme.primary
                                        isToday -> MaterialTheme.colorScheme.primaryContainer
                                        else -> MaterialTheme.colorScheme.surface
                                    }
                                )
                                .border(
                                    width = if (isToday && !isSelected) 1.dp else 0.dp,
                                    color = if (isToday && !isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                                    shape = CircleShape
                                )
                                .clickable { onSelectDate(date) },
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = dayNum.localize(usePersianDigits),
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                )
                                if (hasEvents) {
                                    Box(
                                        modifier = Modifier
                                            .size(4.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (isSelected) MaterialTheme.colorScheme.onPrimary
                                                else MaterialTheme.colorScheme.secondary
                                            )
                                    )
                                }
                            }
                        }
                    } else {
                        Spacer(Modifier.weight(1f).aspectRatio(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun ScheduleBlockCard(
    block: ScheduleBlockEntity,
    onToggle: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val usePersianDigits = LocalUsePersianDigits.current
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onEdit),
        colors = CardDefaults.cardColors(
            containerColor = if (block.isCompleted) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            else MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onToggle) {
                Icon(
                    imageVector = if (block.isCompleted) Icons.Filled.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                    contentDescription = "تکمیل برنامه",
                    tint = if (block.isCompleted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
                )
            }
            Column(modifier = Modifier.weight(1f).padding(horizontal = 6.dp)) {
                Text(
                    text = block.title,
                    style = MaterialTheme.typography.titleMedium,
                    textDecoration = if (block.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                )
                if (block.notes.isNotBlank()) {
                    Text(
                        text = block.notes,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.height(6.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "${JalaliDate.formatMinutesOfDay(block.startMinutes, usePersianDigits)} - ${JalaliDate.formatMinutesOfDay(block.endMinutes, usePersianDigits)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = block.category,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    if (block.reminderEnabled && !block.isCompleted) {
                        Icon(
                            imageVector = Icons.Default.NotificationsActive,
                            contentDescription = "اعلان فعال",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
            IconButton(onClick = onEdit, modifier = Modifier.size(40.dp)) {
                Icon(Icons.Default.Edit, contentDescription = "ویرایش", modifier = Modifier.size(18.dp))
            }
            IconButton(onClick = onDelete, modifier = Modifier.size(40.dp)) {
                Icon(
                    Icons.Default.DeleteOutline,
                    contentDescription = "حذف",
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
