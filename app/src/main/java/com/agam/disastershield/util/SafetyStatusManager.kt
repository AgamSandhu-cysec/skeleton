package com.agam.disastershield.util

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.safetyStatusDataStore: DataStore<Preferences> by preferencesDataStore(name = "safety_status_preferences")

object SafetyStatusManager {
    private val SAFETY_STATUS_KEY = stringPreferencesKey("safety_status")
    private val SAFETY_STATUS_LOCATION_KEY = stringPreferencesKey("safety_status_location")
    private val SAFETY_STATUS_TIMESTAMP_KEY = stringPreferencesKey("safety_status_timestamp")
    
    enum class SafetyStatus(val displayName: String) {
        SAFE("Safe"),
        UNSAFE("In Danger"),
        NEED_HELP("Need Help"),
        EVACUATING("Evacuating")
    }
    
    fun getSafetyStatus(context: Context): Flow<SafetyStatus> {
        return context.safetyStatusDataStore.data.map { preferences ->
            val statusString = preferences[SAFETY_STATUS_KEY] ?: "SAFE"
            try {
                SafetyStatus.valueOf(statusString)
            } catch (e: Exception) {
                SafetyStatus.SAFE
            }
        }
    }
    
    suspend fun setSafetyStatus(context: Context, status: SafetyStatus, location: String? = null) {
        context.safetyStatusDataStore.edit { preferences ->
            preferences[SAFETY_STATUS_KEY] = status.name
            if (location != null) {
                preferences[SAFETY_STATUS_LOCATION_KEY] = location
            }
            preferences[SAFETY_STATUS_TIMESTAMP_KEY] = System.currentTimeMillis().toString()
        }
    }
    
    fun getSafetyStatusLocation(context: Context): Flow<String?> {
        return context.safetyStatusDataStore.data.map { preferences ->
            preferences[SAFETY_STATUS_LOCATION_KEY]
        }
    }
    
    suspend fun getSafetyStatusLocationSync(context: Context): String? {
        return context.safetyStatusDataStore.data.map { preferences ->
            preferences[SAFETY_STATUS_LOCATION_KEY]
        }.first()
    }
}

