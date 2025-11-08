package com.agam.disastershield.data.local.mapper

import com.agam.disastershield.data.model.SafeZone
import com.agam.disastershield.data.local.entity.SafeZoneEntity
import org.json.JSONArray

fun SafeZoneEntity.toSafeZone() = SafeZone(
    id = id,
    name = name,
    address = address,
    latitude = latitude,
    longitude = longitude,
    capacity = capacity,
    currentOccupancy = currentOccupancy,
    facilities = try {
        JSONArray(facilities).let { arr ->
            (0 until arr.length()).map { arr.getString(it) }
        }
    } catch (e: Exception) {
        emptyList()
    },
    contactNumber = contactNumber,
    synced = synced
)

fun SafeZone.toEntity() = SafeZoneEntity(
    id = id,
    name = name,
    address = address,
    latitude = latitude,
    longitude = longitude,
    capacity = capacity,
    currentOccupancy = currentOccupancy,
    facilities = JSONArray(facilities).toString(),
    contactNumber = contactNumber,
    synced = synced
)

