package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.HabitEntity
import com.example.ui.HabitWithStats
import com.example.ui.SamanUiState
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.habitIconForKey
import com.example.ui.theme.HabitColors
import com.example.util.JalaliDate
import com.example.util.LocalUsePersianDigits
import com.example.util.formatHourMinute
import com.example.util.localize

@Composable
fun HabitsScreen(
    state: SamanUiState,
    onAddHabit: () -> Unit,
    onEditHabit: (HabitEntity) -> Unit,
    onToggleHabitDate: (Long, String) -> Unit,
    onDeleteHabit: (HabitEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val usePersianDigits = LocalUsePersianDigits.current
    val today = state.today
    val todayOffset = today.dayOfWeek()
    val currentWeekDates = remember(today) {
        (0..6).map { today.plusDays(it - todayOffset) }
    }

    Scaffold(
        modifier = modifier.fillMaxSize().testTag("habits_screen"),
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddHabit,
                modifier = Modifier.testTag("habits_add_fab")
            ) {
                Icon(Icons.Default.Add, contentDescription = "افزودن عادت جدید")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Text(
                    text = "مدیریت عادت‌ها",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            // Summary KPI Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HabitStatBox(
                        title = "عادت‌های فعال",
                        value = state.habitsWithStats.size.localize(usePersianDigits),
                        modifier = Modifier.weight(1f)
                    )
                    HabitStatBox(
                        title = "انجام‌شده امروز",
                        value = "${state.todayHabitsDone.localize(usePersianDigits)}/${state.habitsWithStats.size.localize(usePersianDigits)}",
                        modifier = Modifier.weight(1f)
                    )
                    HabitStatBox(
                        title = "بهترین زنجیره",
                        value = "${state.bestHabitStreakOverall.localize(usePersianDigits)} روز",
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            if (state.habitsWithStats.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Default.Repeat,
                        title = "هنوز عادتی تعریف نکرده‌اید",
                        subtitle = "با ساخت عادت‌های روزانه و ثبت مستمر آن‌ها، زنجیره موفقیت خود را بسازید و هر شب یادآور دریافت کنید.",
                        actionLabel = "ساخت عادت جدید",
                        onAction = onAddHabit,
                        testTag = "habits_empty_add_btn"
                    )
                }
            } else {
                items(state.habitsWithStats, key = { it.habit.id }) { item ->
                    HabitCard(
                        item = item,
                        today = today,
                        weekDates = currentWeekDates,
                        onToggleDate = { dateKey -> onToggleHabitDate(item.habit.id, dateKey) },
                        onEdit = { onEditHabit(item.habit) },
                        onDelete = { onDeleteHabit(item.habit) }
                    )
                }
            }
        }
    }
}

@Composable
private fun HabitStatBox(
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun HabitCard(
    item: HabitWithStats,
    today: JalaliDate,
    weekDates: List<JalaliDate>,
    onToggleDate: (String) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val usePersianDigits = LocalUsePersianDigits.current
    val accent = HabitColors[item.habit.colorIndex % HabitColors.size]
    val todayKey = today.toDateKey()
    val buttonContainer by animateColorAsState(
        targetValue = if (item.isCompletedToday) accent else MaterialTheme.colorScheme.surfaceVariant,
        animationSpec = spring(),
        label = "habit_btn_bg"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("habit_card_${item.habit.id}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(accent.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = habitIconForKey(item.habit.iconKey),
                        contentDescription = item.habit.title,
                        tint = accent,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Spacer(Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.habit.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(3.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = accent.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = item.habit.category,
                                style = MaterialTheme.typography.labelSmall,
                                color = accent,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                        if (item.habit.reminderHour != null) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.NotificationsActive,
                                    contentDescription = "یادآور",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(Modifier.width(3.dp))
                                Text(
                                    text = formatHourMinute(
                                        item.habit.reminderHour,
                                        item.habit.reminderMinute ?: 0,
                                        usePersianDigits
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.LocalFireDepartment,
                        contentDescription = "زنجیره روزانه",
                        tint = Color(0xFFD97706),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(2.dp))
                    Text(
                        text = "${item.currentStreak.localize(usePersianDigits)} روز",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            // 7-day Jalali Week Strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                weekDates.forEach { date ->
                    val key = date.toDateKey()
                    val done = key in item.weekCompletedKeys
                    val isToday = date == today
                    val isFuture = date > today
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(enabled = !isFuture) { onToggleDate(key) }
                            .padding(horizontal = 4.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = date.dayOfWeekShort(),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isToday) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal
                        )
                        Spacer(Modifier.height(6.dp))
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        done -> accent
                                        isFuture -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                                        else -> MaterialTheme.colorScheme.surfaceVariant
                                    }
                                )
                                .border(
                                    width = if (isToday && !done) 1.5.dp else 0.dp,
                                    color = if (isToday && !done) accent else Color.Transparent,
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (done) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "انجام شده",
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            } else {
                                Text(
                                    text = date.day.localize(usePersianDigits),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isFuture) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                                    else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (item.isCompletedToday) {
                    Button(
                        onClick = { onToggleDate(todayKey) },
                        colors = ButtonDefaults.buttonColors(containerColor = buttonContainer),
                        modifier = Modifier.weight(1f).testTag("habit_toggle_today_${item.habit.id}")
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("امروز ثبت شد")
                    }
                } else {
                    OutlinedButton(
                        onClick = { onToggleDate(todayKey) },
                        modifier = Modifier.weight(1f).testTag("habit_toggle_today_${item.habit.id}")
                    ) {
                        Text("ثبت انجام امروز")
                    }
                }

                Spacer(Modifier.width(8.dp))
                IconButton(onClick = onEdit, modifier = Modifier.size(44.dp)) {
                    Icon(Icons.Default.Edit, contentDescription = "ویرایش عادت", modifier = Modifier.size(20.dp))
                }
                IconButton(onClick = onDelete, modifier = Modifier.size(44.dp)) {
                    Icon(
                        Icons.Default.DeleteOutline,
                        contentDescription = "حذف عادت",
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}
