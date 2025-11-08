package com.agam.disastershield.data.model

data class EmergencyContact(
    val id: String = "",
    val name: String,
    val phoneNumber: String,
    val relationship: String? = null,
    val isPrimary: Boolean = false,
    val synced: Boolean = false
)

