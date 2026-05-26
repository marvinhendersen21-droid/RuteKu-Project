package com.example.ruteku.utils

import android.content.Context
import android.content.SharedPreferences
import com.example.ruteku.data.model.User

class SessionManager(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("ruteku_session", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_IS_LOGGED_IN = "is_logged_in"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_FULL_NAME = "full_name"
        private const val KEY_USERNAME = "username"
        private const val KEY_EMAIL = "email"
        private const val KEY_PHONE = "phone"
        private const val KEY_LOCATION = "location"
        private const val KEY_PROFILE_PHOTO = "profile_photo"
    }

    fun saveUser(user: User) {
        val editor = prefs.edit()

        editor.putBoolean(KEY_IS_LOGGED_IN, true)
        editor.putInt(KEY_USER_ID, user.id)
        editor.putString(KEY_FULL_NAME, user.full_name)
        editor.putString(KEY_USERNAME, user.username)
        editor.putString(KEY_EMAIL, user.email)
        editor.putString(KEY_PHONE, user.phone)
        editor.putString(KEY_LOCATION, user.location)
        editor.putString(KEY_PROFILE_PHOTO, user.profile_photo)

        editor.apply()
    }

    fun isLoggedIn(): Boolean {
        return prefs.getBoolean(KEY_IS_LOGGED_IN, false)
    }

    fun getUserId(): Int {
        return prefs.getInt(KEY_USER_ID, 0)
    }

    fun getFullName(): String {
        return prefs.getString(KEY_FULL_NAME, "User") ?: "User"
    }

    fun getUsername(): String {
        return prefs.getString(KEY_USERNAME, "ruteku_user") ?: "ruteku_user"
    }

    fun getEmail(): String {
        return prefs.getString(KEY_EMAIL, "user@example.com") ?: "user@example.com"
    }

    fun getPhone(): String {
        return prefs.getString(KEY_PHONE, "") ?: ""
    }

    fun getLocation(): String {
        return prefs.getString(KEY_LOCATION, "") ?: ""
    }

    fun getProfilePhoto(): String {
        return prefs.getString(KEY_PROFILE_PHOTO, "") ?: ""
    }

    fun logout() {
        prefs.edit().clear().apply()
    }
}