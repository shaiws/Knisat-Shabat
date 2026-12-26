package com.shaiws.shabbat.core

import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalTime
import java.time.ZonedDateTime

/** Words for a period, shared by the phone, widgets, reminders and watch. */
val Period.kind: String
    get() {
        val shabbat = records.any { it.isShabbat }
        val holiday = records.any { !it.isShabbat }
        return when {
            shabbat && holiday -> "חג ושבת"
            holiday -> "החג"
            else -> "שבת"
        }
    }
val Period.entryLabel: String get() = "כניסת $kind"
val Period.exitLabel: String get() = "צאת $kind"
/** Said once the period is over: a new week after a Saturday, otherwise just that the holiday has ended. */
val Period.exitGreeting: String get() = if (end.dayOfWeek == DayOfWeek.SATURDAY) "שבוע טוב" else "החג יצא"

fun Status.label(): String = if (this is Status.Upcoming) period.entryLabel else period.exitLabel

/** The same stretch as [period], with another city's times. */
fun samePeriod(records: List<DayRecord>, city: City, period: Period): Period? =
    Periods.build(records, city).firstOrNull { p -> p.records.any { it.date == period.main.date } }

data class ReminderPrefs(
    val beforeEntry: Boolean = true,
    val minutesBefore: Int = 40,
    val morningOfEntry: Boolean = true,
    val atExit: Boolean = false,
)

/** [title] is null for a moment that only redraws the widgets. */
data class Event(val at: Instant, val title: String?, val text: String?)

object Reminders {
    private val MORNING: LocalTime = LocalTime.of(9, 0)

    /** Every moment after [after] that needs an alarm, earliest first. */
    fun events(periods: List<Period>, city: City, prefs: ReminderPrefs, after: Instant, count: Int = 3): List<Event> {
        val out = mutableListOf<Event>()
        periods.filter { it.end.toInstant().isAfter(after) }.take(count).forEach { p ->
            val entry = Hebrew.time(p.start.toLocalTime())
            val detail = "${p.entryLabel} ב${city.he} ב־$entry · ${p.main.title}"
            if (prefs.beforeEntry) {
                val m = prefs.minutesBefore
                val lead = if (m == 60) "עוד שעה" else "עוד $m דקות"
                val what = if (p.records.first().isShabbat) "להדלקת נרות" else "לכניסת החג"
                out.add(Event(p.start.minusMinutes(m.toLong()).toInstant(), "$lead $what", detail))
            }
            if (prefs.morningOfEntry) {
                val morning = ZonedDateTime.of(p.start.toLocalDate(), MORNING, ISRAEL)
                if (morning.isBefore(p.start)) out.add(Event(morning.toInstant(), "היום ${p.entryLabel} ב־$entry", detail))
            }
            out.add(Event(p.start.toInstant(), null, null))
            out.add(
                if (prefs.atExit) Event(p.end.toInstant(), p.exitGreeting, "${p.exitLabel} ב${city.he}")
                else Event(p.end.toInstant(), null, null)
            )
        }
        return out.filter { it.at.isAfter(after) }.sortedBy { it.at }
    }
}
