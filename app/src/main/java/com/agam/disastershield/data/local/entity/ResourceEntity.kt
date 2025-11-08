package com.agam.disastershield.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.agam.disastershield.data.model.ResourceType

@Entity(tableName = "resources")
data class ResourceEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val type: ResourceType,
    val quantity: Int,
    val location: String,
    val latitude: Double,
    val longitude: Double,
    val contactNumber: String?,
    val synced: Boolean
)

