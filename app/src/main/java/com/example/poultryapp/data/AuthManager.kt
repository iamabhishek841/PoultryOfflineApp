package com.example.poultryapp.data

import android.content.Context
import android.content.SharedPreferences

class AuthManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("auth_prefs", Context.MODE_PRIVATE)

    init {
        if (!prefs.contains(KEY_FARM_NAME)) {
            prefs.edit()
                .putString(KEY_FARM_NAME, "My Poultry Farm")
                .putString(KEY_PASSWORD, "1234")
                .putString(KEY_RESET_PIN, "9999")
                .apply()
        }
    }

    fun getFarmName(): String = prefs.getString(KEY_FARM_NAME, "My Poultry Farm") ?: "My Poultry Farm"

    fun login(farmName: String, password: String): Boolean {
        return farmName.trim().equals(getFarmName(), ignoreCase = true) &&
            password == prefs.getString(KEY_PASSWORD, "1234")
    }

    fun resetPassword(farmName: String, resetPin: String, newPassword: String): Boolean {
        val validFarm = farmName.trim().equals(getFarmName(), ignoreCase = true)
        val validPin = resetPin == prefs.getString(KEY_RESET_PIN, "9999")
        if (validFarm && validPin) {
            prefs.edit().putString(KEY_PASSWORD, newPassword).apply()
            return true
        }
        return false
    }

    companion object {
        private const val KEY_FARM_NAME = "farm_name"
        private const val KEY_PASSWORD = "password"
        private const val KEY_RESET_PIN = "reset_pin"
    }
}
