package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.FocusSessionEntity
import com.example.data.local.HabitEntity
import com.example.data.local.HabitLogEntity
import com.example.data.local.ScheduleBlockEntity
import com.example.data.local.TaskEntity
import com.example.data.preferences.UserSettings
import com.example.data.repository.SamanRepository
import com.example.notifications.NotificationHelper
import com.example.notifications.ReminderScheduler
import com.example.ui.theme.AccentPalette
import com.example.ui.theme.ThemeMode
import com.example.util.JalaliDate
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HabitWithStats(
    val habit: HabitEntity,
    val isCompletedToday: Boolean,
    val currentStreak: Int,
    val bestStreak: Int,
    val weekCompletedKeys: Set<String>
)

data class DailyProductivityPoint(
    val date: JalaliDate,
    val tasksDone: Int,
    val habitsDone: Int,
    val focusMinutes: Int
)

data class FocusTimerState(
    val label: String = "تمرکز عمیق",
    val totalMinutes: Int = 25,
    val remainingSeconds: Int = 25 * 60,
    val isRunning: Boolean = false,
    val hasStarted: Boolean = false
)

data class SamanUiState(
    val today: JalaliDate = JalaliDate.today(),
    val selectedPlanningDate: JalaliDate = JalaliDate.today(),
    val tasks: List<TaskEntity> = emptyList(),
    val habitsWithStats: List<HabitWithStats> = emptyList(),
    val schedules: List<ScheduleBlockEntity> = emptyList(),
    val focusSessions: List<FocusSessionEntity> = emptyList(),
    val settings: UserSettings = UserSettings(),
    val focusTimer: FocusTimerState = FocusTimerState(),
    val last7DaysStats: List<DailyProductivityPoint> = emptyList(),
    val todayTasksDone: Int = 0,
    val todayTasksTotal: Int = 0,
    val todayHabitsDone: Int = 0,
    val todayFocusMinutes: Int = 0,
    val totalTasksCompleted: Int = 0,
    val totalFocusMinutesAllTime: Int = 0,
    val bestHabitStreakOverall: Int = 0,
    val statusBannerMessage: String? = null
)

class SamanViewModel(
    private val repository: SamanRepository,
    private val notificationHelper: NotificationHelper,
    private val reminderScheduler: ReminderScheduler
) : ViewModel() {

    private val selectedDateFlow = MutableStateFlow(JalaliDate.today())
    private val focusTimerFlow = MutableStateFlow(FocusTimerState())
    private val statusMessageFlow = MutableStateFlow<String?>(null)
    private var timerJob: Job? = null

    private data class CoreData(
        val tasks: List<TaskEntity>,
        val habits: List<HabitEntity>,
        val logs: List<HabitLogEntity>,
        val schedules: List<ScheduleBlockEntity>,
        val sessions: List<FocusSessionEntity>
    )

    private val coreDataFlow = combine(
        repository.allTasks,
        repository.allHabits,
        repository.allHabitLogs,
        repository.allSchedules,
        repository.allFocusSessions
    ) { tasks, habits, logs, schedules, sessions ->
        CoreData(tasks, habits, logs, schedules, sessions)
    }

    val uiState: StateFlow<SamanUiState> = combine(
        coreDataFlow,
        repository.settings,
        selectedDateFlow,
        focusTimerFlow,
        statusMessageFlow
    ) { core, settings, selectedDate, timer, message ->
        val today = JalaliDate.today()
        val todayKey = today.toDateKey()

        val logsByHabit = core.logs.groupBy { it.habitId }
        val habitsWithStats = core.habits.map { habit ->
            val dateSet = logsByHabit[habit.id].orEmpty().filter { it.completed }.map { it.dateKey }.toSet()
            val (currentStreak, bestStreak) = computeHabitStreaks(today, dateSet)
            HabitWithStats(
                habit = habit,
                isCompletedToday = todayKey in dateSet,
                currentStreak = currentStreak,
                bestStreak = bestStreak,
                weekCompletedKeys = dateSet
            )
        }

        val todayTasks = core.tasks.filter { it.dueDateKey == todayKey }
        val todayTasksDone = core.tasks.count {
            it.isCompleted && (it.dueDateKey == todayKey ||
                (it.completedAtMillis != null && JalaliDate.fromEpochMillis(it.completedAtMillis).toDateKey() == todayKey))
        }
        val todayHabitsDone = habitsWithStats.count { it.isCompletedToday }
        val todayFocusMinutes = core.sessions.filter { it.dateKey == todayKey }.sumOf { it.durationMinutes }

        val last7Days = (6 downTo 0).map { offset ->
            val d = today.plusDays(-offset)
            val key = d.toDateKey()
            val tasksDoneOnDay = core.tasks.count { task ->
                task.isCompleted && (
                    (task.completedAtMillis != null && JalaliDate.fromEpochMillis(task.completedAtMillis).toDateKey() == key) ||
                        (task.completedAtMillis == null && task.dueDateKey == key)
                    )
            }
            val habitsDoneOnDay = core.logs.count { it.completed && it.dateKey == key }
            val focusOnDay = core.sessions.filter { it.dateKey == key }.sumOf { it.durationMinutes }
            DailyProductivityPoint(
                date = d,
                tasksDone = tasksDoneOnDay,
                habitsDone = habitsDoneOnDay,
                focusMinutes = focusOnDay
            )
        }

        val effectiveTimer = if (!timer.hasStarted && !timer.isRunning && timer.totalMinutes != settings.defaultFocusDuration) {
            timer.copy(
                totalMinutes = settings.defaultFocusDuration,
                remainingSeconds = settings.defaultFocusDuration * 60
            )
        } else {
            timer
        }

        SamanUiState(
            today = today,
            selectedPlanningDate = selectedDate,
            tasks = core.tasks,
            habitsWithStats = habitsWithStats,
            schedules = core.schedules,
            focusSessions = core.sessions,
            settings = settings,
            focusTimer = effectiveTimer,
            last7DaysStats = last7Days,
            todayTasksDone = todayTasksDone,
            todayTasksTotal = todayTasks.size,
            todayHabitsDone = todayHabitsDone,
            todayFocusMinutes = todayFocusMinutes,
            totalTasksCompleted = core.tasks.count { it.isCompleted },
            totalFocusMinutesAllTime = core.sessions.sumOf { it.durationMinutes },
            bestHabitStreakOverall = habitsWithStats.maxOfOrNull { it.bestStreak } ?: 0,
            statusBannerMessage = message
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SamanUiState()
    )

    fun selectPlanningDate(date: JalaliDate) {
        selectedDateFlow.value = date
    }

    fun clearStatusMessage() {
        statusMessageFlow.value = null
    }

    fun saveTask(task: TaskEntity) {
        viewModelScope.launch {
            repository.saveTask(task)
            statusMessageFlow.value = if (task.id == 0L) "وظیفه جدید ثبت شد." else "تغییرات وظیفه ذخیره شد."
        }
    }

    fun toggleTaskCompleted(task: TaskEntity) {
        viewModelScope.launch {
            repository.toggleTaskCompleted(task)
        }
    }

    fun deleteTask(task: TaskEntity) {
        viewModelScope.launch {
            repository.deleteTask(task)
            statusMessageFlow.value = "وظیفه حذف شد."
        }
    }

    fun saveHabit(habit: HabitEntity) {
        viewModelScope.launch {
            repository.saveHabit(habit)
            statusMessageFlow.value = if (habit.id == 0L) "عادت جدید اضافه شد." else "عادت به‌روزرسانی شد."
        }
    }

    fun toggleHabitForDate(habitId: Long, dateKey: String) {
        viewModelScope.launch {
            repository.toggleHabitForDate(habitId, dateKey)
        }
    }

    fun deleteHabit(habit: HabitEntity) {
        viewModelScope.launch {
            repository.deleteHabit(habit)
            statusMessageFlow.value = "عادت حذف شد."
        }
    }

    fun saveScheduleBlock(block: ScheduleBlockEntity) {
        viewModelScope.launch {
            repository.saveScheduleBlock(block)
            statusMessageFlow.value = if (block.id == 0L) "برنامه جدید ثبت شد." else "برنامه به‌روزرسانی شد."
        }
    }

    fun toggleScheduleCompleted(block: ScheduleBlockEntity) {
        viewModelScope.launch {
            repository.toggleScheduleCompleted(block)
        }
    }

    fun deleteScheduleBlock(block: ScheduleBlockEntity) {
        viewModelScope.launch {
            repository.deleteScheduleBlock(block)
            statusMessageFlow.value = "برنامه حذف شد."
        }
    }

    fun setFocusPreset(minutes: Int, label: String = focusTimerFlow.value.label) {
        timerJob?.cancel()
        reminderScheduler.cancelFocusComplete()
        focusTimerFlow.value = FocusTimerState(
            label = label,
            totalMinutes = minutes,
            remainingSeconds = minutes * 60,
            isRunning = false,
            hasStarted = false
        )
    }

    fun updateFocusLabel(label: String) {
        focusTimerFlow.value = focusTimerFlow.value.copy(label = label)
    }

    fun startOrPauseFocusTimer() {
        val current = uiState.value.focusTimer
        if (current.isRunning) {
            timerJob?.cancel()
            reminderScheduler.cancelFocusComplete()
            focusTimerFlow.value = current.copy(isRunning = false)
        } else {
            val remaining = if (current.remainingSeconds <= 0) current.totalMinutes * 60 else current.remainingSeconds
            val updated = current.copy(
                remainingSeconds = remaining,
                isRunning = true,
                hasStarted = true
            )
            focusTimerFlow.value = updated
            if (uiState.value.settings.notifFocusEnabled) {
                reminderScheduler.scheduleFocusComplete(updated.label, remaining)
            }
            timerJob?.cancel()
            timerJob = viewModelScope.launch {
                while (focusTimerFlow.value.isRunning && focusTimerFlow.value.remainingSeconds > 0) {
                    delay(1_000L)
                    val cur = focusTimerFlow.value
                    if (!cur.isRunning) break
                    val next = cur.remainingSeconds - 1
                    if (next <= 0) {
                        onFocusTimerFinished(cur)
                        break
                    } else {
                        focusTimerFlow.value = cur.copy(remainingSeconds = next)
                    }
                }
            }
        }
    }

    fun resetFocusTimer() {
        timerJob?.cancel()
        reminderScheduler.cancelFocusComplete()
        val minutes = uiState.value.focusTimer.totalMinutes
        focusTimerFlow.value = FocusTimerState(
            label = uiState.value.focusTimer.label,
            totalMinutes = minutes,
            remainingSeconds = minutes * 60,
            isRunning = false,
            hasStarted = false
        )
    }

    fun completeFocusSessionEarly() {
        val current = uiState.value.focusTimer
        val elapsedMinutes = ((current.totalMinutes * 60 - current.remainingSeconds) / 60).coerceAtLeast(1)
        timerJob?.cancel()
        reminderScheduler.cancelFocusComplete()
        viewModelScope.launch {
            repository.recordFocusSession(current.label, elapsedMinutes)
            if (uiState.value.settings.notifFocusEnabled) {
                notificationHelper.showFocusCompleteNotification(current.label, elapsedMinutes)
            }
            focusTimerFlow.value = FocusTimerState(
                label = current.label,
                totalMinutes = current.totalMinutes,
                remainingSeconds = current.totalMinutes * 60,
                isRunning = false,
                hasStarted = false
            )
            statusMessageFlow.value = "جلسه تمرکز ثبت شد!"
        }
    }

    private suspend fun onFocusTimerFinished(completed: FocusTimerState) {
        reminderScheduler.cancelFocusComplete()
        repository.recordFocusSession(completed.label, completed.totalMinutes)
        if (uiState.value.settings.notifFocusEnabled) {
            notificationHelper.showFocusCompleteNotification(completed.label, completed.totalMinutes)
        }
        focusTimerFlow.value = FocusTimerState(
            label = completed.label,
            totalMinutes = completed.totalMinutes,
            remainingSeconds = completed.totalMinutes * 60,
            isRunning = false,
            hasStarted = false
        )
        statusMessageFlow.value = "آفرین! جلسه تمرکز با موفقیت به پایان رسید."
    }

    fun updateProfile(name: String, bio: String, avatarIndex: Int) {
        viewModelScope.launch {
            repository.updateProfile(name, bio, avatarIndex)
            statusMessageFlow.value = "پروفایل به‌روزرسانی شد."
        }
    }

    fun updateThemeMode(mode: ThemeMode) {
        viewModelScope.launch { repository.updateThemeMode(mode) }
    }

    fun updateAccentPalette(palette: AccentPalette) {
        viewModelScope.launch { repository.updateAccentPalette(palette) }
    }

    fun updateUseDynamicColor(enabled: Boolean) {
        viewModelScope.launch { repository.updateUseDynamicColor(enabled) }
    }

    fun updateUsePersianDigits(usePersian: Boolean) {
        viewModelScope.launch { repository.updateUsePersianDigits(usePersian) }
    }

    fun updateDailyGoals(taskGoal: Int, habitGoal: Int, focusMinutesGoal: Int, defaultFocusDuration: Int) {
        viewModelScope.launch {
            repository.updateDailyGoals(taskGoal, habitGoal, focusMinutesGoal, defaultFocusDuration)
            if (!focusTimerFlow.value.isRunning && !focusTimerFlow.value.hasStarted) {
                focusTimerFlow.value = focusTimerFlow.value.copy(
                    totalMinutes = defaultFocusDuration,
                    remainingSeconds = defaultFocusDuration * 60
                )
            }
            statusMessageFlow.value = "اهداف روزانه ذخیره شد."
        }
    }

    fun updateNotificationToggles(
        tasks: Boolean,
        deadlines: Boolean,
        habits: Boolean,
        schedule: Boolean,
        focus: Boolean
    ) {
        viewModelScope.launch {
            repository.updateNotificationToggles(tasks, deadlines, habits, schedule, focus)
        }
    }

    fun updateNotificationTimes(morningHour: Int, morningMinute: Int, habitHour: Int, habitMinute: Int) {
        viewModelScope.launch {
            repository.updateNotificationTimes(morningHour, morningMinute, habitHour, habitMinute)
            statusMessageFlow.value = "زمان اعلان‌ها به‌روزرسانی شد."
        }
    }

    fun sendTestNotification() {
        notificationHelper.showTestNotification()
        statusMessageFlow.value = "اعلان آزمایشی ارسال شد."
    }

    fun clearAllLocalData() {
        viewModelScope.launch {
            repository.clearAllLocalData()
            statusMessageFlow.value = "تمامی داده‌های محلی پاک شد."
        }
    }

    private fun computeHabitStreaks(today: JalaliDate, completedKeys: Set<String>): Pair<Int, Int> {
        if (completedKeys.isEmpty()) return 0 to 0
        var currentStreak = 0
        var cursor = if (today.toDateKey() in completedKeys) today else today.plusDays(-1)
        while (cursor.toDateKey() in completedKeys) {
            currentStreak++
            cursor = cursor.plusDays(-1)
        }

        val sortedDates = completedKeys.mapNotNull { JalaliDate.parseDateKey(it) }.sorted()
        var best = 0
        var run = 0
        var prev: JalaliDate? = null
        for (d in sortedDates) {
            run = if (prev != null && prev.plusDays(1) == d) run + 1 else 1
            if (run > best) best = run
            prev = d
        }
        return currentStreak to maxOf(best, currentStreak)
    }

    class Factory(
        private val repository: SamanRepository,
        private val notificationHelper: NotificationHelper,
        private val reminderScheduler: ReminderScheduler
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return SamanViewModel(repository, notificationHelper, reminderScheduler) as T
        }
    }
}
