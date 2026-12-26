package com.shaiws.shabbat.ui

import com.shaiws.shabbat.core.City
import com.shaiws.shabbat.core.CityTimes
import com.shaiws.shabbat.core.DayRecord
import com.shaiws.shabbat.core.ISRAEL
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

/**
 * Screenshot data. Only Vayechi comes from the real dataset (a sample response);
 * every other row has made-up times and exists to fill the screens.
 */
object Sample {
    private fun row(date: String, name: String, heb: String, type: String, vararg t: String) = DayRecord(
        LocalDate.parse(date), name, heb, type,
        City.entries.mapIndexed { i, c -> c to CityTimes(LocalTime.parse(t[i * 2]), LocalTime.parse(t[i * 2 + 1])) }.toMap(),
    )

    val records = listOf(
        row("2026-12-26", "ויחי", "ט״ז טבת ה׳תשפ״ז", "שבת", "16:07", "17:22", "16:21", "17:23", "16:10", "17:21", "16:24", "17:25"),
        row("2027-01-02", "שמות", "כ״ג טבת ה׳תשפ״ז", "שבת", "16:12", "17:28", "16:26", "17:29", "16:15", "17:27", "16:29", "17:31"),
        row("2027-01-09", "וארא", "א׳ שבט ה׳תשפ״ז", "שבת", "16:18", "17:33", "16:32", "17:34", "16:21", "17:32", "16:35", "17:36"),
        row("2027-01-16", "בא", "ח׳ שבט ה׳תשפ״ז", "שבת", "16:24", "17:39", "16:38", "17:40", "16:27", "17:38", "16:41", "17:42"),
        row("2027-04-22", "פסח", "ט״ו ניסן ה׳תשפ״ז", "חג", "18:41", "19:56", "18:55", "19:57", "18:47", "19:58", "18:55", "19:55"),
        row("2027-04-28", "שביעי של פסח", "כ״א ניסן ה׳תשפ״ז", "חג", "18:45", "20:01", "19:00", "20:02", "18:52", "20:03", "18:59", "20:00"),
        row("2027-06-11", "שבועות", "ו׳ סיוון ה׳תשפ״ז", "חג", "19:12", "20:28", "19:27", "20:30", "19:20", "20:33", "19:24", "20:27"),
        row("2027-06-12", "נשא", "ז׳ סיוון ה׳תשפ״ז", "שבת", "19:13", "20:31", "19:28", "20:32", "19:21", "20:35", "19:25", "20:29"),
    )

    fun at(s: String) = LocalDateTime.parse(s).atZone(ISRAEL).toInstant()
    val friday = at("2026-12-25T15:15")
}
