package com.example.ui.screens

import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.SamanUiState
import com.example.ui.components.PersianTimePickerDialog
import com.example.ui.theme.AccentPalette
import com.example.ui.theme.ThemeMode
import com.example.util.LocalUsePersianDigits
import com.example.util.formatHourMinute
import com.example.util.localize

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    state: SamanUiState,
    hasNotificationPermission: Boolean,
    onRequestNotificationPermission: () -> Unit,
    onUpdateProfile: (name: String, bio: String, avatarIndex: Int) -> Unit,
    onUpdateThemeMode: (ThemeMode) -> Unit,
    onUpdateAccentPalette: (AccentPalette) -> Unit,
    onUpdateDynamicColor: (Boolean) -> Unit,
    onUpdatePersianDigits: (Boolean) -> Unit,
    onUpdateDailyGoals: (Int, Int, Int, Int) -> Unit,
    onUpdateNotifToggles: (Boolean, Boolean, Boolean, Boolean, Boolean) -> Unit,
    onUpdateNotifTimes: (Int, Int, Int, Int) -> Unit,
    onSendTestNotification: () -> Unit,
    onClearAllData: () -> Unit,
    modifier: Modifier = Modifier
) {
    val usePersianDigits = LocalUsePersianDigits.current
    val settings = state.settings

    var showEditProfile by remember { mutableStateOf(false) }
    var showEditGoals by remember { mutableStateOf(false) }
    var showClearConfirm by remember { mutableStateOf(false) }
    var pickingMorningTime by remember { mutableStateOf(false) }
    var pickingHabitTime by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxSize().testTag("profile_screen"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // User Profile Header Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
            ) {
                Column {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(126.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_profile_banner),
                            contentDescription = "تصویر پس‌زمینه پروفایل",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color.Transparent, Color.Black.copy(alpha = 0.35f))
                                    )
                                )
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_avatar_default),
                            contentDescription = "آواتار کاربر",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .border(2.dp, MaterialTheme.colorScheme.primary, CircleShape)
                        )
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = settings.userName,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = settings.userBio,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(
                            onClick = { showEditProfile = true },
                            modifier = Modifier.testTag("profile_edit_btn")
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = "ویرایش پروفایل")
                        }
                    }
                }
            }
        }

        // Productivity Statistics & 7-day Jalali Chart
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.BarChart,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "آمار و گزارش عملکرد",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StatBadge(
                            value = state.totalTasksCompleted.localize(usePersianDigits),
                            label = "کل وظایف انجام‌شده",
                            modifier = Modifier.weight(1f)
                        )
                        StatBadge(
                            value = "${state.totalFocusMinutesAllTime.localize(usePersianDigits)} د",
                            label = "مجموع تمرکز",
                            modifier = Modifier.weight(1f)
                        )
                        StatBadge(
                            value = "${state.bestHabitStreakOverall.localize(usePersianDigits)} روز",
                            label = "بهترین زنجیره",
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = "عملکرد ۷ روز گذشته (وظایف + عادت‌ها)",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(10.dp))
                    WeeklyProductivityChart(points = state.last7DaysStats)
                }
            }
        }

        // Daily Goals & Productivity Target
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Flag, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "اهداف روزانه و هدف بهره‌وری",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        TextButton(
                            onClick = { showEditGoals = true },
                            modifier = Modifier.testTag("profile_edit_goals_btn")
                        ) {
                            Text("تنظیم")
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    GoalSummaryRow("هدف وظایف روزانه", "${settings.dailyTaskGoal.localize(usePersianDigits)} وظیفه")
                    GoalSummaryRow("هدف عادت‌های روزانه", "${settings.dailyHabitGoal.localize(usePersianDigits)} عادت")
                    GoalSummaryRow("هدف بهره‌وری (تمرکز روزانه)", "${settings.dailyFocusMinutesGoal.localize(usePersianDigits)} دقیقه")
                    GoalSummaryRow("مدت پیش‌فرض جلسه تمرکز", "${settings.defaultFocusDuration.localize(usePersianDigits)} دقیقه")
                }
            }
        }

        // Notification Settings
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.Notifications,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "تنظیمات اعلان‌ها",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    if (!hasNotificationPermission) {
                        Spacer(Modifier.height(10.dp))
                        FilledTonalButton(
                            onClick = onRequestNotificationPermission,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.NotificationsActive, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("صدور مجوز نمایش اعلان‌ها")
                        }
                    }
                    Spacer(Modifier.height(8.dp))

                    SettingSwitchRow(
                        title = "یادآور وظایف",
                        checked = settings.notifTasksEnabled,
                        onCheckedChange = {
                            onUpdateNotifToggles(it, settings.notifDeadlinesEnabled, settings.notifHabitsEnabled, settings.notifScheduleEnabled, settings.notifFocusEnabled)
                        }
                    )
                    SettingSwitchRow(
                        title = "هشدار نزدیک شدن سررسید",
                        checked = settings.notifDeadlinesEnabled,
                        onCheckedChange = {
                            onUpdateNotifToggles(settings.notifTasksEnabled, it, settings.notifHabitsEnabled, settings.notifScheduleEnabled, settings.notifFocusEnabled)
                        }
                    )
                    SettingSwitchRow(
                        title = "یادآور عادت‌ها",
                        checked = settings.notifHabitsEnabled,
                        onCheckedChange = {
                            onUpdateNotifToggles(settings.notifTasksEnabled, settings.notifDeadlinesEnabled, it, settings.notifScheduleEnabled, settings.notifFocusEnabled)
                        }
                    )
                    SettingSwitchRow(
                        title = "اعلان فعالیت‌های برنامه‌ریزی‌شده",
                        checked = settings.notifScheduleEnabled,
                        onCheckedChange = {
                            onUpdateNotifToggles(settings.notifTasksEnabled, settings.notifDeadlinesEnabled, settings.notifHabitsEnabled, it, settings.notifFocusEnabled)
                        }
                    )
                    SettingSwitchRow(
                        title = "اعلان پایان جلسه تمرکز",
                        checked = settings.notifFocusEnabled,
                        onCheckedChange = {
                            onUpdateNotifToggles(settings.notifTasksEnabled, settings.notifDeadlinesEnabled, settings.notifHabitsEnabled, settings.notifScheduleEnabled, it)
                        }
                    )

                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("ساعت اعلان برنامه صبحگاهی", style = MaterialTheme.typography.bodyMedium)
                        TextButton(onClick = { pickingMorningTime = true }) {
                            Text(formatHourMinute(settings.morningDigestHour, settings.morningDigestMinute, usePersianDigits))
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("ساعت یادآور عادت‌های روزانه", style = MaterialTheme.typography.bodyMedium)
                        TextButton(onClick = { pickingHabitTime = true }) {
                            Text(formatHourMinute(settings.habitDigestHour, settings.habitDigestMinute, usePersianDigits))
                        }
                    }

                    Spacer(Modifier.height(6.dp))
                    OutlinedButton(
                        onClick = onSendTestNotification,
                        modifier = Modifier.fillMaxWidth().testTag("profile_test_notif_btn")
                    ) {
                        Text("ارسال اعلان آزمایشی فارسی")
                    }
                }
            }
        }

        // Appearance & App Settings
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Palette, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "تنظیمات ظاهری و حالت نمایش",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Text("حالت روشن و تاریک", style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(6.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ThemeMode.entries.forEach { mode ->
                            FilterChip(
                                selected = settings.themeMode == mode,
                                onClick = { onUpdateThemeMode(mode) },
                                label = { Text(mode.labelFa) },
                                modifier = Modifier.testTag("theme_mode_${mode.name}")
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    Text("پالت رنگی برنامه", style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        AccentPalette.entries.forEach { palette ->
                            val selected = settings.accentPalette == palette && !settings.useDynamicColor
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        onUpdateDynamicColor(false)
                                        onUpdateAccentPalette(palette)
                                    }
                                    .padding(vertical = 6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(palette.previewColor)
                                        .border(
                                            width = if (selected) 3.dp else 0.dp,
                                            color = if (selected) MaterialTheme.colorScheme.onSurface else Color.Transparent,
                                            shape = CircleShape
                                        )
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = palette.labelFa,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }

                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        Spacer(Modifier.height(8.dp))
                        SettingSwitchRow(
                            title = "رنگ پویا هماهنگ با سیستم (Material You)",
                            checked = settings.useDynamicColor,
                            onCheckedChange = onUpdateDynamicColor
                        )
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Tune, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "تنظیمات برنامه و اعداد",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Text("حالت نمایش اعداد", style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        FilterChip(
                            selected = settings.usePersianDigits,
                            onClick = { onUpdatePersianDigits(true) },
                            label = { Text("اعداد فارسی (۱۲۳)") },
                            modifier = Modifier.testTag("digits_persian_chip")
                        )
                        FilterChip(
                            selected = !settings.usePersianDigits,
                            onClick = { onUpdatePersianDigits(false) },
                            label = { Text("اعداد انگلیسی (123)") },
                            modifier = Modifier.testTag("digits_english_chip")
                        )
                    }

                    Spacer(Modifier.height(14.dp))
                    OutlinedButton(
                        onClick = { showClearConfirm = true },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.DeleteForever, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("پاک‌سازی داده‌های ذخیره‌شده")
                    }
                }
            }
        }
    }

    if (showEditProfile) {
        EditProfileDialog(
            initialName = settings.userName,
            initialBio = settings.userBio,
            onDismiss = { showEditProfile = false },
            onSave = { name, bio ->
                onUpdateProfile(name, bio, settings.avatarIndex)
                showEditProfile = false
            }
        )
    }

    if (showEditGoals) {
        EditGoalsDialog(
            initialTaskGoal = settings.dailyTaskGoal,
            initialHabitGoal = settings.dailyHabitGoal,
            initialFocusGoal = settings.dailyFocusMinutesGoal,
            initialDefaultFocus = settings.defaultFocusDuration,
            onDismiss = { showEditGoals = false },
            onSave = { t, h, f, d ->
                onUpdateDailyGoals(t, h, f, d)
                showEditGoals = false
            }
        )
    }

    if (showClearConfirm) {
        ClearDataConfirmDialog(
            onDismiss = { showClearConfirm = false },
            onConfirm = {
                onClearAllData()
                showClearConfirm = false
            }
        )
    }

    if (pickingMorningTime) {
        PersianTimePickerDialog(
            initialHour = settings.morningDigestHour,
            initialMinute = settings.morningDigestMinute,
            title = "ساعت برنامه صبحگاهی",
            onDismiss = { pickingMorningTime = false },
            onTimeSelected = { h, m ->
                onUpdateNotifTimes(h, m, settings.habitDigestHour, settings.habitDigestMinute)
                pickingMorningTime = false
            }
        )
    }

    if (pickingHabitTime) {
        PersianTimePickerDialog(
            initialHour = settings.habitDigestHour,
            initialMinute = settings.habitDigestMinute,
            title = "ساعت یادآور عادت‌ها",
            onDismiss = { pickingHabitTime = false },
            onTimeSelected = { h, m ->
                onUpdateNotifTimes(settings.morningDigestHour, settings.morningDigestMinute, h, m)
                pickingHabitTime = false
            }
        )
    }
}

@Composable
private fun StatBadge(
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun GoalSummaryRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = title, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
