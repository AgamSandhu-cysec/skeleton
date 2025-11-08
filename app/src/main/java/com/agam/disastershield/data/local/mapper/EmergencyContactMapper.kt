package com.agam.disastershield.data.local.mapper

import com.agam.disastershield.data.model.EmergencyContact
import com.agam.disastershield.data.local.entity.EmergencyContactEntity

fun EmergencyContactEntity.toEmergencyContact() = EmergencyContact(
    id = id,
    name = name,
    phoneNumber = phoneNumber,
    relationship = relationship,
    isPrimary = isPrimary,
    synced = synced
)

fun EmergencyContact.toEntity() = EmergencyContactEntity(
    id = id,
    name = name,
    phoneNumber = phoneNumber,
    relationship = relationship,
    isPrimary = isPrimary,
    synced = synced
)

