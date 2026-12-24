package com.example.boardlink.services

import com.example.boardlink.models.Role
import com.example.boardlink.models.User
import java.util.Locale

/**
 * Temporary in-memory accounts so the screens can be tested.
 * Replace with Firebase Authentication later. Registered accounts are lost when the app closes.
 */
object AuthService {
    private val users = HashMap<String, User>()
    private val passwords = HashMap<String, String>()

    init {
        add(User("Demo Admin", "admin@boardlink.test", Role.ADMIN), "Test@123")
        add(User("Demo Developer", "dev@boardlink.test", Role.DEVELOPER), "Test@123")
        add(User("Demo Lab Staff", "lab@boardlink.test", Role.LAB_STAFF), "Test@123")
    }

    private fun key(email: String) = email.trim().lowercase(Locale.ROOT)

    private fun add(user: User, password: String) {
        users[key(user.email)] = user
        passwords[key(user.email)] = password
    }

    /** Returns the user, or null if the email or password is wrong. */
    fun login(email: String, password: String): User? =
        if (password == passwords[key(email)]) users[key(email)] else null

    /** Public registration always creates a developer. Returns null if the email is taken. */
    fun register(name: String, email: String, password: String): User? {
        if (users.containsKey(key(email))) return null
        val user = User(name, key(email), Role.DEVELOPER)
        add(user, password)
        return user
    }
}
