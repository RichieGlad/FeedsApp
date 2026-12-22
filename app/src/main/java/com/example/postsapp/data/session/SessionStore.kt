package com.example.postsapp.data.session

import android.content.SharedPreferences
import javax.inject.Inject
import androidx.core.content.edit

/** Remembers who is logged in. The password is deliberately never stored. */
interface SessionStore {
    val userEmail: String?
    fun logIn(email: String)
    fun logOut()
}

class SharedPreferencesSessionStore @Inject constructor(
    private val preferences: SharedPreferences,
) : SessionStore {

    override val userEmail: String?
        get() = preferences.getString(KEY_EMAIL, null)

    override fun logIn(email: String) {
        preferences.edit { putString(KEY_EMAIL, email) }
    }

    override fun logOut() {
        preferences.edit { remove(KEY_EMAIL) }
    }

    private companion object {
        const val KEY_EMAIL = "email"
    }
}
