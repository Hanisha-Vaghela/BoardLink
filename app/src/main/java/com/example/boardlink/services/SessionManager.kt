package com.example.boardlink.services

import android.content.Context
import com.example.boardlink.models.Role
import com.example.boardlink.models.User

/** Remembers who is logged in, so the app can restore the session. */
class SessionManager(context: Context) {
    private val prefs = context.getSharedPreferences("session", Context.MODE_PRIVATE)

    fun save(user: User) {
        prefs.edit()
            .putString("name", user.name)
            .putString("email", user.email)
            .putString("phone", user.phone)
            .putString("role", user.role.name)
            .apply()
    }

    /** The logged-in user, or null if nobody is logged in. */
    val user: User?
        get() {
            val role = prefs.getString("role", null) ?: return null
            return User(
                prefs.getString("name", "") ?: "",
                prefs.getString("email", "") ?: "",
                Role.valueOf(role)
            ).also { it.phone = prefs.getString("phone", "") ?: "" }
        }

    fun clear() {
        prefs.edit().clear().apply()
    }
}
