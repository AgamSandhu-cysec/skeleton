package com.agam.disastershield.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.agam.disastershield.data.model.ZoneSeverity

@Entity(tableName = "affected_zones")
data class AffectedZoneEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val description: String,
    val latitude: Double,
    val longitude: Double,
    val radius: Double,
    val severity: ZoneSeverity,
    val timestamp: Long,
    val isActive: Boolean,
    val synced: Boolean
)

