package com.shaiws.shabbat

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.wear.remote.interactions.RemoteActivityHelper
import com.google.android.gms.wearable.CapabilityClient
import com.google.android.gms.wearable.Wearable

/** The "install on watch" button: opens this app's Play Store page on the connected watch. */
object WatchStore {
    /** Declared by the watch app in res/values/wear.xml. */
    private const val CAPABILITY = "shabbat_watch_app"

    fun open(activity: Activity, done: () -> Unit) {
        fun say(text: String) = Toast.makeText(activity, text, Toast.LENGTH_LONG).show()
        val none = "לא נמצא שעון מחובר לטלפון"
        Wearable.getNodeClient(activity).connectedNodes
            .addOnSuccessListener { nodes ->
                if (nodes.isEmpty()) {
                    say(none)
                    return@addOnSuccessListener
                }
                val listing = Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=${activity.packageName}"))
                    .addCategory(Intent.CATEGORY_BROWSABLE)
                val helper = RemoteActivityHelper(activity)
                nodes.forEach { node ->
                    val sent = helper.startRemoteActivity(listing, node.id)
                    sent.addListener({
                        val ok = runCatching { sent.get() }.isSuccess
                        say(if (ok) "פתחנו את חנות Play בשעון. לחצו שם על התקנה" else "לא הצלחנו לפתוח את החנות בשעון")
                        done()
                    }, ContextCompat.getMainExecutor(activity))
                }
            }
            .addOnFailureListener { say(none) }
    }

    fun installed(context: Context, result: (Boolean) -> Unit) {
        // Fails quietly on a phone without Google Play services.
        runCatching {
            Wearable.getCapabilityClient(context).getCapability(CAPABILITY, CapabilityClient.FILTER_ALL)
                .addOnSuccessListener { result(it.nodes.isNotEmpty()) }
        }
    }
}
