package com.shaiws.shabbat.core

import java.io.File
import java.time.Duration
import java.time.Instant
import java.time.LocalDate

/** Keeps the records in one file so the app works offline. [fetch] is replaced in tests. */
class Repository(private val cache: File, private val fetch: (String) -> String = Api::httpGet) {

    fun cached(): List<DayRecord> =
        runCatching { if (cache.exists()) Parser.parseResponse(cache.readText()) else emptyList() }.getOrDefault(emptyList())

    fun isStale(now: Instant = Instant.now(), maxAge: Duration = Duration.ofDays(3)): Boolean =
        !cache.exists() || Instant.ofEpochMilli(cache.lastModified()).isBefore(now.minus(maxAge))

    /**
     * Fetches the table and keeps last week onwards. Throws, leaving the cache as it was,
     * when the request fails or brings nothing current.
     */
    @Synchronized
    fun refresh(today: LocalDate = LocalDate.now(ISRAEL)): List<DayRecord> {
        val result = Parser.parseResponse(fetch(Api.URL_ALL))
            .filter { !it.date.isBefore(today.minusDays(7)) }
            .distinctBy { Triple(it.date, it.name, it.type) }
            .sortedBy { it.date }
        // An answer with no current rows is a fault upstream; keep what we have.
        check(result.isNotEmpty()) { "no rows" }
        cache.parentFile?.mkdirs()
        val tmp = File(cache.path + ".tmp")
        tmp.writeText(Parser.encode(result))
        tmp.renameTo(cache)
        return result
    }
}
