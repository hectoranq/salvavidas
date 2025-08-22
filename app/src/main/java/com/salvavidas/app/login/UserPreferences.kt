package com.salvavidas.app.login
import android.content.Context
import android.content.SharedPreferences

class UserPreferences(context: Context) {
    private val preferences: SharedPreferences =
        context.getSharedPreferences("user_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_EMAIL = "key_email"
        private const val KEY_REMEMBER_ME = "key_remember_me"
    }

    fun saveEmail(email: String) {
        preferences.edit().putString(KEY_EMAIL, email).apply()
    }

    fun getEmail(): String? {
        return preferences.getString(KEY_EMAIL, null)
    }

    fun saveRememberMe(remember: Boolean) {
        preferences.edit().putBoolean(KEY_REMEMBER_ME, remember).apply()
    }

    fun shouldRememberMe(): Boolean {
        return preferences.getBoolean(KEY_REMEMBER_ME, false)
    }

    fun clear() {
        preferences.edit().remove(KEY_EMAIL).remove(KEY_REMEMBER_ME).apply()
    }
}