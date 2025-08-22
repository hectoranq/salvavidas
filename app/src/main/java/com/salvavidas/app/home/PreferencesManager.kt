package com.salvavidas.app.home

import android.content.Context
import android.content.SharedPreferences
import android.util.Log

class PreferencesManager(context: Context) {
    private val sharedPreferences: SharedPreferences =
        context.getSharedPreferences("configlangage", Context.MODE_PRIVATE)

    companion object {
        @Volatile
        private var INSTANCE: PreferencesManager? = null

        fun getInstance(context: Context): PreferencesManager {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: PreferencesManager(context).also { INSTANCE = it }
            }
        }
    }
    fun saveCodePais(code: String) {
        if (code.isBlank()) {
            Log.w("PrefsManager", "Intento de guardar valor vacío.")
            return
        }

        val result = sharedPreferences.edit().putString("codepais", code).commit()
        Log.d("PrefsManager", "Guardando codepais = $code | Éxito: $result")
    }

    fun getCodePais(): String? {
        val value = sharedPreferences.getString("codepais", null)
        Log.d("PrefsManager", "Leyendo codepais = $value")
        return value
    }

    // Función para guardar un String
    fun saveMessage(code: String) {
        val editor = sharedPreferences.edit()
        editor.putString("message", code)
        editor.apply()
    }

    // Función para leer un String
    fun getMessage(): String? {
        return sharedPreferences.getString("message", null)
    }

    // Función para guardar un String
    fun saveSendWathssap(code: Boolean) {
        val editor = sharedPreferences.edit()
        editor.putBoolean("sendwathssap", code)
        editor.apply()
    }

    // Función para leer un String
    fun getSendWathssap(): Boolean {
        return sharedPreferences.getBoolean("sendwathssap", false)
    }

    // Función para guardar un String
    fun saveNumberCel(code: String) {
        val editor = sharedPreferences.edit()
        editor.putString("wathssap", code)
        editor.apply()
    }

    // Función para leer un String
    fun getNumberCel(): String? {
        return sharedPreferences.getString("wathssap", null)
    }

    // Función para guardar un String
    fun saveLanguage(code: String) {
        val editor = sharedPreferences.edit()
        editor.putString("language", code)
        editor.apply()
    }

    // Función para leer un String
    fun getLanguage(): String? {
        return sharedPreferences.getString("language", null)
    }

    // Función para guardar un String
    fun saveCountry(code: Boolean) {
        val editor = sharedPreferences.edit()
        editor.putBoolean("wathssap", code)
        editor.apply()
    }

    // Función para leer un String
    fun getCountry(): Boolean {
        return sharedPreferences.getBoolean("wathssap", false)
    }



}
