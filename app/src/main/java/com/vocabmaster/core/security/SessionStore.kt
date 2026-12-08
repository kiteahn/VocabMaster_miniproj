package com.vocabmaster.core.security

import android.content.Context

/**
 * Luu phien dang nhap hien tai bang SharedPreferences (API co san cua Android).
 * Chi luu id + ten hien thi, khong luu mat khau.
 */
class SessionStore(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun isLoggedIn(): Boolean = prefs.getLong(KEY_USER_ID, 0L) > 0L

    fun userId(): Long = prefs.getLong(KEY_USER_ID, 0L)

    fun displayName(): String = prefs.getString(KEY_DISPLAY_NAME, "").orEmpty()

    fun save(userId: Long, displayName: String) {
        prefs.edit()
            .putLong(KEY_USER_ID, userId)
            .putString(KEY_DISPLAY_NAME, displayName)
            .apply()
    }

    fun clear() {
        prefs.edit().clear().apply()
    }

    private companion object {
        const val PREFS_NAME = "vocab_session"
        const val KEY_USER_ID = "user_id"
        const val KEY_DISPLAY_NAME = "display_name"
    }
}
