package com.example.concertx.util

import android.content.Context

class SessionManager(context: Context) {

    private val prefs = context.getSharedPreferences("concertx_session", Context.MODE_PRIVATE)

    fun saveSession(userId: Int) {
        prefs.edit().putInt("user_id", userId).apply()
    }

    fun getUserId(): Int {
        return prefs.getInt("user_id", -1)
    }

    fun isLoggedIn(): Boolean {
        return getUserId() != -1
    }

    fun clearSession() {
        prefs.edit().clear().apply()
    }
}