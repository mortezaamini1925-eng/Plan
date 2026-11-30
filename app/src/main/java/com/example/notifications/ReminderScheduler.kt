package com.example.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.example.data.local.HabitEntity
import com.example.data.local.ScheduleBlockEntity
import com.example.data.local.TaskEntity
import com.example.data.preferences.UserSettings
import com.example.util.JalaliDate
import java.util.Calendar

class ReminderScheduler(private val context: Context) {

    companion object {
        const val EXTRA_TYPE = "extra_type"
        const val EXTRA_TITLE = "extra_title"
        const val EXTRA_BODY = "extra_body"
        const val EXTRA_NOTIF_ID = "extra_notif_id"
        const val EXTRA_HOUR = "extra_hour"
        const val EXTRA_MINUTE = "extra_minute"

        const val TYPE_TASK = "task"
        const val TYPE_DEADLINE = "deadline"
        const val TYPE_HABIT = "habit"
        const val TYPE_SCHEDULE = "schedule"
        const val TYPE_MORNING_DIGEST = "morning_digest"
        const val TYPE_HABIT_DIGEST = "habit_digest"
        const val TYPE_FOCUS_COMPLETE = "focus_complete"

        private const val REQUEST_MORNING_DIGEST = 50001
        private const val REQUEST_HABIT_DIGEST = 50002
        private const val REQUEST_FOCUS = 50003
    }

    private val alarmManager: AlarmManager?
        get() = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager

    fun scheduleTaskReminders(task: TaskEntity, settings: UserSettings) {
        cancelTaskReminders(task.id)
        if (task.isCompleted) return
        val dueDate = JalaliDate.parseDateKey(task.dueDateKey) ?: return
        val dueMinutes = task.dueTimeMinutes ?: (9 * 60)
        val dueHour = dueMinutes / 60
        val dueMin = dueMinutes % 60
        val dueMillis = dueDate.toEpochMillis(dueHour, dueMin)
        val now = System.currentTimeMillis()

        val reminderBefore = task.reminderMinutesBefore
        if (settings.notifTasksEnabled && reminderBefore != null) {
            val triggerMillis = dueMillis - reminderBefore * 60_000L
            if (triggerMillis > now) {
                val requestCode = (10000 + task.id.toInt() * 2)
                scheduleAt(
                    requestCode = requestCode,
                    triggerAtMillis = triggerMillis,
                    type = TYPE_TASK,
                    title = "یادآور وظیفه",
                    body = "وقت انجام «${task.title}» فرا رسیده است!"
                )
            }
        }

        if (settings.notifDeadlinesEnabled) {
            val deadlineTrigger = dueMillis - 30 * 60_000L
            if (deadlineTrigger > now && reminderBefore != 30) {
                val requestCode = (10000 + task.id.toInt() * 2 + 1)
                scheduleAt(
                    requestCode = requestCode,
                    triggerAtMillis = deadlineTrigger,
                    type = TYPE_DEADLINE,
                    title = "هشدار سررسید نزدیک",
                    body = "مهلت انجام «${task.title}» تا ۳۰ دقیقه دیگر به پایان می‌رسد."
                )
            }
        }
    }

    fun cancelTaskReminders(taskId: Long) {
        cancelRequest(10000 + taskId.toInt() * 2)
        cancelRequest(10000 + taskId.toInt() * 2 + 1)
    }

    fun scheduleHabitReminder(habit: HabitEntity, settings: UserSettings) {
        cancelHabitReminder(habit.id)
        if (!settings.notifHabitsEnabled) return
        val hour = habit.reminderHour ?: return
        val minute = habit.reminderMinute ?: 0
        val triggerMillis = nextDailyOccurrenceMillis(hour, minute)
        scheduleAt(
            requestCode = 20000 + habit.id.toInt(),
            triggerAtMillis = triggerMillis,
            type = TYPE_HABIT,
            title = "یادآور عادت: ${habit.title}",
            body = "یادت نره عادت امروزت رو ثبت کنی.",
            hour = hour,
            minute = minute
        )
    }

    fun cancelHabitReminder(habitId: Long) {
        cancelRequest(20000 + habitId.toInt())
    }

    fun scheduleBlockReminder(block: ScheduleBlockEntity, settings: UserSettings) {
        cancelScheduleReminder(block.id)
        if (!settings.notifScheduleEnabled || !block.reminderEnabled || block.isCompleted) return
        val date = JalaliDate.parseDateKey(block.dateKey) ?: return
        val hour = block.startMinutes / 60
        val minute = block.startMinutes % 60
        val triggerMillis = date.toEpochMillis(hour, minute) - 5 * 60_000L
        if (triggerMillis > System.currentTimeMillis()) {
            scheduleAt(
                requestCode = 30000 + block.id.toInt(),
                triggerAtMillis = triggerMillis,
                type = TYPE_SCHEDULE,
                title = "برنامه زمان‌بندی‌شده",
                body = "وقت انجام برنامه امروزته! «${block.title}» تا دقایقی دیگر شروع می‌شود."
            )
        }
    }

    fun cancelScheduleReminder(blockId: Long) {
        cancelRequest(30000 + blockId.toInt())
    }

    fun scheduleDailyDigests(settings: UserSettings) {
        cancelRequest(REQUEST_MORNING_DIGEST)
        cancelRequest(REQUEST_HABIT_DIGEST)

        if (settings.notifScheduleEnabled) {
            scheduleAt(
                requestCode = REQUEST_MORNING_DIGEST,
                triggerAtMillis = nextDailyOccurrenceMillis(settings.morningDigestHour, settings.morningDigestMinute),
                type = TYPE_MORNING_DIGEST,
                title = "برنامه امروز سامان",
                body = "وقت انجام برنامه امروزته!",
                hour = settings.morningDigestHour,
                minute = settings.morningDigestMinute
            )
        }
        if (settings.notifHabitsEnabled) {
            scheduleAt(
                requestCode = REQUEST_HABIT_DIGEST,
                triggerAtMillis = nextDailyOccurrenceMillis(settings.habitDigestHour, settings.habitDigestMinute),
                type = TYPE_HABIT_DIGEST,
                title = "ثبت عادت‌های امروز",
                body = "یادت نره عادت امروزت رو ثبت کنی.",
                hour = settings.habitDigestHour,
                minute = settings.habitDigestMinute
            )
        }
    }

    fun scheduleFocusComplete(label: String, delaySeconds: Int) {
        cancelFocusComplete()
        if (delaySeconds <= 0) return
        scheduleAt(
            requestCode = REQUEST_FOCUS,
            triggerAtMillis = System.currentTimeMillis() + delaySeconds * 1000L,
            type = TYPE_FOCUS_COMPLETE,
            title = "پایان جلسه تمرکز",
            body = "آفرین! جلسه تمرکز «$label» با موفقیت به پایان رسید."
        )
    }

    fun cancelFocusComplete() {
        cancelRequest(REQUEST_FOCUS)
    }

    fun scheduleNextDayRecurring(
        requestCode: Int,
        type: String,
        title: String,
        body: String,
        hour: Int,
        minute: Int
    ) {
        val cal = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, 1)
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        scheduleAt(requestCode, cal.timeInMillis, type, title, body, hour, minute)
    }

    private fun nextDailyOccurrenceMillis(hour: Int, minute: Int): Long {
        val now = Calendar.getInstance()
        val target = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (target.timeInMillis <= now.timeInMillis) {
            target.add(Calendar.DAY_OF_YEAR, 1)
        }
        return target.timeInMillis
    }

    private fun scheduleAt(
        requestCode: Int,
        triggerAtMillis: Long,
        type: String,
        title: String,
        body: String,
        hour: Int = -1,
        minute: Int = -1
    ) {
        val intent = Intent(context, ReminderBroadcastReceiver::class.java).apply {
            putExtra(EXTRA_TYPE, type)
            putExtra(EXTRA_TITLE, title)
            putExtra(EXTRA_BODY, body)
            putExtra(EXTRA_NOTIF_ID, requestCode)
            putExtra(EXTRA_HOUR, hour)
            putExtra(EXTRA_MINUTE, minute)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        runCatching {
            alarmManager?.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
        }
    }

    private fun cancelRequest(requestCode: Int) {
        val intent = Intent(context, ReminderBroadcastReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pendingIntent != null) {
            alarmManager?.cancel(pendingIntent)
            pendingIntent.cancel()
        }
    }
}
