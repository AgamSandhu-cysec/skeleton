package com.agam.disastershield.data.repository

import com.agam.disastershield.data.local.dao.SafeZoneDao
import com.agam.disastershield.data.local.mapper.toSafeZone
import com.agam.disastershield.data.local.mapper.toEntity
import com.agam.disastershield.data.model.SafeZone
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class SafeZoneRepository(
    private val safeZoneDao: SafeZoneDao,
    private val firestore: FirebaseFirestore
) {
    fun getAllSafeZones(): Flow<List<SafeZone>> {
        return safeZoneDao.getAllSafeZones().map { entities ->
            entities.map { it.toSafeZone() }
        }
    }

    suspend fun insertSafeZone(safeZone: SafeZone) {
        safeZoneDao.insertSafeZone(safeZone.toEntity())
    }

    suspend fun updateSafeZone(safeZone: SafeZone) {
        safeZoneDao.updateSafeZone(safeZone.toEntity())
    }

    suspend fun deleteSafeZone(safeZoneId: String) {
        safeZoneDao.deleteSafeZone(safeZoneId)
    }

    suspend fun syncWithFirebase() {
        try {
            // Fetch safe zones from Firebase
            val safeZonesSnapshot = firestore.collection("safe_zones")
                .get()
                .await()

            val safeZones = safeZonesSnapshot.documents.map { doc ->
                val data = doc.data ?: return@map null
                SafeZone(
                    id = doc.id,
                    name = data["name"] as? String ?: "",
                    address = data["address"] as? String ?: "",
                    latitude = (data["latitude"] as? Double) ?: 0.0,
                    longitude = (data["longitude"] as? Double) ?: 0.0,
                    capacity = (data["capacity"] as? Long)?.toInt() ?: 0,
                    currentOccupancy = (data["currentOccupancy"] as? Long)?.toInt() ?: 0,
                    facilities = (data["facilities"] as? List<*>)?.mapNotNull { it as? String } ?: emptyList(),
                    contactNumber = data["contactNumber"] as? String,
                    synced = true
                )
            }.filterNotNull()

            // Insert into local database
            safeZoneDao.insertSafeZones(safeZones.map { it.toEntity() })

            // Upload unsynced local safe zones
            val unsyncedSafeZones = safeZoneDao.getUnsyncedSafeZones()
            unsyncedSafeZones.forEach { entity ->
                val safeZone = entity.toSafeZone()
                firestore.collection("safe_zones").document(safeZone.id)
                    .set(mapOf(
                        "name" to safeZone.name,
                        "address" to safeZone.address,
                        "latitude" to safeZone.latitude,
                        "longitude" to safeZone.longitude,
                        "capacity" to safeZone.capacity,
                        "currentOccupancy" to safeZone.currentOccupancy,
                        "facilities" to safeZone.facilities,
                        "contactNumber" to safeZone.contactNumber
                    ))
                    .await()
                
                // Mark as synced
                safeZoneDao.updateSafeZone(entity.copy(synced = true))
            }
        } catch (e: Exception) {
            // Handle offline scenario
        }
    }
}

