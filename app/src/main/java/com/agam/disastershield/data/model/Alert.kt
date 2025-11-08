package com.agam.disastershield.data.model

import java.util.Date

data class Alert(
    val id: String = "",
    val title: String,
    val message: String,
    val severity: AlertSeverity,
    val timestamp: Long = System.currentTimeMillis(),
    val location: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val isRead: Boolean = false,
    val synced: Boolean = false
)

enum class AlertSeverity {
    LOW, MEDIUM, HIGH, CRITICAL
}

