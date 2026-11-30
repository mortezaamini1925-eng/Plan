package com.example

import android.app.Application
import com.example.data.local.SamanDatabase
import com.example.data.preferences.AppPreferencesRepository
import com.example.data.repository.SamanRepository
import com.example.notifications.NotificationHelper
import com.example.notifications.ReminderScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class SamanApplication : Application() {

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    lateinit var database: SamanDatabase
        private set

    lateinit var preferencesRepository: AppPreferencesRepository
        private set

    lateinit var notificationHelper: NotificationHelper
        private set

    lateinit var reminderScheduler: ReminderScheduler
        private set

    lateinit var repository: SamanRepository
        private set

    override fun onCreate() {
        super.onCreate()
        database = SamanDatabase.getInstance(this)
        preferencesRepository = AppPreferencesRepository(this)
        notificationHelper = NotificationHelper(this).apply {
            createNotificationChannels()
        }
        reminderScheduler = ReminderScheduler(this)
        repository = SamanRepository(
            taskDao = database.taskDao(),
            habitDao = database.habitDao(),
            scheduleDao = database.scheduleDao(),
            focusSessionDao = database.focusSessionDao(),
            preferencesRepository = preferencesRepository,
            reminderScheduler = reminderScheduler
        )
        appScope.launch {
            repository.rescheduleAll()
        }
    }
}
