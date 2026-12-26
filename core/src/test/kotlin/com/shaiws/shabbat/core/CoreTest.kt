package com.shaiws.shabbat.core

import java.io.File
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZonedDateTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs
import kotlin.test.assertTrue

class CoreTest {
    /** A real response from the dataset, unchanged. */
    private val sample = """{"success":true,"result":{"resource_id":"cfe1dd76-a7f8-453a-aa42-88e5db30d567","total":5,"records":[
      {"_id":426,"parasha":"ויחי","heb_date":"ט״ז טבת ה'תשפ\"ז","date":"2026-12-26 00:00:00","type":"שבת",
       "Jerusalem_in":"16:07:00","Jerusalem_out":"17:22:00","TelAviv_in":"16:21:00","TelAviv_out":"17:23:00",
       "Hayfa_in":"16:10:00","Hayfa_out":"17:21:00","BeerSheva_in":"16:24:00","BeerSheva_out":"17:25:00","rank":0.09016734}]}}"""

    private fun at(s: String): Instant = ZonedDateTime.of(java.time.LocalDateTime.parse(s), ISRAEL).toInstant()

    private fun record(date: String, name: String, type: String, entry: String?, exit: String?) = DayRecord(
        LocalDate.parse(date), name, "", type,
        mapOf(City.TEL_AVIV to CityTimes(entry?.let(LocalTime::parse), exit?.let(LocalTime::parse))),
    )

    @Test fun parsesTheSample() {
        val r = Parser.parseResponse(sample).single()
        assertEquals("פרשת ויחי", r.title)
        assertEquals("ט״ז טבת", r.hebDayMonth)
        assertEquals(LocalTime.of(16, 10), r.times(City.HAIFA).entry)
        assertEquals(LocalTime.of(17, 23), r.times(City.TEL_AVIV).exit)
    }

    @Test fun cacheRoundTrip() {
        val records = Parser.parseResponse(sample)
        assertEquals(records, Parser.parseResponse(Parser.encode(records)))
    }

    @Test fun entryIsTheDayBefore() {
        val periods = Periods.build(Parser.parseResponse(sample), City.TEL_AVIV)
        val before = Periods.status(periods, at("2026-12-25T15:15"))
        assertIs<Status.Upcoming>(before)
        assertEquals(at("2026-12-25T16:21"), before.target.toInstant())
        assertEquals("בעוד שעה ו־6 דקות", Hebrew.countdown(at("2026-12-25T15:15"), before.target.toInstant()))
        val during = Periods.status(periods, at("2026-12-26T14:00"))
        assertIs<Status.Now>(during)
        assertEquals("בעוד 3 שעות ו־23 דקות", Hebrew.countdown(at("2026-12-26T14:00"), during.target.toInstant()))
        assertEquals(null, Periods.status(periods, at("2026-12-26T17:23")))
    }

    @Test fun holidayRunningIntoShabbatIsOnePeriod() {
        val rows = listOf(
            record("2027-06-11", "שבועות", "חג", "19:27", "20:30"),
            record("2027-06-12", "נשא", "שבת", "19:28", "20:32"),
        )
        val p = Periods.build(rows, City.TEL_AVIV).single()
        assertEquals(at("2027-06-10T19:27"), p.start.toInstant())
        assertEquals(at("2027-06-12T20:32"), p.end.toInstant())
        assertEquals("פרשת נשא", p.main.title)
    }

    @Test fun missingExitOnFirstDayStillJoins() {
        val rows = listOf(
            record("2027-10-02", "ראש השנה", "חג", "18:00", null),
            record("2027-10-03", "ראש השנה ב", "חג", null, "19:05"),
        )
        val p = Periods.build(rows, City.TEL_AVIV).single()
        assertEquals(at("2027-10-01T18:00"), p.start.toInstant())
        assertEquals(at("2027-10-03T19:05"), p.end.toInstant())
    }

    @Test fun separateWeeksStaySeparate() {
        val rows = listOf(
            record("2026-12-26", "ויחי", "שבת", "16:21", "17:23"),
            record("2027-01-02", "שמות", "שבת", "16:26", "17:29"),
            record("2027-01-05", "משהו", "צום", null, null),
        )
        assertEquals(2, Periods.build(rows, City.TEL_AVIV).size)
    }

    @Test fun countdownWords() {
        val t = at("2026-12-25T12:00")
        assertEquals("בעוד דקה", Hebrew.countdown(t, t.plusSeconds(30)))
        assertEquals("בעוד שעתיים", Hebrew.countdown(t, t.plusSeconds(7200)))
        assertEquals("בעוד שעה ודקה", Hebrew.countdown(t, t.plusSeconds(3660)))
        assertEquals("בעוד 6 ימים", Hebrew.countdown(t, t.plusSeconds(6 * 86400 + 100)))
        assertEquals("1:06", Hebrew.shortCountdown(t, t.plusSeconds(66 * 60)))
    }

    @Test fun failedRefreshKeepsTheCache() {
        val file = File.createTempFile("cache", ".json").apply { delete() }
        val today = LocalDate.parse("2026-12-25")
        val first = Repository(file) { sample }.refresh(today)
        assertEquals(1, first.size)
        assertFailsWith<IllegalStateException> { Repository(file) { error("offline") }.refresh(today) }
        assertFailsWith<IllegalStateException> {
            Repository(file) { """{"success":true,"result":{"records":[]}}""" }.refresh(today)
        }
        assertEquals(first, Repository(file).cached())
        file.delete()
    }

    @Test fun holidayNamesAreNotPortions() {
        fun title(name: String) = record("2027-04-24", name, "שבת", null, null).title
        assertEquals("שבת חול המועד פסח", title("שחוהמ\"פ"))
        assertEquals("שבת חול המועד סוכות", title("שחוהמ\"ס"))
        assertEquals("ראש השנה", title("ראש השנה"))
        assertEquals("פרשת ויחי", title("ויחי"))
    }
}

class RemindersTest {
    private fun at(s: String) = ZonedDateTime.of(java.time.LocalDateTime.parse(s), ISRAEL).toInstant()
    private val rows = listOf(
        DayRecord(LocalDate.parse("2026-12-26"), "ויחי", "", "שבת",
            mapOf(City.TEL_AVIV to CityTimes(LocalTime.of(16, 21), LocalTime.of(17, 23)))),
    )

    @Test fun morningThenBeforeEntryThenExit() {
        val periods = Periods.build(rows, City.TEL_AVIV)
        val events = Reminders.events(periods, City.TEL_AVIV, ReminderPrefs(), at("2026-12-24T12:00"))
        assertEquals(listOf(at("2026-12-25T09:00"), at("2026-12-25T15:41"), at("2026-12-25T16:21"), at("2026-12-26T17:23")), events.map { it.at })
        assertEquals("עוד 40 דקות להדלקת נרות", events[1].title)
        assertEquals("כניסת שבת בתל אביב ב־16:21 · פרשת ויחי", events[1].text)
        assertEquals(null, events.last().title)
        assertEquals(1, Reminders.events(periods, City.TEL_AVIV, ReminderPrefs(), at("2026-12-25T17:00")).size)
    }

    @Test fun exitGreetingFitsTheDay() {
        fun row(date: String, type: String, entry: String, exit: String) = DayRecord(LocalDate.parse(date), "", "", type,
            mapOf(City.TEL_AVIV to CityTimes(LocalTime.parse(entry), LocalTime.parse(exit))))
        fun greeting(vararg rows: DayRecord): String? = Reminders.events(
            Periods.build(rows.toList(), City.TEL_AVIV), City.TEL_AVIV, ReminderPrefs(atExit = true), Instant.EPOCH,
        ).last().title
        val shabbat = row("2027-06-12", "שבת", "19:28", "20:32")
        assertEquals("שבוע טוב", greeting(shabbat))
        assertEquals("שבוע טוב", greeting(row("2027-06-11", "חג", "19:27", "20:30"), shabbat))
        assertEquals("החג יצא", greeting(row("2027-06-09", "חג", "19:26", "20:29")))
        assertEquals("החג יצא", greeting(shabbat, row("2027-06-13", "חג", "20:30", "20:33")))
    }
}
