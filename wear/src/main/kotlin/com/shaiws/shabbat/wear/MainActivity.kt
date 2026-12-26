package com.shaiws.shabbat.wear

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.google.android.gms.wearable.DataMapItem
import com.google.android.gms.wearable.Wearable
import com.shaiws.shabbat.core.City
import com.shaiws.shabbat.wearui.WatchScreen
import com.shaiws.shabbat.wearui.WatchState
import java.time.Instant
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    private var state by mutableStateOf<WatchState?>(null)

    private fun load() {
        state = WatchState(WatchData.city(this), WatchData.repository(this).cached(), Instant.now())
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        load()
        WatchData.refreshIfStale(this) { runOnUiThread { load() } }
        // Pick up a city the phone sent before this app was installed or running.
        runCatching {
            Wearable.getDataClient(this).dataItems.addOnSuccessListener { items ->
                items.firstOrNull { it.uri.path == "/settings" }?.let { item ->
                    DataMapItem.fromDataItem(item).dataMap.getString("city")?.let { WatchData.setCity(this, City.of(it)); load() }
                }
                items.release()
            }
        }
        setContent {
            LaunchedEffect(Unit) {
                while (true) {
                    delay(5_000)
                    load()
                }
            }
            state?.let { s ->
                WatchScreen(s, onCity = {
                    WatchData.setCity(this, City.entries[(s.city.ordinal + 1) % City.entries.size])
                    load()
                })
            }
        }
    }
}
