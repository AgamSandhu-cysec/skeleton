package com.agam.disastershield.util

import android.content.Context
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.IOException

private val Context.chatDataStore: androidx.datastore.core.DataStore<androidx.datastore.preferences.core.Preferences> by preferencesDataStore(name = "chat_preferences")

object ChatService {
    private val API_KEY_PREF = stringPreferencesKey("openrouter_api_key")
    private const val DEFAULT_API_KEY = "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"
    private const val OPENROUTER_API_URL = "https://openrouter.ai/api/v1/chat/completions"
    
    private val client = OkHttpClient.Builder()
        .addInterceptor { chain ->
            val request = chain.request().newBuilder()
                .addHeader("Content-Type", "application/json")
                .build()
            chain.proceed(request)
        }
        .build()
    
    suspend fun getApiKey(context: Context): String {
        val storedKey = context.chatDataStore.data.first()[API_KEY_PREF]
        return storedKey ?: DEFAULT_API_KEY
    }
    
    suspend fun setApiKey(context: Context, apiKey: String) {
        context.chatDataStore.edit { preferences ->
            preferences[API_KEY_PREF] = apiKey
        }
    }
    
    suspend fun sendMessage(
        context: Context,
        message: String,
        conversationHistory: List<ChatMessage> = emptyList(),
        onResponse: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        val apiKey = getApiKey(context)
        
        // Build messages array
        val messages = mutableListOf<Map<String, String>>()
        
        // Add system message for disaster management context
        messages.add(mapOf(
            "role" to "system",
            "content" to "You are a helpful disaster management assistant. Provide clear, concise, and actionable advice for emergency situations. Be empathetic and prioritize safety."
        ))
        
        // Add conversation history
        conversationHistory.forEach { chatMessage ->
            messages.add(mapOf(
                "role" to if (chatMessage.isUser) "user" else "assistant",
                "content" to chatMessage.content
            ))
        }
        
        // Add current message
        messages.add(mapOf(
            "role" to "user",
            "content" to message
        ))
        
        // Build request body
        val requestBody = JSONObject().apply {
            put("model", "openai/gpt-3.5-turbo")
            put("messages", org.json.JSONArray(messages.map { org.json.JSONObject(it) }))
            put("temperature", 0.7)
            put("max_tokens", 500)
        }.toString()
        
        val body = requestBody.toRequestBody("application/json".toMediaType())
        
        val request = Request.Builder()
            .url(OPENROUTER_API_URL)
            .addHeader("Authorization", "Bearer $apiKey")
            .addHeader("HTTP-Referer", "https://disastershield.app")
            .addHeader("X-Title", "Disaster Shield")
            .post(body)
            .build()
        
        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                onError("Network error: ${e.message}")
            }
            
            override fun onResponse(call: Call, response: Response) {
                if (!response.isSuccessful) {
                    val errorBody = response.body?.string() ?: "Unknown error"
                    onError("API error: ${response.code} - $errorBody")
                    return
                }
                
                try {
                    val responseBody = response.body?.string() ?: ""
                    val jsonResponse = JSONObject(responseBody)
                    val choices = jsonResponse.getJSONArray("choices")
                    
                    if (choices.length() > 0) {
                        val message = choices.getJSONObject(0)
                            .getJSONObject("message")
                            .getString("content")
                        onResponse(message)
                    } else {
                        onError("No response from API")
                    }
                } catch (e: Exception) {
                    onError("Failed to parse response: ${e.message}")
                }
            }
        })
    }
}

data class ChatMessage(
    val content: String,
    val isUser: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)

