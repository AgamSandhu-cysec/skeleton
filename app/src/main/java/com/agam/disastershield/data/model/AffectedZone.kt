package com.agam.disastershield.data.model

data class AffectedZone(
    val id: String,
    val name: String,
    val description: String,
    val latitude: Double,
    val longitude: Double,
    val radius: Double, // in meters
    val severity: ZoneSeverity,
    val timestamp: Long,
    val isActive: Boolean = true,
    val synced: Boolean = false
)

enum class ZoneSeverity {
    LOW,      // Caution advised
    MEDIUM,   // Avoid if possible
    HIGH,     // Strongly avoid
    CRITICAL  // Do not enter
}

