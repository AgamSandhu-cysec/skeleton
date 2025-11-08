package com.agam.disastershield.data.model

data class SafeZone(
    val id: String = "",
    val name: String,
    val address: String,
    val latitude: Double,
    val longitude: Double,
    val capacity: Int,
    val currentOccupancy: Int = 0,
    val facilities: List<String> = emptyList(),
    val contactNumber: String? = null,
    val synced: Boolean = false
)

