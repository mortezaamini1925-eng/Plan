package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddTask
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EventNote
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.ScheduleBlockEntity
import com.example.data.local.TaskEntity
import com.example.ui.HabitWithStats
import com.example.ui.SamanUiState
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.FocusTimerCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.TaskItemCard
import com.example.ui.components.habitIconForKey
import com.example.ui.theme.HabitColors
import com.example.util.JalaliDate
import com.example.util.LocalUsePersianDigits
import com.example.util.localize

@Composable
fun HomeScreen(
    state: SamanUiState,
    hasNotificationPermission: Boolean,
    onRequestNotificationPermission: () -> Unit,
    onOpenNewTask: () -> Unit,
    onOpenEditTask: (TaskEntity) -> Unit,
    onToggleTask: (TaskEntity) -> Unit,
    onDeleteTask: (TaskEntity) -> Unit,
    onOpenNewSchedule: () -> Unit,
    onOpenNewHabit: () -> Unit,
    onToggleHabitToday: (Long) -> Unit,
    onToggleSchedule: (ScheduleBlockEntity) -> Unit,
    onNavigateToTasks: () -> Unit,
    onNavigateToPlanning: () -> Unit,
    onNavigateToHabits: () -> Unit,
    onFocusStartPause: () -> Unit,
    onFocusReset: () -> Unit,
    onFocusCompleteEarly: () -> Unit,
    onFocusSelectPreset: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val usePersianDigits = LocalUsePersianDigits.current
    val todayKey = state.today.toDateKey()
    val todayTasks = state.tasks.filter { it.dueDateKey == todayKey || !it.isCompleted }.take(5)
    val todaySchedules = state.schedules.filter { it.dateKey == todayKey }

    val taskProgress = (state.todayTasksDone.toFloat() / state.settings.dailyTaskGoal.coerceAtLeast(1)).coerceIn(0f, 1f)
    val habitProgress = (state.todayHabitsDone.toFloat() / state.settings.dailyHabitGoal.coerceAtLeast(1)).coerceIn(0f, 1f)
    val focusProgress = (state.todayFocusMinutes.toFloat() / state.settings.dailyFocusMinutesGoal.coerceAtLeast(1)).coerceIn(0f, 1f)
    val overallScore = (((taskProgress + habitProgress + focusProgress) / 3f) * 100).toInt()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("home_screen"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Greeting Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    MaterialTheme.colorScheme.primary,
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.82f),
                                    MaterialTheme.colorScheme.tertiary.copy(alpha = 0.85f)
                                )
                            )
                        )
                        .padding(20.dp)
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "سلام، ${state.settings.userName}",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(Modifier.height(4.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.CalendarToday,
                                        contentDescription = "تاریخ امروز",
                                        tint = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.88f),
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = state.today.formatFull(usePersianDigits),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.92f)
                                    )
                                }
                            }
                            Surface(
                                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.18f),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "${overallScore.localize(usePersianDigits)}٪",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MaterialTheme.colorScheme.onPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "بهره‌وری امروز",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f)
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            DailyGoalMiniBar(
                                label = "وظایف",
                                valueText = "${state.todayTasksDone.localize(usePersianDigits)}/${state.settings.dailyTaskGoal.localize(usePersianDigits)}",
                                progress = taskProgress,
                                modifier = Modifier.weight(1f)
                            )
                            DailyGoalMiniBar(
                                label = "عادت‌ها",
                                valueText = "${state.todayHabitsDone.localize(usePersianDigits)}/${state.settings.dailyHabitGoal.localize(usePersianDigits)}",
                                progress = habitProgress,
                                modifier = Modifier.weight(1f)
                            )
                            DailyGoalMiniBar(
                                label = "تمرکز (دقیقه)",
                                valueText = "${state.todayFocusMinutes.localize(usePersianDigits)}/${state.settings.dailyFocusMinutesGoal.localize(usePersianDigits)}",
                                progress = focusProgress,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        // Notification permission prompt if needed on Android 13+
        if (!hasNotificationPermission) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.NotificationsActive,
                            contentDescription = "دسترسی اعلان",
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "اعلان‌های یادآور غیرفعال است",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Text(
                                text = "برای دریافت یادآور وظایف و عادت‌ها، مجوز اعلان را فعال کنید.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f)
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Button(
                            onClick = onRequestNotificationPermission,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.secondary
                            ),
                            modifier = Modifier.testTag("home_enable_notifications_btn")
                        ) {
                            Text("فعال‌سازی")
                        }
                    }
                }
            }
        }

        // Quick Actions
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickActionTile(
                    icon = Icons.Default.AddTask,
                    label = "وظیفه جدید",
                    onClick = onOpenNewTask,
                    testTag = "home_quick_add_task",
                    modifier = Modifier.weight(1f)
                )
                QuickActionTile(
                    icon = Icons.Default.EventNote,
                    label = "برنامه جدید",
                    onClick = onOpenNewSchedule,
                    testTag = "home_quick_add_schedule",
                    modifier = Modifier.weight(1f)
                )
                QuickActionTile(
                    icon = Icons.Default.Repeat,
                    label = "عادت جدید",
                    onClick = onOpenNewHabit,
                    testTag = "home_quick_add_habit",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Quick Focus Timer
        item {
            FocusTimerCard(
                timer = state.focusTimer,
                onStartPause = onFocusStartPause,
                onReset = onFocusReset,
                onCompleteEarly = onFocusCompleteEarly,
                onSelectPreset = onFocusSelectPreset
            )
        }

        // Today's Habits Check-in
        item {
            SectionHeader(
                title = "عادت‌های امروز",
                actionLabel = "مدیریت",
                onAction = onNavigateToHabits
            )
            Spacer(Modifier.height(8.dp))
            if (state.habitsWithStats.isEmpty()) {
                EmptyStateCard(
                    icon = Icons.Default.Repeat,
                    title = "هنوز عادتی ثبت نکرده‌اید",
                    subtitle = "عادت‌های روزانه خود مثل مطالعه، ورزش یا نوشیدن آب را اضافه کنید تا زنجیره موفقیت بسازید.",
                    actionLabel = "ساخت اولین عادت",
                    onAction = onOpenNewHabit,
                    testTag = "home_empty_habit_btn"
                )
            } else {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(state.habitsWithStats, key = { it.habit.id }) { item ->
                        HomeHabitChipCard(
                            item = item,
                            onToggle = { onToggleHabitToday(item.habit.id) }
                        )
                    }
                }
            }
        }

        // Today's Scheduled Activities
        item {
            SectionHeader(
                title = "برنامه زمانی امروز",
                actionLabel = "تقویم کامل",
                onAction = onNavigateToPlanning
            )
            Spacer(Modifier.height(8.dp))
            if (todaySchedules.isEmpty()) {
                EmptyStateCard(
                    icon = Icons.Default.Schedule,
                    title = "برنامه زمانی برای امروز ثبت نشده",
                    subtitle = "زمان‌های کار، مطالعه و استراحت امروز را بلوک‌بندی کنید تا یادآور هوشمند دریافت کنید.",
                    actionLabel = "افزودن به برنامه امروز",
                    onAction = onOpenNewSchedule,
                    testTag = "home_empty_schedule_btn"
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    todaySchedules.forEach { block ->
                        HomeScheduleRow(
                            block = block,
                            onToggle = { onToggleSchedule(block) }
                        )
                    }
                }
            }
        }

        // Today's & Pending Tasks
        item {
            SectionHeader(
                title = "وظایف پیش‌رو",
                actionLabel = "همه وظایف",
                onAction = onNavigateToTasks
            )
            Spacer(Modifier.height(8.dp))
        }

        if (todayTasks.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Default.AddTask,
                    title = "هیچ وظیفه‌ای ثبت نشده است",
                    subtitle = "کارهای مهم امروز خود را ثبت کنید تا با اولویت‌بندی و یادآورها هیچ چیز فراموش نشود.",
                    actionLabel = "افزودن اولین وظیفه",
                    onAction = onOpenNewTask,
                    testTag = "home_empty_task_btn"
                )
            }
        } else {
            items(todayTasks, key = { it.id }) { task ->
                TaskItemCard(
                    task = task,
                    onToggleComplete = { onToggleTask(task) },
                    onEdit = { onOpenEditTask(task) },
                    onDelete = { onDeleteTask(task) }
                )
            }
        }
    }
}

@Composable
private fun DailyGoalMiniBar(
    label: String,
    valueText: String,
    progress: Float,
    modifier: Modifier = Modifier
) {
    val animated by animateFloatAsState(targetValue = progress, animationSpec = spring(), label = "goal_bar")
    Surface(
        modifier = modifier,
        color = Color.White.copy(alpha = 0.14f),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.9f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = valueText,
                style = MaterialTheme.typography.titleSmall,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { animated },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(CircleShape),
                color = Color(0xFFFDE68A),
                trackColor = Color.White.copy(alpha = 0.25f)
            )
        }
    }
}

@Composable
private fun QuickActionTile(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    FilledTonalButton(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        contentPadding = PaddingValues(vertical = 12.dp, horizontal = 8.dp),
        modifier = modifier.testTag(testTag)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(imageVector = icon, contentDescription = label, modifier = Modifier.size(22.dp))
            Spacer(Modifier.height(4.dp))
            Text(text = label, style = MaterialTheme.typography.labelMedium, maxLines = 1)
        }
    }
}

@Composable
private fun HomeHabitChipCard(
    item: HabitWithStats,
    onToggle: () -> Unit
) {
    val usePersianDigits = LocalUsePersianDigits.current
    val accent = HabitColors[item.habit.colorIndex % HabitColors.size]
    Card(
        modifier = Modifier
            .width(148.dp)
            .testTag("home_habit_${item.habit.id}")
            .clickable(onClick = onToggle),
        colors = CardDefaults.cardColors(
            containerColor = if (item.isCompletedToday) accent.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(
            width = 1.dp,
            color = if (item.isCompletedToday) accent else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
        )
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(accent.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (item.isCompletedToday) Icons.Default.Check else habitIconForKey(item.habit.iconKey),
                        contentDescription = item.habit.title,
                        tint = accent,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.LocalFireDepartment,
                        contentDescription = "زنجیره",
                        tint = Color(0xFFD97706),
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(Modifier.width(2.dp))
                    Text(
                        text = item.currentStreak.localize(usePersianDigits),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = item.habit.title,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = if (item.isCompletedToday) "انجام شد" else "برای ثبت لمس کنید",
                style = MaterialTheme.typography.labelSmall,
                color = if (item.isCompletedToday) accent else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun HomeScheduleRow(
    block: ScheduleBlockEntity,
    onToggle: () -> Unit
) {
    val usePersianDigits = LocalUsePersianDigits.current
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (block.isCompleted) Icons.Filled.CheckCircle else Icons.Default.Timer,
                contentDescription = block.title,
                tint = if (block.isCompleted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = block.title,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${JalaliDate.formatMinutesOfDay(block.startMinutes, usePersianDigits)} تا ${JalaliDate.formatMinutesOfDay(block.endMinutes, usePersianDigits)} • ${block.category}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
