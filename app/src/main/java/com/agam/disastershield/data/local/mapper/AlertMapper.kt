package com.agam.disastershield.data.local.mapper

import com.agam.disastershield.data.model.Alert
import com.agam.disastershield.data.local.entity.AlertEntity

fun AlertEntity.toAlert() = Alert(
    id = id,
    title = title,
    message = message,
    severity = severity,
    timestamp = timestamp,
    location = location,
    latitude = latitude,
    longitude = longitude,
    isRead = isRead,
    synced = synced
)

fun Alert.toEntity() = AlertEntity(
    id = id,
    title = title,
    message = message,
    severity = severity,
    timestamp = timestamp,
    location = location,
    latitude = latitude,
    longitude = longitude,
    isRead = isRead,
    synced = synced
)

