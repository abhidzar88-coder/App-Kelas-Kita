package com.example.data

import android.content.Context

class SessionPrefs(context: Context) {
    private val prefs = context.getSharedPreferences("kelaskita_prefs", Context.MODE_PRIVATE)

    fun saveSession(userId: String, remember: Boolean) {
        prefs.edit().apply {
            putString(KEY_USER_ID, userId)
            putBoolean(KEY_REMEMBER, remember)
            apply()
        }
    }

    fun getRememberedUserId(): String? {
        return if (prefs.getBoolean(KEY_REMEMBER, false)) {
            prefs.getString(KEY_USER_ID, null)
        } else null
    }

    fun clearSession() {
        prefs.edit()
            .remove(KEY_USER_ID)
            .putBoolean(KEY_REMEMBER, false)
            .apply()
    }

    fun getPendingSyncCount(): Int = prefs.getInt(KEY_PENDING_SYNC, 0)

    fun incrementPendingSync() {
        val current = getPendingSyncCount()
        prefs.edit().putInt(KEY_PENDING_SYNC, current + 1).apply()
    }

    fun resetPendingSync() {
        prefs.edit().putInt(KEY_PENDING_SYNC, 0).apply()
    }

    companion object {
        private const val KEY_USER_ID = "logged_user_id"
        private const val KEY_REMEMBER = "remember_me"
        private const val KEY_PENDING_SYNC = "pending_sync_count"
    }
}
