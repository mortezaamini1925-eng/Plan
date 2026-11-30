package com.example.util

import androidx.compose.runtime.compositionLocalOf

val LocalUsePersianDigits = compositionLocalOf { true }

private val PERSIAN_DIGITS = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')
private val ARABIC_DIGITS = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')

fun String.localizeDigits(usePersian: Boolean): String {
    val sb = StringBuilder(length)
    for (ch in this) {
        when (ch) {
            in '0'..'9' -> sb.append(if (usePersian) PERSIAN_DIGITS[ch - '0'] else ch)
            in '۰'..'۹' -> sb.append(if (usePersian) ch else ('0' + (ch - '۰')))
            in '٠'..'٩' -> sb.append(if (usePersian) PERSIAN_DIGITS[ch - '٠'] else ('0' + (ch - '٠')))
            else -> sb.append(ch)
        }
    }
    return sb.toString()
}

fun Int.localize(usePersian: Boolean): String = toString().localizeDigits(usePersian)

fun formatHourMinute(hour: Int, minute: Int, usePersian: Boolean): String {
    val h = hour.toString().padStart(2, '0')
    val m = minute.toString().padStart(2, '0')
    return "$h:$m".localizeDigits(usePersian)
}

fun formatTimerSeconds(totalSeconds: Int, usePersian: Boolean): String {
    val mins = (totalSeconds / 60).coerceAtLeast(0)
    val secs = (totalSeconds % 60).coerceAtLeast(0)
    val raw = "${mins.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}"
    return raw.localizeDigits(usePersian)
}
