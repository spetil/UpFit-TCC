package com.example.upfit.data.local

import android.content.Context
import android.content.SharedPreferences

class UserPreferences(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("upfit_prefs", Context.MODE_PRIVATE)

    fun salvarEmail(email: String, lembrar: Boolean) {
        with(prefs.edit()) {
            if (lembrar) {
                putString("saved_email", email)
                putBoolean("remember_email", true)
            } else {
                remove("saved_email")
                putBoolean("remember_email", false)
            }
            apply()
        }
    }

    fun obterEmailSalvo(): String {
        return if (prefs.getBoolean("remember_email", false)) {
            prefs.getString("saved_email", "") ?: ""
        } else {
            ""
        }
    }

    fun deveLembrar(): Boolean {
        return prefs.getBoolean("remember_email", false)
    }
}