package com.agam.disastershield.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.agam.disastershield.data.model.ReportCategory
import com.agam.disastershield.data.model.ReportStatus

@Entity(tableName = "reports")
data class ReportEntity(
    @PrimaryKey
    val id: String,
    val userId: String,
    val title: String,
    val description: String,
    val category: ReportCategory,
    val condition: String? = null, // Victim's condition
    val needs: String? = null, // What they need
    val location: String?,
    val latitude: Double?,
    val longitude: Double?,
    val timestamp: Long,
    val status: ReportStatus,
    val synced: Boolean,
    val attachments: String // JSON string
)

