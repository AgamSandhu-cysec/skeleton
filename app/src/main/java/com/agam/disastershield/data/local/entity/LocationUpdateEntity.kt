package com.agam.disastershield.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.agam.disastershield.data.model.AlertType

@Entity(tableName = "location_updates")
data class LocationUpdateEntity(
    @PrimaryKey
    val id: String,
    val userId: String,
    val latitude: Double,
    val longitude: Double,
    val accuracy: Float,
    val timestamp: Long,
    val batteryLevel: Int?,
    val alertType: AlertType,
    val synced: Boolean
)

