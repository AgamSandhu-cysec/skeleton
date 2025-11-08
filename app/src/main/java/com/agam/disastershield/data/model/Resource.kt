package com.agam.disastershield.data.model

data class Resource(
    val id: String = "",
    val name: String,
    val type: ResourceType,
    val quantity: Int,
    val location: String,
    val latitude: Double,
    val longitude: Double,
    val contactNumber: String? = null,
    val synced: Boolean = false
)

enum class ResourceType {
    FOOD, WATER, MEDICAL, SHELTER, TRANSPORTATION, OTHER
}

