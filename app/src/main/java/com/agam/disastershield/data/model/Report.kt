package com.agam.disastershield.data.model

import java.util.Date

data class Report(
    val id: String = "",
    val userId: String,
    val title: String,
    val description: String,
    val category: ReportCategory,
    val condition: String? = null, // Victim's condition
    val needs: String? = null, // What they need (medicine, food, etc.)
    val location: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val timestamp: Long = System.currentTimeMillis(),
    val status: ReportStatus = ReportStatus.PENDING,
    val synced: Boolean = false,
    val attachments: List<String> = emptyList()
)

enum class ReportCategory {
    FLOOD, EARTHQUAKE, FIRE, STORM, MEDICAL, ACCIDENT, DISASTER, OTHER
}

enum class ReportStatus {
    PENDING, IN_PROGRESS, RESOLVED, CANCELLED
}

