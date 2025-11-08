package com.agam.disastershield.data.repository

import com.agam.disastershield.data.local.dao.AlertDao
import com.agam.disastershield.data.local.mapper.toAlert
import com.agam.disastershield.data.local.mapper.toEntity
import com.agam.disastershield.data.model.Alert
import com.agam.disastershield.data.model.AlertSeverity
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class AlertRepository(
    private val alertDao: AlertDao,
    private val firestore: FirebaseFirestore
) {
    fun getAllAlerts(): Flow<List<Alert>> {
        return alertDao.getAllAlerts().map { entities ->
            entities.map { it.toAlert() }
        }
    }

    fun getUnreadAlerts(): Flow<List<Alert>> {
        return alertDao.getUnreadAlerts().map { entities ->
            entities.map { it.toAlert() }
        }
    }

    suspend fun insertAlert(alert: Alert) {
        alertDao.insertAlert(alert.toEntity())
    }

    suspend fun markAsRead(alertId: String) {
        alertDao.markAsRead(alertId)
    }

    suspend fun syncWithFirebase() {
        try {
            // Fetch alerts from Firebase (only if Firebase is configured)
            val alertsSnapshot = firestore.collection("alerts")
                .get()
                .await()

            val alerts = alertsSnapshot.documents.map { doc ->
                val data = doc.data ?: return@map null
                Alert(
                    id = doc.id,
                    title = data["title"] as? String ?: "",
                    message = data["message"] as? String ?: "",
                    severity = AlertSeverity.valueOf(
                        (data["severity"] as? String ?: "MEDIUM").uppercase()
                    ),
                    timestamp = (data["timestamp"] as? Long) ?: System.currentTimeMillis(),
                    location = data["location"] as? String,
                    latitude = (data["latitude"] as? Double),
                    longitude = (data["longitude"] as? Double),
                    isRead = false,
                    synced = true
                )
            }.filterNotNull()

            // Insert into local database
            alertDao.insertAlerts(alerts.map { it.toEntity() })

            // Upload unsynced local alerts
            val unsyncedAlerts = alertDao.getUnsyncedAlerts()
            unsyncedAlerts.forEach { entity ->
                val alert = entity.toAlert()
                firestore.collection("alerts").document(alert.id)
                    .set(mapOf(
                        "title" to alert.title,
                        "message" to alert.message,
                        "severity" to alert.severity.name,
                        "timestamp" to alert.timestamp,
                        "location" to alert.location,
                        "latitude" to alert.latitude,
                        "longitude" to alert.longitude
                    ))
                    .await()
                
                // Mark as synced
                alertDao.updateAlert(entity.copy(synced = true))
            }
        } catch (e: Exception) {
            // Handle offline scenario
        }
    }
}

