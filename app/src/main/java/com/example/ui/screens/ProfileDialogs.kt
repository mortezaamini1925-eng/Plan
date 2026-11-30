package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ui.DailyProductivityPoint
import com.example.util.LocalUsePersianDigits
import com.example.util.localize
import kotlin.math.max

@Composable
fun WeeklyProductivityChart(
    points: List<DailyProductivityPoint>,
    modifier: Modifier = Modifier
) {
    val usePersianDigits = LocalUsePersianDigits.current
    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val maxScore = max(1, points.maxOfOrNull { it.tasksDone + it.habitsDone } ?: 1)

    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(130.dp)
                .padding(horizontal = 6.dp)
        ) {
            val count = points.size.coerceAtLeast(1)
            val slotWidth = size.width / count
            val barWidth = (slotWidth * 0.42f).coerceAtMost(28.dp.toPx())

            points.forEachIndexed { index, pt ->
                val xCenter = slotWidth * index + slotWidth / 2f
                val left = xCenter - barWidth / 2f

                // Track background
                drawRoundRect(
                    color = trackColor,
                    topLeft = Offset(left, 0f),
                    size = Size(barWidth, size.height),
                    cornerRadius = CornerRadius(12f, 12f)
                )

                val total = pt.tasksDone + pt.habitsDone
                if (total > 0) {
                    val totalHeight = (total.toFloat() / maxScore.toFloat()) * size.height
                    val habitsHeight = (pt.habitsDone.toFloat() / total.toFloat()) * totalHeight
                    val topY = size.height - totalHeight

                    // Tasks portion (top)
                    drawRoundRect(
                        color = primaryColor,
                        topLeft = Offset(left, topY),
                        size = Size(barWidth, totalHeight),
                        cornerRadius = CornerRadius(12f, 12f)
                    )
                    // Habits portion (bottom overlay)
                    if (habitsHeight > 0f) {
                        drawRoundRect(
                            color = secondaryColor,
                            topLeft = Offset(left, size.height - habitsHeight),
                            size = Size(barWidth, habitsHeight),
                            cornerRadius = CornerRadius(12f, 12f)
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(8.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            points.forEach { pt ->
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = pt.date.dayOfWeekShort(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = (pt.tasksDone + pt.habitsDone).localize(usePersianDigits),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun EditProfileDialog(
    initialName: String,
    initialBio: String,
    onDismiss: () -> Unit,
    onSave: (name: String, bio: String) -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    var bio by remember { mutableStateOf(initialBio) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("ویرایش پروفایل کاربری") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("نام نمایشی") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("profile_name_input")
                )
                OutlinedTextField(
                    value = bio,
                    onValueChange = { bio = it },
                    label = { Text("شعار یا هدف شخصی") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth().testTag("profile_bio_input")
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onSave(name, bio) },
                modifier = Modifier.testTag("profile_save_btn")
            ) {
                Text("ذخیره")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("انصراف") }
        }
    )
}

@Composable
fun EditGoalsDialog(
    initialTaskGoal: Int,
    initialHabitGoal: Int,
    initialFocusGoal: Int,
    initialDefaultFocus: Int,
    onDismiss: () -> Unit,
    onSave: (taskGoal: Int, habitGoal: Int, focusGoal: Int, defaultFocus: Int) -> Unit
) {
    val usePersianDigits = LocalUsePersianDigits.current
    var taskGoal by remember { mutableIntStateOf(initialTaskGoal) }
    var habitGoal by remember { mutableIntStateOf(initialHabitGoal) }
    var focusGoal by remember { mutableIntStateOf(initialFocusGoal) }
    var defaultFocus by remember { mutableIntStateOf(initialDefaultFocus) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("تنظیم اهداف روزانه و بهره‌وری") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                GoalStepperRow(
                    label = "هدف وظایف روزانه",
                    valueText = "${taskGoal.localize(usePersianDigits)} وظیفه",
                    onDecrement = { if (taskGoal > 1) taskGoal-- },
                    onIncrement = { if (taskGoal < 30) taskGoal++ }
                )
                GoalStepperRow(
                    label = "هدف عادت‌های روزانه",
                    valueText = "${habitGoal.localize(usePersianDigits)} عادت",
                    onDecrement = { if (habitGoal > 1) habitGoal-- },
                    onIncrement = { if (habitGoal < 20) habitGoal++ }
                )
                GoalStepperRow(
                    label = "هدف بهره‌وری (تمرکز)",
                    valueText = "${focusGoal.localize(usePersianDigits)} دقیقه",
                    onDecrement = { if (focusGoal > 15) focusGoal -= 15 },
                    onIncrement = { if (focusGoal < 480) focusGoal += 15 }
                )
                GoalStepperRow(
                    label = "مدت پیش‌فرض تایمر تمرکز",
                    valueText = "${defaultFocus.localize(usePersianDigits)} دقیقه",
                    onDecrement = { if (defaultFocus > 5) defaultFocus -= 5 },
                    onIncrement = { if (defaultFocus < 120) defaultFocus += 5 }
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onSave(taskGoal, habitGoal, focusGoal, defaultFocus) },
                modifier = Modifier.testTag("goals_save_btn")
            ) {
                Text("ذخیره اهداف")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("انصراف") }
        }
    )
}

@Composable
private fun GoalStepperRow(
    label: String,
    valueText: String,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = label, style = MaterialTheme.typography.bodyMedium)
            Text(
                text = valueText,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            FilledTonalIconButton(onClick = onDecrement, modifier = Modifier.size(40.dp)) {
                Icon(Icons.Default.Remove, contentDescription = "کاهش")
            }
            Spacer(Modifier.width(8.dp))
            FilledTonalIconButton(onClick = onIncrement, modifier = Modifier.size(40.dp)) {
                Icon(Icons.Default.Add, contentDescription = "افزایش")
            }
        }
    }
}

@Composable
fun ClearDataConfirmDialog(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("پاک‌سازی تمامی داده‌ها") },
        text = {
            Text(
                text = "آیا مطمئن هستید؟ تمامی وظایف، عادت‌ها، برنامه‌های زمانی و آمارهای ذخیره‌شده روی دستگاه حذف خواهند شد.",
                textAlign = TextAlign.Start
            )
        },
        confirmButton = {
            TextButton(
                onClick = onConfirm,
                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
            ) {
                Text("حذف همه")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("انصراف") }
        }
    )
}
