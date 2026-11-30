package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.AccentPalette
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "saman_settings")

data class UserSettings(
    val userName: String = "کاربر گرامی",
    val userBio: String = "هر روز یک قدم به سوی نظم و بهره‌وری",
    val avatarIndex: Int = 0,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val accentPalette: AccentPalette = AccentPalette.TURQUOISE,
    val useDynamicColor: Boolean = false,
    val usePersianDigits: Boolean = true,
    val dailyTaskGoal: Int = 5,
    val dailyHabitGoal: Int = 3,
    val dailyFocusMinutesGoal: Int = 60,
    val defaultFocusDuration: Int = 25,
    val notifTasksEnabled: Boolean = true,
    val notifDeadlinesEnabled: Boolean = true,
    val notifHabitsEnabled: Boolean = true,
    val notifScheduleEnabled: Boolean = true,
    val notifFocusEnabled: Boolean = true,
    val morningDigestHour: Int = 8,
    val morningDigestMinute: Int = 30,
    val habitDigestHour: Int = 20,
    val habitDigestMinute: Int = 0
)

class AppPreferencesRepository(private val context: Context) {

    private object Keys {
        val USER_NAME = stringPreferencesKey("user_name")
        val USER_BIO = stringPreferencesKey("user_bio")
        val AVATAR_INDEX = intPreferencesKey("avatar_index")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ACCENT_PALETTE = stringPreferencesKey("accent_palette")
        val USE_DYNAMIC_COLOR = booleanPreferencesKey("use_dynamic_color")
        val USE_PERSIAN_DIGITS = booleanPreferencesKey("use_persian_digits")
        val DAILY_TASK_GOAL = intPreferencesKey("daily_task_goal")
        val DAILY_HABIT_GOAL = intPreferencesKey("daily_habit_goal")
        val DAILY_FOCUS_GOAL = intPreferencesKey("daily_focus_goal")
        val DEFAULT_FOCUS_DURATION = intPreferencesKey("default_focus_duration")
        val NOTIF_TASKS = booleanPreferencesKey("notif_tasks")
        val NOTIF_DEADLINES = booleanPreferencesKey("notif_deadlines")
        val NOTIF_HABITS = booleanPreferencesKey("notif_habits")
        val NOTIF_SCHEDULE = booleanPreferencesKey("notif_schedule")
        val NOTIF_FOCUS = booleanPreferencesKey("notif_focus")
        val MORNING_HOUR = intPreferencesKey("morning_hour")
        val MORNING_MINUTE = intPreferencesKey("morning_minute")
        val HABIT_HOUR = intPreferencesKey("habit_hour")
        val HABIT_MINUTE = intPreferencesKey("habit_minute")
    }

    val settingsFlow: Flow<UserSettings> = context.dataStore.data.map { prefs ->
        UserSettings(
            userName = prefs[Keys.USER_NAME] ?: "کاربر گرامی",
            userBio = prefs[Keys.USER_BIO] ?: "هر روز یک قدم به سوی نظم و بهره‌وری",
            avatarIndex = prefs[Keys.AVATAR_INDEX] ?: 0,
            themeMode = prefs[Keys.THEME_MODE]?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() }
                ?: ThemeMode.SYSTEM,
            accentPalette = prefs[Keys.ACCENT_PALETTE]?.let { runCatching { AccentPalette.valueOf(it) }.getOrNull() }
                ?: AccentPalette.TURQUOISE,
            useDynamicColor = prefs[Keys.USE_DYNAMIC_COLOR] ?: false,
            usePersianDigits = prefs[Keys.USE_PERSIAN_DIGITS] ?: true,
            dailyTaskGoal = prefs[Keys.DAILY_TASK_GOAL] ?: 5,
            dailyHabitGoal = prefs[Keys.DAILY_HABIT_GOAL] ?: 3,
            dailyFocusMinutesGoal = prefs[Keys.DAILY_FOCUS_GOAL] ?: 60,
            defaultFocusDuration = prefs[Keys.DEFAULT_FOCUS_DURATION] ?: 25,
            notifTasksEnabled = prefs[Keys.NOTIF_TASKS] ?: true,
            notifDeadlinesEnabled = prefs[Keys.NOTIF_DEADLINES] ?: true,
            notifHabitsEnabled = prefs[Keys.NOTIF_HABITS] ?: true,
            notifScheduleEnabled = prefs[Keys.NOTIF_SCHEDULE] ?: true,
            notifFocusEnabled = prefs[Keys.NOTIF_FOCUS] ?: true,
            morningDigestHour = prefs[Keys.MORNING_HOUR] ?: 8,
            morningDigestMinute = prefs[Keys.MORNING_MINUTE] ?: 30,
            habitDigestHour = prefs[Keys.HABIT_HOUR] ?: 20,
            habitDigestMinute = prefs[Keys.HABIT_MINUTE] ?: 0
        )
    }

    suspend fun updateProfile(name: String, bio: String, avatarIndex: Int) {
        context.dataStore.edit { prefs ->
            prefs[Keys.USER_NAME] = name.ifBlank { "کاربر گرامی" }
            prefs[Keys.USER_BIO] = bio.ifBlank { "هر روز یک قدم به سوی نظم و بهره‌وری" }
            prefs[Keys.AVATAR_INDEX] = avatarIndex
        }
    }

    suspend fun updateThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun updateAccentPalette(palette: AccentPalette) {
        context.dataStore.edit { it[Keys.ACCENT_PALETTE] = palette.name }
    }

    suspend fun updateUseDynamicColor(enabled: Boolean) {
        context.dataStore.edit { it[Keys.USE_DYNAMIC_COLOR] = enabled }
    }

    suspend fun updateUsePersianDigits(usePersian: Boolean) {
        context.dataStore.edit { it[Keys.USE_PERSIAN_DIGITS] = usePersian }
    }

    suspend fun updateDailyGoals(taskGoal: Int, habitGoal: Int, focusMinutesGoal: Int, defaultFocusDuration: Int) {
        context.dataStore.edit { prefs ->
            prefs[Keys.DAILY_TASK_GOAL] = taskGoal.coerceIn(1, 30)
            prefs[Keys.DAILY_HABIT_GOAL] = habitGoal.coerceIn(1, 20)
            prefs[Keys.DAILY_FOCUS_GOAL] = focusMinutesGoal.coerceIn(15, 480)
            prefs[Keys.DEFAULT_FOCUS_DURATION] = defaultFocusDuration.coerceIn(5, 120)
        }
    }

    suspend fun updateNotificationToggles(
        tasks: Boolean,
        deadlines: Boolean,
        habits: Boolean,
        schedule: Boolean,
        focus: Boolean
    ) {
        context.dataStore.edit { prefs ->
            prefs[Keys.NOTIF_TASKS] = tasks
            prefs[Keys.NOTIF_DEADLINES] = deadlines
            prefs[Keys.NOTIF_HABITS] = habits
            prefs[Keys.NOTIF_SCHEDULE] = schedule
            prefs[Keys.NOTIF_FOCUS] = focus
        }
    }

    suspend fun updateNotificationTimes(
        morningHour: Int,
        morningMinute: Int,
        habitHour: Int,
        habitMinute: Int
    ) {
        context.dataStore.edit { prefs ->
            prefs[Keys.MORNING_HOUR] = morningHour.coerceIn(0, 23)
            prefs[Keys.MORNING_MINUTE] = morningMinute.coerceIn(0, 59)
            prefs[Keys.HABIT_HOUR] = habitHour.coerceIn(0, 23)
            prefs[Keys.HABIT_MINUTE] = habitMinute.coerceIn(0, 59)
        }
    }
}
