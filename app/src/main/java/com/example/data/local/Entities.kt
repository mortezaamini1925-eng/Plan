package com.example.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String = "",
    val category: String = "شخصی",
    val priority: Int = 1, // 0 = عادی, 1 = متوسط, 2 = فوری
    val dueDateKey: String, // Jalali YYYY-MM-DD
    val dueTimeMinutes: Int? = null, // 0..1439
    val reminderMinutesBefore: Int? = 15, // null = بدون یادآور
    val isCompleted: Boolean = false,
    val completedAtMillis: Long? = null,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "habits")
data class HabitEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val category: String = "سلامتی",
    val iconKey: String = "water",
    val colorIndex: Int = 0,
    val targetDaysPerWeek: Int = 7,
    val reminderHour: Int? = 20,
    val reminderMinute: Int? = 0,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "habit_logs",
    foreignKeys = [
        ForeignKey(
            entity = HabitEntity::class,
            parentColumns = ["id"],
            childColumns = ["habitId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["habitId", "dateKey"], unique = true)]
)
data class HabitLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val habitId: Long,
    val dateKey: String, // Jalali YYYY-MM-DD
    val completed: Boolean = true
)

@Entity(tableName = "schedule_blocks")
data class ScheduleBlockEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val notes: String = "",
    val dateKey: String, // Jalali YYYY-MM-DD
    val startMinutes: Int, // 0..1439
    val endMinutes: Int,   // 0..1439
    val category: String = "کار",
    val reminderEnabled: Boolean = true,
    val isCompleted: Boolean = false
)

@Entity(tableName = "focus_sessions")
data class FocusSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val label: String = "تمرکز عمیق",
    val durationMinutes: Int,
    val dateKey: String, // Jalali YYYY-MM-DD
    val completedAtMillis: Long = System.currentTimeMillis()
)
