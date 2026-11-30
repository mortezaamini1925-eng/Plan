package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.HabitEntity
import com.example.data.local.SamanDatabase
import com.example.data.local.ScheduleBlockEntity
import com.example.data.local.TaskEntity
import com.example.util.JalaliDate
import com.example.util.localizeDigits
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("سامان", appName)
    }

    @Test
    fun `jalali calendar conversion is accurate and reversible`() {
        val sample = JalaliDate.gregorianToJalali(2026, 11, 30)
        assertEquals(JalaliDate(1405, 9, 9), sample)
        assertEquals("آذر", sample.monthName())

        val (gy, gm, gd) = JalaliDate.jalaliToGregorian(1405, 9, 9)
        assertEquals(Triple(2026, 11, 30), Triple(gy, gm, gd))

        assertTrue(JalaliDate.isLeapYear(1403))
        assertEquals(30, JalaliDate.daysInMonth(1403, 12))
    }

    @Test
    fun `persian and english digits localize properly`() {
        assertEquals("۱۴۰۵/۰۹/۰۹", "1405/09/09".localizeDigits(usePersian = true))
        assertEquals("1405/09/09", "۱۴۰۵/۰۹/۰۹".localizeDigits(usePersian = false))
    }

    @Test
    fun `room database persists tasks habits and schedules`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, SamanDatabase::class.java)
            .allowMainThreadQueries()
            .build()

        try {
            val taskId = db.taskDao().insertTask(
                TaskEntity(title = "تست وظیفه", dueDateKey = "1405-09-09", priority = 2)
            )
            assertTrue(taskId > 0)
            val tasks = db.taskDao().getAllTasks().first()
            assertEquals(1, tasks.size)
            assertEquals("تست وظیفه", tasks.first().title)

            val habitId = db.habitDao().insertHabit(HabitEntity(title = "مطالعه"))
            assertTrue(habitId > 0)
            val habits = db.habitDao().getAllHabits().first()
            assertEquals(1, habits.size)

            val blockId = db.scheduleDao().insertSchedule(
                ScheduleBlockEntity(
                    title = "جلسه تمرکز",
                    dateKey = "1405-09-09",
                    startMinutes = 540,
                    endMinutes = 600
                )
            )
            assertTrue(blockId > 0)
            val schedules = db.scheduleDao().getAllSchedules().first()
            assertEquals(1, schedules.size)
        } finally {
            db.close()
        }
    }
}
