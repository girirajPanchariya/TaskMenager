package com.cscorner.taskmenager.perference

import android.content.Context

class SessionManager(
    context: Context
) {

    private val preferences =
        context.getSharedPreferences(
            "team_task_session",
            Context.MODE_PRIVATE
        )

    companion object {

        private const val KEY_USER_ID =
            "user_id"

        private const val KEY_NAME =
            "name"

        private const val KEY_EMAIL =
            "email"

        private const val KEY_ROLE =
            "role"

        private const val KEY_LOGGED_IN =
            "logged_in"
    }

    fun saveSession(
        userId: Int,
        name: String,
        email: String,
        role: String
    ) {

        preferences.edit()
            .putInt(
                KEY_USER_ID,
                userId
            )
            .putString(
                KEY_NAME,
                name
            )
            .putString(
                KEY_EMAIL,
                email
            )
            .putString(
                KEY_ROLE,
                role
            )
            .putBoolean(
                KEY_LOGGED_IN,
                true
            )
            .apply()
    }

    fun getUserId(): Int {

        return preferences.getInt(
            KEY_USER_ID,
            -1
        )
    }

    fun getName(): String {

        return preferences.getString(
            KEY_NAME,
            ""
        ) ?: ""
    }

    fun getEmail(): String {

        return preferences.getString(
            KEY_EMAIL,
            ""
        ) ?: ""
    }

    fun getRole(): String {

        return preferences.getString(
            KEY_ROLE,
            ""
        ) ?: ""
    }

    fun isLoggedIn(): Boolean {

        return preferences.getBoolean(
            KEY_LOGGED_IN,
            false
        )
    }

    fun isAdmin(): Boolean {

        return getRole()
            .equals(
                "ADMIN",
                ignoreCase = true
            )
    }

    fun isMember(): Boolean {

        return getRole()
            .equals(
                "MEMBER",
                ignoreCase = true
            )
    }

    fun logout() {

        preferences.edit()
            .clear()
            .apply()
    }
}