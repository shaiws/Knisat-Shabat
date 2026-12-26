package com.shaiws.shabbat.core

import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime

val ISRAEL: ZoneId = ZoneId.of("Asia/Jerusalem")

/** One unbroken stretch of Shabbat and/or holiday in one city. A holiday running into Shabbat is one period. */
data class Period(val start: ZonedDateTime, val end: ZonedDateTime, val records: List<DayRecord>) {
    /** The record to name the period after: the Shabbat's parasha, or the holiday, or both. */
    val title: String get() = records.map { it.title }.distinct().joinToString(" ו")
    val main: DayRecord get() = records.firstOrNull { it.isShabbat } ?: records.first()
}

sealed interface Status {
    val period: Period
    /** The moment the countdown runs to. */
    val target: ZonedDateTime
    data class Upcoming(override val period: Period) : Status { override val target get() = period.start }
    data class Now(override val period: Period) : Status { override val target get() = period.end }
}

object Periods {
    /**
     * Builds periods for [city]. A record's entry time is on the day before its date, its exit time on its date.
     * Records on consecutive days that overlap, or that lack an entry or exit between them, are joined.
     * Rows with no times at all (minor holidays) are not periods.
     */
    fun build(records: List<DayRecord>, city: City): List<Period> {
        class Open(var start: ZonedDateTime?, var end: ZonedDateTime?, var last: LocalDate, val rows: MutableList<DayRecord>)
        val out = mutableListOf<Period>()
        var cur: Open? = null
        fun close() {
            val c = cur ?: return
            val s = c.start
            val e = c.end
            if (s != null && e != null && e.isAfter(s)) out.add(Period(s, e, c.rows.toList()))
            cur = null
        }
        records.sortedBy { it.date }.forEach { r ->
            val t = r.times(city)
            if (t.entry == null && t.exit == null) return@forEach
            val start = t.entry?.let { ZonedDateTime.of(r.date.minusDays(1), it, ISRAEL) }
            val end = t.exit?.let { ZonedDateTime.of(r.date, it, ISRAEL) }
            val c = cur
            val joins = c != null && !r.date.isAfter(c.last.plusDays(1)) &&
                (c.end == null || start == null || !start.isAfter(c.end))
            if (joins) {
                c!!
                if (end != null && (c.end == null || end.isAfter(c.end))) c.end = end
                c.last = r.date
                c.rows.add(r)
            } else {
                close()
                cur = Open(start, end, r.date, mutableListOf(r))
            }
        }
        close()
        return out
    }

    fun status(periods: List<Period>, now: Instant): Status? {
        val p = periods.firstOrNull { it.end.toInstant().isAfter(now) } ?: return null
        return if (p.start.toInstant().isAfter(now)) Status.Upcoming(p) else Status.Now(p)
    }

    /** Fill of the countdown bar: the last six hours before entry, then the share of Shabbat that has passed. */
    fun progress(status: Status, now: Instant): Float {
        val p = status.period
        val value = when (status) {
            is Status.Upcoming -> 1f - Duration.between(now, p.start.toInstant()).seconds / (6f * 3600)
            is Status.Now -> Duration.between(p.start.toInstant(), now).seconds.toFloat() /
                Duration.between(p.start, p.end).seconds
        }
        return value.coerceIn(0f, 1f)
    }
}
