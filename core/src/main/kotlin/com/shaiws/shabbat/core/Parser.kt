package com.shaiws.shabbat.core

import java.time.LocalDate
import java.time.LocalTime
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.put

/** Reads the data.gov.il datastore_search response. Tolerant: a bad row is skipped, a bad time is empty. */
object Parser {
    private val json = Json { ignoreUnknownKeys = true }

    fun parseResponse(body: String): List<DayRecord> {
        val root = json.parseToJsonElement(body).jsonObject
        require((root["success"] as? JsonPrimitive)?.content == "true") { "datastore_search did not succeed" }
        val records = root["result"]!!.jsonObject["records"]!!.jsonArray
        return records.mapNotNull { (it as? JsonObject)?.let(::parseRecord) }
    }

    private fun parseRecord(o: JsonObject): DayRecord? {
        val date = o.text("date").take(10).let { runCatching { LocalDate.parse(it) }.getOrNull() } ?: return null
        return DayRecord(
            date = date,
            name = o.text("parasha"),
            hebDate = o.text("heb_date"),
            type = o.text("type"),
            times = City.entries.associateWith { CityTimes(time(o.text("${it.key}_in")), time(o.text("${it.key}_out"))) },
        )
    }

    private fun JsonObject.text(key: String): String {
        val value: JsonElement? = this[key]
        return if (value == null || value is JsonNull || value !is JsonPrimitive) "" else value.content.trim()
    }

    private fun time(s: String): LocalTime? {
        if (s.isBlank()) return null
        val parts = s.split(":")
        return runCatching { LocalTime.of(parts[0].toInt(), parts[1].toInt()) }.getOrNull()
    }

    /** Writes records back in the same shape, so the cache is read by [parseResponse]. */
    fun encode(records: List<DayRecord>): String = buildJsonObject {
        put("success", true)
        put("result", buildJsonObject {
            put("records", buildJsonArray {
                records.forEach { r ->
                    add(buildJsonObject {
                        put("date", r.date.toString())
                        put("parasha", r.name)
                        put("heb_date", r.hebDate)
                        put("type", r.type)
                        City.entries.forEach { c ->
                            put("${c.key}_in", r.times(c).entry?.toString() ?: "")
                            put("${c.key}_out", r.times(c).exit?.toString() ?: "")
                        }
                    })
                }
            })
        })
    }.toString()
}
