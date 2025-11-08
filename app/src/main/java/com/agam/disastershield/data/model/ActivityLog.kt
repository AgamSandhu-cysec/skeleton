package com.agam.disastershield.data.model

data class ActivityLog(
    val id: String = "",
    val userId: String,
    val activityType: ActivityType,
    val description: String,
    val timestamp: Long = System.currentTimeMillis(),
    val metadata: Map<String, Any>? = null,
    val synced: Boolean = false
)

enum class ActivityType {
    SOS_TRIGGERED,
    SOS_CALL_MADE,
    LOCATION_UPDATED,
    ALERT_PUSHED,
    ADMIN_LOGIN,
    ADMIN_ACTION,
    VICTIM_MARKED_SAFE
}

