package com.agam.disastershield.util

import android.content.Context
import android.content.res.Configuration
import android.content.res.Resources
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.*

private val Context.languageDataStore: DataStore<Preferences> by preferencesDataStore(name = "language_preferences")

object LanguageManager {
    private val LANGUAGE_KEY = stringPreferencesKey("app_language")
    
    val supportedLanguages = listOf(
        "en" to "English",
        "hi" to "हिंदी (Hindi)",
        "kn" to "ಕನ್ನಡ (Kannada)",
        "ml" to "മലയാളം (Malayalam)",
        "ta" to "தமிழ் (Tamil)",
        "mr" to "मराठी (Marathi)"
    )

    fun getCurrentLanguage(context: Context): Flow<String> {
        return context.languageDataStore.data.map { preferences ->
            preferences[LANGUAGE_KEY] ?: "en"
        }
    }

    suspend fun setLanguage(context: Context, languageCode: String) {
        // Save language preference
        context.languageDataStore.edit { preferences ->
            preferences[LANGUAGE_KEY] = languageCode
        }
        
        // Update app locale - use a clean approach to prevent glitching
        try {
            val locale = when (languageCode) {
                "hi" -> Locale("hi", "IN")
                "kn" -> Locale("kn", "IN")
                "ml" -> Locale("ml", "IN")
                "ta" -> Locale("ta", "IN")
                "mr" -> Locale("mr", "IN")
                else -> Locale("en", "US")
            }
            
            Locale.setDefault(locale)
            val config = Configuration(context.resources.configuration)
            config.setLocale(locale)
            @Suppress("DEPRECATION")
            context.resources.updateConfiguration(config, context.resources.displayMetrics)
            
            // Recreate activity to apply language change completely
            // This is essential for all string resources to update
            if (context is android.app.Activity) {
                // Use postDelayed to ensure the preference is saved first
                android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                    try {
                        context.recreate()
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }, 100) // Small delay to ensure DataStore write completes
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun getLanguageName(code: String): String {
        return supportedLanguages.find { it.first == code }?.second ?: code
    }
}

