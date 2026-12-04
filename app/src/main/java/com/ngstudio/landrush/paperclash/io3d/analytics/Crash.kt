package com.ngstudio.landrush.paperclash.io3d.analytics

import com.google.firebase.crashlytics.FirebaseCrashlytics

/**
 * Thin wrapper over Firebase Crashlytics. Uncaught crashes are reported automatically by the
 * Crashlytics SDK; these helpers add breadcrumbs, custom keys and non-fatal reports.
 */
object Crash {
    private val fc get() = FirebaseCrashlytics.getInstance()

    /** Honour a user privacy toggle. Takes effect on next launch for the automatic reporter. */
    fun setEnabled(enabled: Boolean) {
        fc.isCrashlyticsCollectionEnabled = enabled
    }

    /** A breadcrumb line attached to the next crash report. */
    fun log(message: String) = fc.log(message)

    /** Report a handled (non-fatal) exception. */
    fun record(t: Throwable) = fc.recordException(t)

    fun setKey(key: String, value: String) = fc.setCustomKey(key, value)

    fun setKey(key: String, value: Int) = fc.setCustomKey(key, value)

    fun setUserId(id: String) = fc.setUserId(id)
}
