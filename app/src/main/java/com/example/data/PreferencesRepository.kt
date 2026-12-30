package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "kris_kringle_prefs")

data class UserPreferences(
    val anonymousMode: Boolean = true,
    val passPhoneMode: Boolean = true,
    val avoidReversePairs: Boolean = false,
)

class PreferencesRepository(private val context: Context) {
    private object Keys {
        val ANONYMOUS_MODE = booleanPreferencesKey("anonymous_mode")
        val PASS_PHONE_MODE = booleanPreferencesKey("pass_phone_mode")
        val AVOID_REVERSE_PAIRS = booleanPreferencesKey("avoid_reverse_pairs")
    }

    val preferences: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        UserPreferences(
            anonymousMode = prefs[Keys.ANONYMOUS_MODE] ?: true,
            passPhoneMode = prefs[Keys.PASS_PHONE_MODE] ?: true,
            avoidReversePairs = prefs[Keys.AVOID_REVERSE_PAIRS] ?: false,
        )
    }

    suspend fun setAnonymousMode(enabled: Boolean) {
        context.dataStore.edit { it[Keys.ANONYMOUS_MODE] = enabled }
    }

    suspend fun setPassPhoneMode(enabled: Boolean) {
        context.dataStore.edit { it[Keys.PASS_PHONE_MODE] = enabled }
    }

    suspend fun setAvoidReversePairs(enabled: Boolean) {
        context.dataStore.edit { it[Keys.AVOID_REVERSE_PAIRS] = enabled }
    }
}
