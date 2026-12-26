package com.shaiws.shabbat.core

import java.time.DayOfWeek
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime

object Hebrew {
    private val monthsShort = listOf("ינו׳", "פבר׳", "מרץ", "אפר׳", "מאי", "יוני", "יולי", "אוג׳", "ספט׳", "אוק׳", "נוב׳", "דצמ׳")
    private val months = listOf("ינואר", "פברואר", "מרץ", "אפריל", "מאי", "יוני", "יולי", "אוגוסט", "ספטמבר", "אוקטובר", "נובמבר", "דצמבר")

    fun monthShort(d: LocalDate) = monthsShort[d.monthValue - 1]
    fun monthTitle(d: LocalDate) = "${months[d.monthValue - 1]} ${d.year}"
    fun dayMonth(d: LocalDate) = "${d.dayOfMonth}.${d.monthValue}"

    fun weekday(d: LocalDate): String = when (d.dayOfWeek) {
        DayOfWeek.SUNDAY -> "א׳"
        DayOfWeek.MONDAY -> "ב׳"
        DayOfWeek.TUESDAY -> "ג׳"
        DayOfWeek.WEDNESDAY -> "ד׳"
        DayOfWeek.THURSDAY -> "ה׳"
        DayOfWeek.FRIDAY -> "ו׳"
        DayOfWeek.SATURDAY -> "שבת"
    }

    fun time(t: LocalTime): String = "%02d:%02d".format(t.hour, t.minute)

    /** "בעוד שעה ו־6 דקות". Minutes are rounded up, so it never says zero before the moment. */
    fun countdown(now: Instant, target: Instant): String {
        val total = (Duration.between(now, target).seconds + 59) / 60
        if (total <= 0) return "עכשיו"
        val days = total / (24 * 60)
        if (days >= 2) return "בעוד $days ימים"
        val hours = total / 60
        val minutes = total % 60
        val h = when (hours) {
            0L -> ""
            1L -> "שעה"
            2L -> "שעתיים"
            else -> "$hours שעות"
        }
        val m = when {
            minutes == 0L -> ""
            minutes == 1L -> "דקה"
            else -> "$minutes דקות"
        }
        return "בעוד " + when {
            h.isEmpty() -> m
            m.isEmpty() -> h
            minutes == 1L -> "$h ו$m"
            else -> "$h ו־$m"
        }
    }

    /** "1:06" for the small places. */
    fun shortCountdown(now: Instant, target: Instant): String {
        val total = ((Duration.between(now, target).seconds + 59) / 60).coerceAtLeast(0)
        return if (total >= 48 * 60) "${total / (24 * 60)} ימים" else "%d:%02d".format(total / 60, total % 60)
    }
}
