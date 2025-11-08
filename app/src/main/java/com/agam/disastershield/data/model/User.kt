package com.agam.disastershield.data.model

data class User(
    val id: String,
    val email: String,
    val name: String,
    val role: UserRole,
    val phoneNumber: String? = null,
    val profileImageUri: String? = null
)

enum class UserRole {
    USER, ADMIN
}

