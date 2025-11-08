package com.agam.disastershield.data.model

data class LocationUpdate(
    val id: String = "",
    val userId: String,
    val latitude: Double,
    val longitude: Double,
    val accuracy: Float,
    val timestamp: Long = System.currentTimeMillis(),
    val batteryLevel: Int? = null,
    val alertType: AlertType = AlertType.NORMAL,
    val synced: Boolean = false
)

enum class AlertType {
    NORMAL, SOS, PERIODIC_UPDATE
}

