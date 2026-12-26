package com.shaiws.shabbat.core

import java.time.LocalDate
import java.time.LocalTime

/** The four cities the Ministry of Religious Services publishes. [key] is the column prefix in the dataset. */
enum class City(val key: String, val he: String) {
    JERUSALEM("Jerusalem", "ירושלים"),
    TEL_AVIV("TelAviv", "תל אביב"),
    HAIFA("Hayfa", "חיפה"),
    BEER_SHEVA("BeerSheva", "באר שבע");

    companion object {
        val DEFAULT = TEL_AVIV
        fun of(name: String?): City = entries.firstOrNull { it.name == name } ?: DEFAULT
    }
}

data class CityTimes(val entry: LocalTime?, val exit: LocalTime?)

/** Names the published app treated as holidays rather than weekly portions. */
private val HOLIDAY_WORDS =
    listOf("ראש השנה", "יום כיפור", "סוכות", "שמחת תורה", "פסח", "שבועות", "שחוהמ")

/** One row of the dataset. [date] is the day of the Shabbat or holiday itself (the exit day). */
data class DayRecord(
    val date: LocalDate,
    val name: String,
    val hebDate: String,
    val type: String,
    val times: Map<City, CityTimes>,
) {
    val isShabbat: Boolean get() = type.trim() == "שבת"

    /** A holiday row, or a Shabbat that the dataset names after a holiday. */
    val isHoliday: Boolean get() = !isShabbat || HOLIDAY_WORDS.any { it in name }

    val title: String
        get() = when {
            "שחוהמ\"ס" in name -> "שבת חול המועד סוכות"
            "שחוהמ\"פ" in name -> "שבת חול המועד פסח"
            !isShabbat -> name.ifBlank { type }
            name.isBlank() -> "שבת"
            isHoliday -> name
            name.startsWith("פרשת") || name.startsWith("שבת") -> name
            else -> "פרשת $name"
        }

    /** Hebrew date without the year, e.g. "כ״ג טבת". */
    val hebDayMonth: String get() = hebDate.replace(Regex("\\s+ה['׳]?ת.*$"), "").trim()

    fun times(city: City): CityTimes = times[city] ?: CityTimes(null, null)
}
