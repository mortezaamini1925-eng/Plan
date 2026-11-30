package com.example.util

import java.util.Calendar
import java.util.Locale

data class JalaliDate(
    val year: Int,
    val month: Int, // 1..12
    val day: Int    // 1..31
) : Comparable<JalaliDate> {

    override fun compareTo(other: JalaliDate): Int {
        return compareValuesBy(this, other, { it.year }, { it.month }, { it.day })
    }

    fun toDateKey(): String {
        val m = month.toString().padStart(2, '0')
        val d = day.toString().padStart(2, '0')
        return "$year-$m-$d"
    }

    fun monthName(): String = MONTH_NAMES.getOrElse(month - 1) { "" }

    /**
     * Returns day of week where 0 = Saturday (شنبه) .. 6 = Friday (جمعه)
     */
    fun dayOfWeek(): Int {
        val cal = toGregorianCalendar()
        return when (cal.get(Calendar.DAY_OF_WEEK)) {
            Calendar.SATURDAY -> 0
            Calendar.SUNDAY -> 1
            Calendar.MONDAY -> 2
            Calendar.TUESDAY -> 3
            Calendar.WEDNESDAY -> 4
            Calendar.THURSDAY -> 5
            Calendar.FRIDAY -> 6
            else -> 0
        }
    }

    fun dayOfWeekName(): String = WEEKDAY_NAMES[dayOfWeek()]

    fun dayOfWeekShort(): String = WEEKDAY_SHORT_NAMES[dayOfWeek()]

    fun formatFull(usePersianDigits: Boolean = true): String {
        val raw = "${dayOfWeekName()}، $day ${monthName()} $year"
        return raw.localizeDigits(usePersianDigits)
    }

    fun formatDayMonth(usePersianDigits: Boolean = true): String {
        val raw = "$day ${monthName()}"
        return raw.localizeDigits(usePersianDigits)
    }

    fun formatNumeric(usePersianDigits: Boolean = true): String {
        val m = month.toString().padStart(2, '0')
        val d = day.toString().padStart(2, '0')
        return "$year/$m/$d".localizeDigits(usePersianDigits)
    }

    fun plusDays(days: Int): JalaliDate {
        val cal = toGregorianCalendar()
        cal.add(Calendar.DAY_OF_MONTH, days)
        return fromGregorianCalendar(cal)
    }

    fun toGregorianCalendar(hour: Int = 0, minute: Int = 0): Calendar {
        val (gy, gm, gd) = jalaliToGregorian(year, month, day)
        return Calendar.getInstance().apply {
            set(Calendar.YEAR, gy)
            set(Calendar.MONTH, gm - 1)
            set(Calendar.DAY_OF_MONTH, gd)
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
    }

    fun toEpochMillis(hour: Int = 0, minute: Int = 0): Long {
        return toGregorianCalendar(hour, minute).timeInMillis
    }

    companion object {
        val MONTH_NAMES = listOf(
            "فروردین", "اردیبهشت", "خرداد",
            "تیر", "مرداد", "شهریور",
            "مهر", "آبان", "آذر",
            "دی", "بهمن", "اسفند"
        )

        val WEEKDAY_NAMES = listOf(
            "شنبه", "یکشنبه", "دوشنبه", "سه‌شنبه", "چهارشنبه", "پنجشنبه", "جمعه"
        )

        val WEEKDAY_SHORT_NAMES = listOf(
            "ش", "ی", "د", "س", "چ", "پ", "ج"
        )

        fun today(): JalaliDate = fromGregorianCalendar(Calendar.getInstance())

        fun fromEpochMillis(millis: Long): JalaliDate {
            val cal = Calendar.getInstance().apply { timeInMillis = millis }
            return fromGregorianCalendar(cal)
        }

        fun fromGregorianCalendar(cal: Calendar): JalaliDate {
            return gregorianToJalali(
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH) + 1,
                cal.get(Calendar.DAY_OF_MONTH)
            )
        }

        fun parseDateKey(key: String): JalaliDate? {
            val parts = key.split("-")
            if (parts.size != 3) return null
            val y = parts[0].toIntOrNull() ?: return null
            val m = parts[1].toIntOrNull() ?: return null
            val d = parts[2].toIntOrNull() ?: return null
            return JalaliDate(y, m.coerceIn(1, 12), d.coerceIn(1, daysInMonth(y, m.coerceIn(1, 12))))
        }

        fun isLeapYear(jy: Int): Boolean {
            val breaks = intArrayOf(
                -61, 9, 38, 199, 426, 686, 756, 818, 1111, 1181, 1210,
                1635, 2060, 2097, 2192, 2262, 2324, 2394, 2456, 3178
            )
            var bl = breaks[0]
            var jump = 0
            var jp = breaks[0]
            for (i in 1 until breaks.size) {
                val jm = breaks[i]
                jump = jm - jp
                if (jy < jm) break
                jp = jm
            }
            var n = jy - jp
            if (jump - n < 6) {
                n = n - jump + ((jump + 4) / 33) * 33
            }
            var leap = ((n + 1) % 33 - 1) % 4
            if (leap == -1) leap = 4
            return leap == 0
        }

        fun daysInMonth(jy: Int, jm: Int): Int {
            return when {
                jm <= 6 -> 31
                jm <= 11 -> 30
                isLeapYear(jy) -> 30
                else -> 29
            }
        }

        fun gregorianToJalali(gy: Int, gm: Int, gd: Int): JalaliDate {
            val gdm = intArrayOf(0, 31, 59, 90, 120, 151, 181, 212, 243, 273, 304, 334)
            val gy2 = if (gm > 2) gy + 1 else gy
            var days = 355666 + (365 * gy) + ((gy2 + 3) / 4) - ((gy2 + 99) / 100) +
                ((gy2 + 399) / 400) + gd + gdm[gm - 1]
            var jy = -1595 + (33 * (days / 12053))
            days %= 12053
            jy += 4 * (days / 1461)
            days %= 1461
            if (days > 365) {
                jy += (days - 1) / 365
                days = (days - 1) % 365
            }
            val jm: Int
            val jd: Int
            if (days < 186) {
                jm = 1 + (days / 31)
                jd = 1 + (days % 31)
            } else {
                jm = 7 + ((days - 186) / 30)
                jd = 1 + ((days - 186) % 30)
            }
            return JalaliDate(jy, jm, jd)
        }

        fun jalaliToGregorian(jy: Int, jm: Int, jd: Int): Triple<Int, Int, Int> {
            val jyAdj = jy + 1595
            var days = -355668 + (365 * jyAdj) + ((jyAdj / 33) * 8) +
                (((jyAdj % 33) + 3) / 4) + jd +
                if (jm < 7) (jm - 1) * 31 else ((jm - 7) * 30) + 186
            var gy = 400 * (days / 146097)
            days %= 146097
            if (days > 36524) {
                gy += 100 * (--days / 36524)
                days %= 36524
                if (days >= 365) days++
            }
            gy += 4 * (days / 1461)
            days %= 1461
            if (days > 365) {
                gy += (days - 1) / 365
                days = (days - 1) % 365
            }
            var gd = days + 1
            val salA = intArrayOf(
                0, 31,
                if ((gy % 4 == 0 && gy % 100 != 0) || (gy % 400 == 0)) 29 else 28,
                31, 30, 31, 30, 31, 31, 30, 31, 30, 31
            )
            var gm = 0
            while (gm < 13 && gd > salA[gm]) {
                gd -= salA[gm]
                gm++
            }
            return Triple(gy, gm, gd)
        }

        fun formatMinutesOfDay(minutes: Int, usePersianDigits: Boolean = true): String {
            val h = (minutes / 60).coerceIn(0, 23)
            val m = (minutes % 60).coerceIn(0, 59)
            val raw = String.format(Locale.US, "%02d:%02d", h, m)
            return raw.localizeDigits(usePersianDigits)
        }
    }
}
