package com.nava.app.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "nava_settings")

data class NavaSettings(
    val darkMode: Boolean = true,
    val accentKey: String = "gold",
    val pinEnabled: Boolean = false,
    val pinCode: String = "",
    val userName: String = "",
    val soundEnabled: Boolean = true
)

class SettingsStore(private val context: Context) {
    private object Keys {
        val DARK = booleanPreferencesKey("dark_mode")
        val ACCENT = stringPreferencesKey("accent_key")
        val PIN_ENABLED = booleanPreferencesKey("pin_enabled")
        val PIN = stringPreferencesKey("pin_code")
        val USER = stringPreferencesKey("user_name")
        val SOUND = booleanPreferencesKey("sound_enabled")
    }

    val settings: Flow<NavaSettings> = context.dataStore.data.map { p ->
        NavaSettings(
            darkMode = p[Keys.DARK] ?: true,
            accentKey = p[Keys.ACCENT] ?: "gold",
            pinEnabled = p[Keys.PIN_ENABLED] ?: false,
            pinCode = p[Keys.PIN] ?: "",
            userName = p[Keys.USER] ?: "",
            soundEnabled = p[Keys.SOUND] ?: true
        )
    }

    suspend fun setDarkMode(value: Boolean) { context.dataStore.edit { it[Keys.DARK] = value } }
    suspend fun setAccent(key: String) { context.dataStore.edit { it[Keys.ACCENT] = key } }
    suspend fun setUserName(name: String) { context.dataStore.edit { it[Keys.USER] = name } }
    suspend fun setSound(enabled: Boolean) { context.dataStore.edit { it[Keys.SOUND] = enabled } }
    suspend fun setPin(enabled: Boolean, pin: String) {
        context.dataStore.edit {
            it[Keys.PIN_ENABLED] = enabled
            it[Keys.PIN] = pin
        }
    }
}
