package com.utp.centinela.data.repository

import android.content.Context
import android.content.SharedPreferences

class PrefsRepository(context: Context) {

    companion object {
        const val PREFS_NAME = "centinela_prefs"
        const val KEY_USERNAME = "username"
        const val KEY_REMEMBER = "remember_session"
        const val KEY_ROLE = "user_role"
        const val KEY_SORT_ORDER = "sort_order"
    }

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun saveSession(username: String, role: String, remember: Boolean) {
        prefs.edit().apply {
            putString(KEY_USERNAME, username)
            putString(KEY_ROLE, role)
            putBoolean(KEY_REMEMBER, remember)
            apply()
        }
    }

    fun getUsername(): String = prefs.getString(KEY_USERNAME, "") ?: ""
    fun getRole(): String = prefs.getString(KEY_ROLE, "Recepcionista") ?: "Recepcionista"
    fun isRemembered(): Boolean = prefs.getBoolean(KEY_REMEMBER, false)

    fun saveSortOrder(order: String) = prefs.edit().putString(KEY_SORT_ORDER, order).apply()
    fun getSortOrder(): String = prefs.getString(KEY_SORT_ORDER, "Nombre") ?: "Nombre"

    fun clearSession() = prefs.edit().remove(KEY_USERNAME).remove(KEY_ROLE).remove(KEY_REMEMBER).apply()
}