package com.shaiws.shabbat.core

import java.net.HttpURLConnection
import java.net.URL

/** The public dataset on data.gov.il, read whole in one request, as the published app does. */
object Api {
    const val BASE = "https://data.gov.il/api/3/action/datastore_search"
    const val RESOURCE = "cfe1dd76-a7f8-453a-aa42-88e5db30d567"
    const val URL_ALL = "$BASE?resource_id=$RESOURCE&limit=5000"

    fun httpGet(url: String): String {
        val c = URL(url).openConnection() as HttpURLConnection
        c.connectTimeout = 15_000
        c.readTimeout = 20_000
        c.setRequestProperty("Accept", "application/json")
        c.setRequestProperty("User-Agent", "ShabbatTimes/1.0 (Android)")
        try {
            check(c.responseCode == 200) { "HTTP ${c.responseCode}" }
            return c.inputStream.bufferedReader().use { it.readText() }
        } finally {
            c.disconnect()
        }
    }
}
