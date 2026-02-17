package com.example.satalignsolutions.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.satalignsolutions.data.model.UserPreferences
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "satalign_prefs")

@Singleton
class DataStoreManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val dataStore = context.dataStore

    companion object {
        val KEY_IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
        val KEY_USER_ID = stringPreferencesKey("user_id")
        val KEY_USER_EMAIL = stringPreferencesKey("user_email")
        val KEY_USER_NAME = stringPreferencesKey("user_name")
        val KEY_IS_METRIC = booleanPreferencesKey("is_metric")
        val KEY_DARK_MODE = booleanPreferencesKey("dark_mode")
        val KEY_LATITUDE = doublePreferencesKey("latitude")
        val KEY_LONGITUDE = doublePreferencesKey("longitude")
    }

    val isLoggedIn: Flow<Boolean> = dataStore.data
        .map { it[KEY_IS_LOGGED_IN] ?: false }

    val userId: Flow<String?> = dataStore.data
        .map { it[KEY_USER_ID] }

    val userEmail: Flow<String?> = dataStore.data
        .map { it[KEY_USER_EMAIL] }

    val userName: Flow<String?> = dataStore.data
        .map { it[KEY_USER_NAME] }

    val userPreferences: Flow<UserPreferences> = dataStore.data
        .map { preferences ->
            UserPreferences(
                isMetric = preferences[KEY_IS_METRIC] ?: true,
                darkMode = preferences[KEY_DARK_MODE] ?: true,
                defaultLocation = if (preferences[KEY_LATITUDE] != null && preferences[KEY_LONGITUDE] != null) {
                    com.example.satalignsolutions.data.model.GeoLocation(
                        latitude = preferences[KEY_LATITUDE] ?: 0.0,
                        longitude = preferences[KEY_LONGITUDE] ?: 0.0
                    )
                } else null
            )
        }

    suspend fun saveUserSession(userId: String, email: String, name: String) {
        dataStore.edit { prefs ->
            prefs[KEY_IS_LOGGED_IN] = true
            prefs[KEY_USER_ID] = userId
            prefs[KEY_USER_EMAIL] = email
            prefs[KEY_USER_NAME] = name
        }
    }

    suspend fun clearUserSession() {
        dataStore.edit { prefs ->
            prefs[KEY_IS_LOGGED_IN] = false
            prefs.remove(KEY_USER_ID)
            prefs.remove(KEY_USER_EMAIL)
            prefs.remove(KEY_USER_NAME)
        }
    }

    suspend fun savePreferences(preferences: UserPreferences) {
        dataStore.edit { prefs ->
            prefs[KEY_IS_METRIC] = preferences.isMetric
            prefs[KEY_DARK_MODE] = preferences.darkMode
            preferences.defaultLocation?.let { location ->
                prefs[KEY_LATITUDE] = location.latitude
                prefs[KEY_LONGITUDE] = location.longitude
            }
        }
    }
}
