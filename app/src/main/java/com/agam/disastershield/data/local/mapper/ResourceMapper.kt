package com.agam.disastershield.data.local.mapper

import com.agam.disastershield.data.model.Resource
import com.agam.disastershield.data.local.entity.ResourceEntity

fun ResourceEntity.toResource() = Resource(
    id = id,
    name = name,
    type = type,
    quantity = quantity,
    location = location,
    latitude = latitude,
    longitude = longitude,
    contactNumber = contactNumber,
    synced = synced
)

fun Resource.toEntity() = ResourceEntity(
    id = id,
    name = name,
    type = type,
    quantity = quantity,
    location = location,
    latitude = latitude,
    longitude = longitude,
    contactNumber = contactNumber,
    synced = synced
)

