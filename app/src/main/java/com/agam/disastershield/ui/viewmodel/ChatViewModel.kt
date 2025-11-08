package com.agam.disastershield.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.agam.disastershield.util.ChatService
import com.agam.disastershield.util.ChatMessage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ChatViewModel : ViewModel() {
    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()
    
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    
    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()
    
    fun sendMessage(context: Context, message: String) {
        if (message.isBlank()) return
        
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            
            // Add user message
            val userMessage = ChatMessage(content = message, isUser = true)
            _messages.value = _messages.value + userMessage
            
            // Get conversation history (last 10 messages for context)
            val conversationHistory = _messages.value.takeLast(10)
            
            // Send to API
            ChatService.sendMessage(
                context = context,
                message = message,
                conversationHistory = conversationHistory,
                onResponse = { response ->
                    viewModelScope.launch {
                        val assistantMessage = ChatMessage(content = response, isUser = false)
                        _messages.value = _messages.value + assistantMessage
                        _isLoading.value = false
                    }
                },
                onError = { error ->
                    viewModelScope.launch {
                        _error.value = error
                        _isLoading.value = false
                    }
                }
            )
        }
    }
    
    fun clearMessages() {
        _messages.value = emptyList()
        _error.value = null
    }
    
    fun clearError() {
        _error.value = null
    }
}

