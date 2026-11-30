package com.example.data.repository

import com.example.data.local.FocusSessionDao
import com.example.data.local.FocusSessionEntity
import com.example.data.local.HabitDao
import com.example.data.local.HabitEntity
import com.example.data.local.HabitLogEntity
import com.example.data.local.ScheduleBlockEntity
import com.example.data.local.ScheduleDao
import com.example.data.local.TaskDao
import com.example.data.local.TaskEntity
import com.example.data.preferences.AppPreferencesRepository
import com.example.data.preferences.UserSettings
import com.example.notifications.ReminderScheduler
import com.example.ui.theme.AccentPalette
import com.example.ui.theme.ThemeMode
import com.example.util.JalaliDate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class SamanRepository(
    private val taskDao: TaskDao,
    private val habitDao: HabitDao,
    private val scheduleDao: ScheduleDao,
    private val focusSessionDao: FocusSessionDao,
    private val preferencesRepository: AppPreferencesRepository,
    private val reminderScheduler: ReminderScheduler
) {
    val allTasks: Flow<List<TaskEntity>> = taskDao.getAllTasks()
    val allHabits: Flow<List<HabitEntity>> = habitDao.getAllHabits()
    val allHabitLogs: Flow<List<HabitLogEntity>> = habitDao.getAllHabitLogs()
    val allSchedules: Flow<List<ScheduleBlockEntity>> = scheduleDao.getAllSchedules()
    val allFocusSessions: Flow<List<FocusSessionEntity>> = focusSessionDao.getAllFocusSessions()
    val settings: Flow<UserSettings> = preferencesRepository.settingsFlow

    suspend fun saveTask(task: TaskEntity): Long {
        val id = if (task.id == 0L) {
            taskDao.insertTask(task)
        } else {
            taskDao.updateTask(task)
            task.id
        }
        val savedTask = task.copy(id = id)
        val currentSettings = settings.first()
        if (savedTask.isCompleted) {
            reminderScheduler.cancelTaskReminders(id)
        } else {
            reminderScheduler.scheduleTaskReminders(savedTask, currentSettings)
        }
        return id
    }

    suspend fun toggleTaskCompleted(task: TaskEntity) {
        val nowCompleted = !task.isCompleted
        val updated = task.copy(
            isCompleted = nowCompleted,
            completedAtMillis = if (nowCompleted) System.currentTimeMillis() else null
        )
        taskDao.updateTask(updated)
        val currentSettings = settings.first()
        if (nowCompleted) {
            reminderScheduler.cancelTaskReminders(updated.id)
        } else {
            reminderScheduler.scheduleTaskReminders(updated, currentSettings)
        }
    }

    suspend fun deleteTask(task: TaskEntity) {
        reminderScheduler.cancelTaskReminders(task.id)
        taskDao.deleteTask(task)
    }

    suspend fun saveHabit(habit: HabitEntity): Long {
        val id = if (habit.id == 0L) {
            habitDao.insertHabit(habit)
        } else {
            habitDao.updateHabit(habit)
            habit.id
        }
        val saved = habit.copy(id = id)
        val currentSettings = settings.first()
        reminderScheduler.scheduleHabitReminder(saved, currentSettings)
        return id
    }

    suspend fun toggleHabitForDate(habitId: Long, dateKey: String) {
        val existing = habitDao.getHabitLog(habitId, dateKey)
        if (existing != null) {
            habitDao.deleteHabitLog(existing)
        } else {
            habitDao.insertHabitLog(HabitLogEntity(habitId = habitId, dateKey = dateKey, completed = true))
        }
    }

    suspend fun deleteHabit(habit: HabitEntity) {
        reminderScheduler.cancelHabitReminder(habit.id)
        habitDao.deleteHabit(habit)
    }

    suspend fun saveScheduleBlock(block: ScheduleBlockEntity): Long {
        val id = if (block.id == 0L) {
            scheduleDao.insertSchedule(block)
        } else {
            scheduleDao.updateSchedule(block)
            block.id
        }
        val saved = block.copy(id = id)
        val currentSettings = settings.first()
        if (saved.isCompleted || !saved.reminderEnabled) {
            reminderScheduler.cancelScheduleReminder(id)
        } else {
            reminderScheduler.scheduleBlockReminder(saved, currentSettings)
        }
        return id
    }

    suspend fun toggleScheduleCompleted(block: ScheduleBlockEntity) {
        val updated = block.copy(isCompleted = !block.isCompleted)
        scheduleDao.updateSchedule(updated)
        if (updated.isCompleted) {
            reminderScheduler.cancelScheduleReminder(updated.id)
        } else {
            reminderScheduler.scheduleBlockReminder(updated, settings.first())
        }
    }

    suspend fun deleteScheduleBlock(block: ScheduleBlockEntity) {
        reminderScheduler.cancelScheduleReminder(block.id)
        scheduleDao.deleteSchedule(block)
    }

    suspend fun recordFocusSession(label: String, durationMinutes: Int) {
        focusSessionDao.insertFocusSession(
            FocusSessionEntity(
                label = label.ifBlank { "تمرکز عمیق" },
                durationMinutes = durationMinutes,
                dateKey = JalaliDate.today().toDateKey(),
                completedAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun updateProfile(name: String, bio: String, avatarIndex: Int) {
        preferencesRepository.updateProfile(name, bio, avatarIndex)
    }

    suspend fun updateThemeMode(mode: ThemeMode) = preferencesRepository.updateThemeMode(mode)
    suspend fun updateAccentPalette(palette: AccentPalette) = preferencesRepository.updateAccentPalette(palette)
    suspend fun updateUseDynamicColor(enabled: Boolean) = preferencesRepository.updateUseDynamicColor(enabled)
    suspend fun updateUsePersianDigits(usePersian: Boolean) = preferencesRepository.updateUsePersianDigits(usePersian)

    suspend fun updateDailyGoals(
        taskGoal: Int,
        habitGoal: Int,
        focusMinutesGoal: Int,
        defaultFocusDuration: Int
    ) {
        preferencesRepository.updateDailyGoals(taskGoal, habitGoal, focusMinutesGoal, defaultFocusDuration)
    }

    suspend fun updateNotificationToggles(
        tasks: Boolean,
        deadlines: Boolean,
        habits: Boolean,
        schedule: Boolean,
        focus: Boolean
    ) {
        preferencesRepository.updateNotificationToggles(tasks, deadlines, habits, schedule, focus)
        rescheduleAll()
    }

    suspend fun updateNotificationTimes(
        morningHour: Int,
        morningMinute: Int,
        habitHour: Int,
        habitMinute: Int
    ) {
        preferencesRepository.updateNotificationTimes(morningHour, morningMinute, habitHour, habitMinute)
        rescheduleAll()
    }

    suspend fun rescheduleAll() {
        val currentSettings = settings.first()
        reminderScheduler.scheduleDailyDigests(currentSettings)
        taskDao.getPendingTasksSnapshot().forEach {
            reminderScheduler.scheduleTaskReminders(it, currentSettings)
        }
        habitDao.getAllHabitsSnapshot().forEach {
            reminderScheduler.scheduleHabitReminder(it, currentSettings)
        }
        scheduleDao.getPendingSchedulesSnapshot().forEach {
            reminderScheduler.scheduleBlockReminder(it, currentSettings)
        }
    }

    suspend fun clearAllLocalData() {
        taskDao.getPendingTasksSnapshot().forEach { reminderScheduler.cancelTaskReminders(it.id) }
        habitDao.getAllHabitsSnapshot().forEach { reminderScheduler.cancelHabitReminder(it.id) }
        scheduleDao.getPendingSchedulesSnapshot().forEach { reminderScheduler.cancelScheduleReminder(it.id) }
        taskDao.deleteAllTasks()
        habitDao.deleteAllHabits()
        scheduleDao.deleteAllSchedules()
        focusSessionDao.deleteAllFocusSessions()
    }
}
