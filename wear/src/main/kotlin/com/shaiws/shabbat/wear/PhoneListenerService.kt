package com.shaiws.shabbat.wear

import com.google.android.gms.wearable.DataEvent
import com.google.android.gms.wearable.DataEventBuffer
import com.google.android.gms.wearable.DataMapItem
import com.google.android.gms.wearable.WearableListenerService
import com.shaiws.shabbat.core.City

class PhoneListenerService : WearableListenerService() {
    override fun onDataChanged(events: DataEventBuffer) {
        events.filter { it.type == DataEvent.TYPE_CHANGED && it.dataItem.uri.path == "/settings" }.forEach { event ->
            DataMapItem.fromDataItem(event.dataItem).dataMap.getString("city")?.let { WatchData.setCity(this, City.of(it)) }
        }
    }
}
