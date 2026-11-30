package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.unit.dp
import com.example.data.local.HabitEntity
import com.example.data.local.ScheduleBlockEntity
import com.example.data.local.TaskEntity
import com.example.ui.theme.HabitColors
import com.example.util.JalaliDate
import com.example.util.LocalUsePersianDigits
import com.example.util.formatHourMinute
import com.example.util.localize
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TaskEditorSheet(
    existingTask: TaskEntity?,
    defaultDate: JalaliDate = JalaliDate.today(),
    onDismiss: () -> Unit,
    onSave: (TaskEntity) -> Unit
) {
    val usePersianDigits = LocalUsePersianDigits.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var title by remember { mutableStateOf(existingTask?.title ?: "") }
    var description by remember { mutableStateOf(existingTask?.description ?: "") }
    var category by remember { mutableStateOf(existingTask?.category ?: TASK_CATEGORIES.first()) }
    var priority by remember { mutableIntStateOf(existingTask?.priority ?: 1) }
    var dueDate by remember {
        mutableStateOf(
            existingTask?.let { JalaliDate.parseDateKey(it.dueDateKey) } ?: defaultDate
        )
    }
    var hasTime by remember { mutableStateOf(existingTask?.dueTimeMinutes != null) }
    var dueMinutes by remember { mutableIntStateOf(existingTask?.dueTimeMinutes ?: (10 * 60)) }
    var reminderBefore by remember { mutableStateOf(existingTask?.reminderMinutesBefore) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    var titleError by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            Text(
                text = if (existingTask == null) "افزودن وظیفه جدید" else "ویرایش وظیفه",
                style = MaterialTheme.typography.headlineSmall
            )
            Spacer(Modifier.height(14.dp))

            OutlinedTextField(
                value = title,
                onValueChange = {
                    title = it
                    titleError = false
                },
                label = { Text("عنوان وظیفه") },
                placeholder = { Text("مثلاً: آماده کردن گزارش هفتگی") },
                isError = titleError,
                supportingText = if (titleError) {
                    { Text("لطفاً عنوان وظیفه را وارد کنید") }
                } else null,
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("task_title_input")
            )
            Spacer(Modifier.height(10.dp))

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("توضیحات (اختیاری)") },
                maxLines = 3,
                modifier = Modifier.fillMaxWidth().testTag("task_desc_input")
            )
            Spacer(Modifier.height(14.dp))

            Text("دسته‌بندی", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(6.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TASK_CATEGORIES.forEach { cat ->
                    FilterChip(
                        selected = category == cat,
                        onClick = { category = cat },
                        label = { Text(cat) }
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
            Text("اولویت", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(0 to "عادی", 1 to "متوسط", 2 to "فوری").forEach { (p, label) ->
                    FilterChip(
                        selected = priority == p,
                        onClick = { priority = p },
                        label = { Text(label) }
                    )
                }
            }

            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = { showDatePicker = true },
                    modifier = Modifier.weight(1f).testTag("task_date_picker_btn")
                ) {
                    Icon(Icons.Default.CalendarMonth, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(dueDate.formatFull(usePersianDigits))
                }
                OutlinedButton(
                    onClick = {
                        hasTime = true
                        showTimePicker = true
                    },
                    modifier = Modifier.testTag("task_time_picker_btn")
                ) {
                    Icon(Icons.Default.AccessTime, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        if (hasTime) JalaliDate.formatMinutesOfDay(dueMinutes, usePersianDigits)
                        else "تنظیم ساعت"
                    )
                }
            }

            if (hasTime) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("یادآور زمان‌دار", style = MaterialTheme.typography.titleSmall)
                    TextButton(onClick = {
                        hasTime = false
                        reminderBefore = null
                    }) {
                        Text("حذف ساعت")
                    }
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        null to "بدون یادآور",
                        0 to "در لحظه",
                        15 to "۱۵ دقیقه قبل",
                        30 to "۳۰ دقیقه قبل",
                        60 to "۱ ساعت قبل"
                    ).forEach { (mins, label) ->
                        FilterChip(
                            selected = reminderBefore == mins,
                            onClick = { reminderBefore = mins },
                            label = { Text(label.let { if (usePersianDigits) it else it.replace("۱", "1").replace("۵", "5").replace("۳", "3").replace("۰", "0").replace("۶", "6") }) }
                        )
                    }
                }
            }

            Spacer(Modifier.height(20.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) {
                    Text("انصراف")
                }
                Button(
                    onClick = {
                        if (title.isBlank()) {
                            titleError = true
                            return@Button
                        }
                        onSave(
                            TaskEntity(
                                id = existingTask?.id ?: 0L,
                                title = title.trim(),
                                description = description.trim(),
                                category = category,
                                priority = priority,
                                dueDateKey = dueDate.toDateKey(),
                                dueTimeMinutes = if (hasTime) dueMinutes else null,
                                reminderMinutesBefore = if (hasTime) reminderBefore else null,
                                isCompleted = existingTask?.isCompleted ?: false,
                                completedAtMillis = existingTask?.completedAtMillis,
                                createdAtMillis = existingTask?.createdAtMillis ?: System.currentTimeMillis()
                            )
                        )
                    },
                    modifier = Modifier.weight(1f).testTag("task_save_btn")
                ) {
                    Text("ذخیره وظیفه")
                }
            }
        }
    }

    if (showDatePicker) {
        JalaliDatePickerDialog(
            initialDate = dueDate,
            onDismiss = { showDatePicker = false },
            onDateSelected = {
                dueDate = it
                showDatePicker = false
            }
        )
    }

    if (showTimePicker) {
        PersianTimePickerDialog(
            initialHour = dueMinutes / 60,
            initialMinute = dueMinutes % 60,
            title = "ساعت انجام وظیفه",
            onDismiss = { showTimePicker = false },
            onTimeSelected = { h, m ->
                dueMinutes = h * 60 + m
                hasTime = true
                if (reminderBefore == null) reminderBefore = 15
                showTimePicker = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ScheduleEditorSheet(
    existingBlock: ScheduleBlockEntity?,
    defaultDate: JalaliDate,
    onDismiss: () -> Unit,
    onSave: (ScheduleBlockEntity) -> Unit
) {
    val usePersianDigits = LocalUsePersianDigits.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var title by remember { mutableStateOf(existingBlock?.title ?: "") }
    var notes by remember { mutableStateOf(existingBlock?.notes ?: "") }
    var category by remember { mutableStateOf(existingBlock?.category ?: TASK_CATEGORIES.first()) }
    var date by remember {
        mutableStateOf(existingBlock?.let { JalaliDate.parseDateKey(it.dateKey) } ?: defaultDate)
    }
    var startMinutes by remember { mutableIntStateOf(existingBlock?.startMinutes ?: (9 * 60)) }
    var endMinutes by remember { mutableIntStateOf(existingBlock?.endMinutes ?: (10 * 60)) }
    var reminderEnabled by remember { mutableStateOf(existingBlock?.reminderEnabled ?: true) }
    var showDatePicker by remember { mutableStateOf(false) }
    var pickingStart by remember { mutableStateOf<Boolean?>(null) }
    var titleError by remember { mutableStateOf(false) }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            Text(
                text = if (existingBlock == null) "افزودن فعالیت زمان‌بندی‌شده" else "ویرایش برنامه",
                style = MaterialTheme.typography.headlineSmall
            )
            Spacer(Modifier.height(14.dp))

            OutlinedTextField(
                value = title,
                onValueChange = {
                    title = it
                    titleError = false
                },
                label = { Text("عنوان فعالیت") },
                placeholder = { Text("مثلاً: مطالعه عمیق یا جلسه تیمی") },
                isError = titleError,
                supportingText = if (titleError) {
                    { Text("لطفاً عنوان فعالیت را وارد کنید") }
                } else null,
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("schedule_title_input")
            )
            Spacer(Modifier.height(10.dp))

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("یادداشت (اختیاری)") },
                maxLines = 2,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))

            Text("دسته‌بندی", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(6.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TASK_CATEGORIES.forEach { cat ->
                    FilterChip(
                        selected = category == cat,
                        onClick = { category = cat },
                        label = { Text(cat) }
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
            OutlinedButton(
                onClick = { showDatePicker = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.CalendarMonth, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("تاریخ: ${date.formatFull(usePersianDigits)}")
            }

            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = { pickingStart = true },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("شروع: ${JalaliDate.formatMinutesOfDay(startMinutes, usePersianDigits)}")
                }
                OutlinedButton(
                    onClick = { pickingStart = false },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("پایان: ${JalaliDate.formatMinutesOfDay(endMinutes, usePersianDigits)}")
                }
            }

            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("ارسال اعلان یادآور قبل از شروع", style = MaterialTheme.typography.bodyLarge)
                Switch(
                    checked = reminderEnabled,
                    onCheckedChange = { reminderEnabled = it }
                )
            }

            Spacer(Modifier.height(18.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) {
                    Text("انصراف")
                }
                Button(
                    onClick = {
                        if (title.isBlank()) {
                            titleError = true
                            return@Button
                        }
                        val validEnd = if (endMinutes <= startMinutes) (startMinutes + 30).coerceAtMost(1439) else endMinutes
                        onSave(
                            ScheduleBlockEntity(
                                id = existingBlock?.id ?: 0L,
                                title = title.trim(),
                                notes = notes.trim(),
                                dateKey = date.toDateKey(),
                                startMinutes = startMinutes,
                                endMinutes = validEnd,
                                category = category,
                                reminderEnabled = reminderEnabled,
                                isCompleted = existingBlock?.isCompleted ?: false
                            )
                        )
                    },
                    modifier = Modifier.weight(1f).testTag("schedule_save_btn")
                ) {
                    Text("ذخیره برنامه")
                }
            }
        }
    }

    if (showDatePicker) {
        JalaliDatePickerDialog(
            initialDate = date,
            onDismiss = { showDatePicker = false },
            onDateSelected = {
                date = it
                showDatePicker = false
            }
        )
    }

    pickingStart?.let { isStart ->
        val initMins = if (isStart) startMinutes else endMinutes
        PersianTimePickerDialog(
            initialHour = initMins / 60,
            initialMinute = initMins % 60,
            title = if (isStart) "ساعت شروع" else "ساعت پایان",
            onDismiss = { pickingStart = null },
            onTimeSelected = { h, m ->
                val selected = h * 60 + m
                if (isStart) {
                    startMinutes = selected
                    if (endMinutes <= selected) {
                        endMinutes = (selected + 45).coerceAtMost(1439)
                    }
                } else {
                    endMinutes = if (selected <= startMinutes) (startMinutes + 30).coerceAtMost(1439) else selected
                }
                pickingStart = null
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun HabitEditorSheet(
    existingHabit: HabitEntity?,
    onDismiss: () -> Unit,
    onSave: (HabitEntity) -> Unit
) {
    val usePersianDigits = LocalUsePersianDigits.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var title by remember { mutableStateOf(existingHabit?.title ?: "") }
    var category by remember { mutableStateOf(existingHabit?.category ?: HABIT_CATEGORIES.first()) }
    var iconKey by remember { mutableStateOf(existingHabit?.iconKey ?: HABIT_ICON_OPTIONS.first().key) }
    var colorIndex by remember { mutableIntStateOf(existingHabit?.colorIndex ?: 0) }
    var targetDays by remember { mutableIntStateOf(existingHabit?.targetDaysPerWeek ?: 7) }
    var reminderEnabled by remember { mutableStateOf(existingHabit?.reminderHour != null || existingHabit == null) }
    var reminderHour by remember { mutableIntStateOf(existingHabit?.reminderHour ?: 20) }
    var reminderMinute by remember { mutableIntStateOf(existingHabit?.reminderMinute ?: 0) }
    var showTimePicker by remember { mutableStateOf(false) }
    var titleError by remember { mutableStateOf(false) }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            Text(
                text = if (existingHabit == null) "ساخت عادت جدید" else "ویرایش عادت",
                style = MaterialTheme.typography.headlineSmall
            )
            Spacer(Modifier.height(14.dp))

            OutlinedTextField(
                value = title,
                onValueChange = {
                    title = it
                    titleError = false
                },
                label = { Text("نام عادت") },
                placeholder = { Text("مثلاً: ۲۰ دقیقه مطالعه یا نوشیدن آب") },
                isError = titleError,
                supportingText = if (titleError) {
                    { Text("لطفاً نام عادت را وارد کنید") }
                } else null,
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("habit_title_input")
            )
            Spacer(Modifier.height(12.dp))

            Text("دسته‌بندی", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(6.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                HABIT_CATEGORIES.forEach { cat ->
                    FilterChip(
                        selected = category == cat,
                        onClick = { category = cat },
                        label = { Text(cat) }
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
            Text("انتخاب نماد", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                HABIT_ICON_OPTIONS.forEach { opt ->
                    val selected = iconKey == opt.key
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                if (selected) HabitColors[colorIndex % HabitColors.size].copy(alpha = 0.2f)
                                else MaterialTheme.colorScheme.surfaceVariant
                            )
                            .border(
                                width = if (selected) 2.dp else 0.dp,
                                color = if (selected) HabitColors[colorIndex % HabitColors.size] else MaterialTheme.colorScheme.surface,
                                shape = RoundedCornerShape(14.dp)
                            )
                            .clickable { iconKey = opt.key },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = opt.icon,
                            contentDescription = opt.label,
                            tint = if (selected) HabitColors[colorIndex % HabitColors.size] else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
            Text("رنگ عادت", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                HabitColors.forEachIndexed { idx, color ->
                    val selected = colorIndex == idx
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(color)
                            .border(
                                width = if (selected) 3.dp else 0.dp,
                                color = MaterialTheme.colorScheme.onSurface,
                                shape = CircleShape
                            )
                            .clickable { colorIndex = idx }
                    )
                }
            }

            Spacer(Modifier.height(14.dp))
            Text(
                text = "هدف هفتگی: ${targetDays.localize(usePersianDigits)} روز در هفته",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )
            Slider(
                value = targetDays.toFloat(),
                onValueChange = { targetDays = it.roundToInt().coerceIn(1, 7) },
                valueRange = 1f..7f,
                steps = 5
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("یادآور روزانه عادت", style = MaterialTheme.typography.titleSmall)
                    if (reminderEnabled) {
                        Text(
                            text = "ساعت ${formatHourMinute(reminderHour, reminderMinute, usePersianDigits)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (reminderEnabled) {
                        TextButton(onClick = { showTimePicker = true }) {
                            Text("تغییر ساعت")
                        }
                    }
                    Switch(
                        checked = reminderEnabled,
                        onCheckedChange = { reminderEnabled = it }
                    )
                }
            }

            Spacer(Modifier.height(18.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) {
                    Text("انصراف")
                }
                Button(
                    onClick = {
                        if (title.isBlank()) {
                            titleError = true
                            return@Button
                        }
                        onSave(
                            HabitEntity(
                                id = existingHabit?.id ?: 0L,
                                title = title.trim(),
                                category = category,
                                iconKey = iconKey,
                                colorIndex = colorIndex,
                                targetDaysPerWeek = targetDays,
                                reminderHour = if (reminderEnabled) reminderHour else null,
                                reminderMinute = if (reminderEnabled) reminderMinute else null,
                                createdAtMillis = existingHabit?.createdAtMillis ?: System.currentTimeMillis()
                            )
                        )
                    },
                    modifier = Modifier.weight(1f).testTag("habit_save_btn")
                ) {
                    Text("ذخیره عادت")
                }
            }
        }
    }

    if (showTimePicker) {
        PersianTimePickerDialog(
            initialHour = reminderHour,
            initialMinute = reminderMinute,
            title = "ساعت یادآور عادت",
            onDismiss = { showTimePicker = false },
            onTimeSelected = { h, m ->
                reminderHour = h
                reminderMinute = m
                showTimePicker = false
            }
        )
    }
}
