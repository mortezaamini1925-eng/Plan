package com.example.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R

class NotificationHelper(private val context: Context) {

    companion object {
        const val CHANNEL_TASKS = "saman_tasks"
        const val CHANNEL_HABITS = "saman_habits"
        const val CHANNEL_SCHEDULE = "saman_schedule"
        const val CHANNEL_FOCUS = "saman_focus"
    }

    fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val channels = listOf(
                NotificationChannel(
                    CHANNEL_TASKS,
                    context.getString(R.string.channel_tasks_name),
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = context.getString(R.string.channel_tasks_desc)
                },
                NotificationChannel(
                    CHANNEL_HABITS,
                    context.getString(R.string.channel_habits_name),
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = context.getString(R.string.channel_habits_desc)
                },
                NotificationChannel(
                    CHANNEL_SCHEDULE,
                    context.getString(R.string.channel_schedule_name),
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = context.getString(R.string.channel_schedule_desc)
                },
                NotificationChannel(
                    CHANNEL_FOCUS,
                    context.getString(R.string.channel_focus_name),
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = context.getString(R.string.channel_focus_desc)
                }
            )
            manager.createNotificationChannels(channels)
        }
    }

    fun hasNotificationPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun showNotification(
        notificationId: Int,
        channelId: String,
        title: String,
        body: String
    ) {
        if (!hasNotificationPermission()) return

        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentIntent = PendingIntent.getActivity(
            context,
            notificationId,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(
                if (channelId == CHANNEL_HABITS) NotificationCompat.PRIORITY_DEFAULT
                else NotificationCompat.PRIORITY_HIGH
            )
            .setAutoCancel(true)
            .setContentIntent(contentIntent)
            .build()

        runCatching {
            NotificationManagerCompat.from(context).notify(notificationId, notification)
        }
    }

    fun showTestNotification() {
        showNotification(
            notificationId = 9901,
            channelId = CHANNEL_SCHEDULE,
            title = context.getString(R.string.notif_test_title),
            body = context.getString(R.string.notif_test_body)
        )
    }

    fun showFocusCompleteNotification(label: String, durationMinutes: Int) {
        val body = "آفرین! جلسه تمرکز «$label» به مدت $durationMinutes دقیقه با موفقیت به پایان رسید."
        showNotification(
            notificationId = 8801,
            channelId = CHANNEL_FOCUS,
            title = context.getString(R.string.notif_focus_title),
            body = body
        )
    }
}
