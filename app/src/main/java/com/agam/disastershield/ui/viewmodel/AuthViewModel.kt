package com.agam.disastershield.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.agam.disastershield.data.model.User
import com.agam.disastershield.data.model.UserRole
import com.agam.disastershield.util.ActivityLogger
import com.agam.disastershield.data.model.ActivityType
import com.agam.disastershield.util.SecurityHelper
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class AuthViewModel(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) : ViewModel() {

    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    fun login(email: String, password: String, context: android.content.Context, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                // Check for default admin credentials (trim whitespace and case-insensitive)
                val trimmedEmail = email.trim().lowercase()
                val trimmedPassword = password.trim()
                
                if ((trimmedEmail == "admin" || trimmedEmail == "admin@disastershield.com") && trimmedPassword == "admin") {
                    val adminUser = User(
                        id = "admin_default",
                        email = "admin@disastershield.com",
                        name = "Administrator",
                        role = UserRole.ADMIN
                    )
                    _currentUser.value = adminUser
                    SecurityHelper.saveUserSession(context, "admin_default", "admin@disastershield.com", UserRole.ADMIN)
                    
                    // Log admin login
                    ActivityLogger.logActivity(
                        context,
                        ActivityType.ADMIN_LOGIN,
                        "Admin logged in",
                        mapOf("email" to trimmedEmail)
                    )
                    
                    onSuccess()
                    return@launch
                }

                // Regular Firebase authentication
                val result = auth.signInWithEmailAndPassword(email, password).await()
                val userId = result.user?.uid ?: return@launch

                // Fetch user data from Firestore
                val userDoc = firestore.collection("users").document(userId).get().await()
                val userData = userDoc.data

                val user = User(
                    id = userId,
                    email = email,
                    name = userData?.get("name") as? String ?: email,
                    role = UserRole.valueOf(
                        (userData?.get("role") as? String ?: "USER").uppercase()
                    ),
                    phoneNumber = userData?.get("phoneNumber") as? String,
                    profileImageUri = userData?.get("profileImageUri") as? String
                )

                _currentUser.value = user
                SecurityHelper.saveUserSession(context, userId, email, user.role)
                onSuccess()
            } catch (e: Exception) {
                _error.value = e.message ?: "Login failed"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun register(
        email: String,
        password: String,
        name: String,
        context: android.content.Context,
        role: UserRole = UserRole.USER,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                val result = auth.createUserWithEmailAndPassword(email, password).await()
                val userId = result.user?.uid ?: return@launch

                val user = User(
                    id = userId,
                    email = email,
                    name = name,
                    role = role
                )

                // Save user to Firestore
                firestore.collection("users").document(userId).set(
                    mapOf(
                        "email" to email,
                        "name" to name,
                        "role" to role.name
                    )
                ).await()

                _currentUser.value = user
                SecurityHelper.saveUserSession(context, userId, email, role)
                onSuccess()
            } catch (e: Exception) {
                _error.value = e.message ?: "Registration failed"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun logout(context: android.content.Context) {
        auth.signOut()
        _currentUser.value = null
        SecurityHelper.logout(context)
    }

    fun checkAuthStatus() {
        val user = auth.currentUser
        if (user != null) {
            viewModelScope.launch {
                try {
                    val userDoc = firestore.collection("users").document(user.uid).get().await()
                    val userData = userDoc.data

                    _currentUser.value = User(
                        id = user.uid,
                        email = user.email ?: "",
                        name = userData?.get("name") as? String ?: user.email ?: "",
                        role = UserRole.valueOf(
                            (userData?.get("role") as? String ?: "USER").uppercase()
                        ),
                        phoneNumber = userData?.get("phoneNumber") as? String,
                        profileImageUri = userData?.get("profileImageUri") as? String
                    )
                } catch (e: Exception) {
                    // Error handled - user will need to login again
                    _currentUser.value = null
                }
            }
        }
    }
    
    suspend fun updateProfile(name: String, phoneNumber: String?, profileImageUri: android.net.Uri?) {
        _isLoading.value = true
        _error.value = null
        try {
            val userId = auth.currentUser?.uid ?: return
            
            val updateData = mutableMapOf<String, Any>(
                "name" to name
            )
            if (!phoneNumber.isNullOrBlank()) {
                updateData["phoneNumber"] = phoneNumber
            }
            
            // Upload profile image if provided
            if (profileImageUri != null) {
                try {
                    // For now, store image URI in Firestore
                    // In production, upload to Firebase Storage
                    updateData["profileImageUri"] = profileImageUri.toString()
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
            
            firestore.collection("users").document(userId).update(updateData).await()
            
            // Update local state
            val current = _currentUser.value
            if (current != null) {
                _currentUser.value = current.copy(
                    name = name,
                    phoneNumber = phoneNumber,
                    profileImageUri = profileImageUri?.toString()
                )
            }
        } catch (e: Exception) {
            _error.value = e.message ?: "Failed to update profile"
        } finally {
            _isLoading.value = false
        }
    }
}

