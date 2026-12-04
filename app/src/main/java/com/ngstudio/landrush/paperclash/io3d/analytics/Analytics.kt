package com.ngstudio.landrush.paperclash.io3d.analytics

import android.content.Context
import android.os.Bundle
import com.google.firebase.analytics.FirebaseAnalytics

/**
 * Thin wrapper over Firebase Analytics. Null-safe: if [init] was never called (or Firebase is
 * missing its config), every call is a no-op instead of a crash.
 */
object Analytics {
    private var fa: FirebaseAnalytics? = null

    fun init(context: Context) {
        fa = FirebaseAnalytics.getInstance(context.applicationContext)
    }

    /** Honour a user privacy toggle. Off stops all collection for this install. */
    fun setEnabled(enabled: Boolean) {
        fa?.setAnalyticsCollectionEnabled(enabled)
    }

    fun logEvent(name: String, params: Map<String, Any?> = emptyMap()) {
        val fa = fa ?: return
        val b = Bundle()
        for ((k, v) in params) {
            when (v) {
                is String -> b.putString(k, v)
                is Int -> b.putLong(k, v.toLong())
                is Long -> b.putLong(k, v)
                is Float -> b.putDouble(k, v.toDouble())
                is Double -> b.putDouble(k, v)
                is Boolean -> b.putLong(k, if (v) 1L else 0L)
                null -> {}
                else -> b.putString(k, v.toString())
            }
        }
        fa.logEvent(name, b)
    }

    fun setUserProperty(name: String, value: String?) {
        fa?.setUserProperty(name, value)
    }

    // ---- Convenience events; call these from the game where it makes sense. ----

    fun appOpen() = logEvent("app_open")

    fun screen(name: String) = logEvent(
        FirebaseAnalytics.Event.SCREEN_VIEW,
        mapOf(FirebaseAnalytics.Param.SCREEN_NAME to name),
    )

    fun levelStart(level: Int) = logEvent("level_start", mapOf("level" to level))

    fun levelComplete(level: Int, stars: Int) =
        logEvent("level_complete", mapOf("level" to level, "stars" to stars))

    fun shapeConquered(shapeId: String) =
        logEvent("shape_conquered", mapOf("shape_id" to shapeId))

    fun purchase(item: String, coins: Int) =
        logEvent("shop_purchase", mapOf("item" to item, "coins" to coins))
}
