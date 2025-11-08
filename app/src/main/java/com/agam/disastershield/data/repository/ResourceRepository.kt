package com.agam.disastershield.data.repository

import com.agam.disastershield.data.local.dao.ResourceDao
import com.agam.disastershield.data.local.mapper.toResource
import com.agam.disastershield.data.local.mapper.toEntity
import com.agam.disastershield.data.model.Resource
import com.agam.disastershield.data.model.ResourceType
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class ResourceRepository(
    private val resourceDao: ResourceDao,
    private val firestore: FirebaseFirestore
) {
    fun getAllResources(): Flow<List<Resource>> {
        return resourceDao.getAllResources().map { entities ->
            entities.map { it.toResource() }
        }
    }

    fun getResourcesByType(type: ResourceType): Flow<List<Resource>> {
        return resourceDao.getResourcesByType(type).map { entities ->
            entities.map { it.toResource() }
        }
    }

    suspend fun insertResource(resource: Resource) {
        resourceDao.insertResource(resource.toEntity())
    }

    suspend fun updateResource(resource: Resource) {
        resourceDao.updateResource(resource.toEntity())
    }

    suspend fun deleteResource(resourceId: String) {
        resourceDao.deleteResource(resourceId)
    }

    suspend fun syncWithFirebase() {
        try {
            // Fetch resources from Firebase
            val resourcesSnapshot = firestore.collection("resources")
                .get()
                .await()

            val resources = resourcesSnapshot.documents.map { doc ->
                val data = doc.data ?: return@map null
                Resource(
                    id = doc.id,
                    name = data["name"] as? String ?: "",
                    type = ResourceType.valueOf(
                        (data["type"] as? String ?: "OTHER").uppercase()
                    ),
                    quantity = (data["quantity"] as? Long)?.toInt() ?: 0,
                    location = data["location"] as? String ?: "",
                    latitude = (data["latitude"] as? Double) ?: 0.0,
                    longitude = (data["longitude"] as? Double) ?: 0.0,
                    contactNumber = data["contactNumber"] as? String,
                    synced = true
                )
            }.filterNotNull()

            // Insert into local database
            resourceDao.insertResources(resources.map { it.toEntity() })

            // Upload unsynced local resources
            val unsyncedResources = resourceDao.getUnsyncedResources()
            unsyncedResources.forEach { entity ->
                val resource = entity.toResource()
                firestore.collection("resources").document(resource.id)
                    .set(mapOf(
                        "name" to resource.name,
                        "type" to resource.type.name,
                        "quantity" to resource.quantity,
                        "location" to resource.location,
                        "latitude" to resource.latitude,
                        "longitude" to resource.longitude,
                        "contactNumber" to resource.contactNumber
                    ))
                    .await()
                
                // Mark as synced
                resourceDao.updateResource(entity.copy(synced = true))
            }
        } catch (e: Exception) {
            // Handle offline scenario
        }
    }
}

