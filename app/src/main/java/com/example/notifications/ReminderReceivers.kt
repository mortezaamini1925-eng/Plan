package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.SamanApplication
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ReminderBroadcastReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val type = intent.getStringExtra(ReminderScheduler.EXTRA_TYPE) ?: return
        val title = intent.getStringExtra(ReminderScheduler.EXTRA_TITLE) ?: "سامان"
        val body = intent.getStringExtra(ReminderScheduler.EXTRA_BODY) ?: ""
        val notifId = intent.getIntExtra(ReminderScheduler.EXTRA_NOTIF_ID, 1001)
        val hour = intent.getIntExtra(ReminderScheduler.EXTRA_HOUR, -1)
        val minute = intent.getIntExtra(ReminderScheduler.EXTRA_MINUTE, -1)

        val channel = when (type) {
            ReminderScheduler.TYPE_TASK, ReminderScheduler.TYPE_DEADLINE -> NotificationHelper.CHANNEL_TASKS
            ReminderScheduler.TYPE_HABIT, ReminderScheduler.TYPE_HABIT_DIGEST -> NotificationHelper.CHANNEL_HABITS
            ReminderScheduler.TYPE_FOCUS_COMPLETE -> NotificationHelper.CHANNEL_FOCUS
            else -> NotificationHelper.CHANNEL_SCHEDULE
        }

        val helper = NotificationHelper(context)
        helper.createNotificationChannels()
        helper.showNotification(notifId, channel, title, body)

        if (hour in 0..23 && minute in 0..59 &&
            (type == ReminderScheduler.TYPE_HABIT ||
                type == ReminderScheduler.TYPE_MORNING_DIGEST ||
                type == ReminderScheduler.TYPE_HABIT_DIGEST)
        ) {
            ReminderScheduler(context).scheduleNextDayRecurring(
                requestCode = notifId,
                type = type,
                title = title,
                body = body,
                hour = hour,
                minute = minute
            )
        }
    }
}

class BootCompletedReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        val app = context.applicationContext as? SamanApplication ?: return
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                app.repository.rescheduleAll()
            } finally {
                pendingResult.finish()
            }
        }
    }
}
