package com.agam.disastershield.data.local.mapper

import com.agam.disastershield.data.model.AffectedZone
import com.agam.disastershield.data.local.entity.AffectedZoneEntity

fun AffectedZoneEntity.toAffectedZone() = AffectedZone(
    id = id,
    name = name,
    description = description,
    latitude = latitude,
    longitude = longitude,
    radius = radius,
    severity = severity,
    timestamp = timestamp,
    isActive = isActive,
    synced = synced
)

fun AffectedZone.toEntity() = AffectedZoneEntity(
    id = id,
    name = name,
    description = description,
    latitude = latitude,
    longitude = longitude,
    radius = radius,
    severity = severity,
    timestamp = timestamp,
    isActive = isActive,
    synced = synced
)

