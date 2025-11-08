package com.agam.disastershield.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.agam.disastershield.data.model.ActivityType

@Entity(tableName = "activity_logs")
data class ActivityLogEntity(
    @PrimaryKey
    val id: String,
    val userId: String,
    val activityType: ActivityType,
    val description: String,
    val timestamp: Long,
    val metadata: String? = null, // JSON string for additional data
    val synced: Boolean = false
)

