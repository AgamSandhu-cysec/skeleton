package com.agam.disastershield.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.agam.disastershield.data.model.AlertSeverity

@Entity(tableName = "alerts")
data class AlertEntity(
    @PrimaryKey
    val id: String,
    val title: String,
    val message: String,
    val severity: AlertSeverity,
    val timestamp: Long,
    val location: String?,
    val latitude: Double?,
    val longitude: Double?,
    val isRead: Boolean,
    val synced: Boolean
)

