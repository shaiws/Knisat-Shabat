package com.shaiws.shabbat

import android.content.Context
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.google.android.gms.wearable.PutDataMapRequest
import com.google.android.gms.wearable.Wearable
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Everything that has to follow a change of data or settings: widgets, alarms, the watch. */
fun applyChanges(context: Context) {
    updateWidgets(context)
    Alarms.schedule(context)
    sendCityToWatch(context)
}

private fun sendCityToWatch(context: Context) {
    // Fails quietly on a phone with no watch or no Google Play services.
    runCatching {
        val request = PutDataMapRequest.create("/settings").apply { dataMap.putString("city", Store(context).city.name) }
        Wearable.getDataClient(context).putDataItem(request.asPutDataRequest().setUrgent())
    }
}

class RefreshWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        runCatching { repository(applicationContext).refresh() }.fold(
            onSuccess = { applyChanges(applicationContext); Result.success() },
            onFailure = { Result.retry() },
        )
    }

    companion object {
        fun schedule(context: Context) {
            val request = PeriodicWorkRequestBuilder<RefreshWorker>(1, TimeUnit.DAYS)
                .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
                .build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork("refresh", ExistingPeriodicWorkPolicy.KEEP, request)
        }
    }
}
