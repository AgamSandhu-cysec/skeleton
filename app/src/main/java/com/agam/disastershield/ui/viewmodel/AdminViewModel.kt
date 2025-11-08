package com.agam.disastershield.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.agam.disastershield.data.model.Alert
import com.agam.disastershield.data.model.AlertSeverity
import com.agam.disastershield.data.model.Resource
import com.agam.disastershield.data.model.ResourceType
import com.agam.disastershield.data.model.SafeZone
import com.agam.disastershield.data.repository.AlertRepository
import com.agam.disastershield.data.repository.ResourceRepository
import com.agam.disastershield.data.repository.SafeZoneRepository
import com.agam.disastershield.util.ActivityLogger
import com.agam.disastershield.data.model.ActivityType
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import android.content.Context

class AdminViewModel(
    private val alertRepository: AlertRepository,
    private val safeZoneRepository: SafeZoneRepository,
    private val resourceRepository: ResourceRepository,
    private val firestore: FirebaseFirestore,
    private val context: Context? = null
) : ViewModel() {

    private val _safeZones = MutableStateFlow<List<SafeZone>>(emptyList())
    val safeZones: StateFlow<List<SafeZone>> = _safeZones.asStateFlow()

    private val _resources = MutableStateFlow<List<Resource>>(emptyList())
    val resources: StateFlow<List<Resource>> = _resources.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            safeZoneRepository.getAllSafeZones().collect { zoneList ->
                _safeZones.value = zoneList
            }
        }

        viewModelScope.launch {
            resourceRepository.getAllResources().collect { resourceList ->
                _resources.value = resourceList
            }
        }
    }

    fun pushAlert(
        title: String,
        message: String,
        severity: AlertSeverity,
        location: String? = null,
        latitude: Double? = null,
        longitude: Double? = null
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val alert = Alert(
                    id = System.currentTimeMillis().toString(),
                    title = title,
                    message = message,
                    severity = severity,
                    timestamp = System.currentTimeMillis(),
                    location = location,
                    latitude = latitude,
                    longitude = longitude,
                    isRead = false,
                    synced = false
                )

                // Save locally
                alertRepository.insertAlert(alert)

                // Push to Firebase for all users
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

                // Send push notification via FCM
                firestore.collection("fcm_tokens").get().await().documents.forEach { doc ->
                    val token = doc.getString("token")
                    // In a real app, you'd send FCM message here
                }

                // Log admin action
                context?.let {
                    ActivityLogger.logActivity(
                        it,
                        ActivityType.ALERT_PUSHED,
                        "Admin pushed alert: $title",
                        mapOf(
                            "alertId" to alert.id,
                            "severity" to severity.name,
                            "hasLocation" to (location != null)
                        )
                    )
                }
            } catch (e: Exception) {
                // Handle error
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun addSafeZone(safeZone: SafeZone) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                safeZoneRepository.insertSafeZone(safeZone)
                safeZoneRepository.syncWithFirebase()
            } catch (e: Exception) {
                // Handle error
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun updateSafeZone(safeZone: SafeZone) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                safeZoneRepository.updateSafeZone(safeZone)
                safeZoneRepository.syncWithFirebase()
            } catch (e: Exception) {
                // Handle error
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun deleteSafeZone(safeZoneId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                safeZoneRepository.deleteSafeZone(safeZoneId)
            } catch (e: Exception) {
                // Handle error
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun addResource(resource: Resource) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                resourceRepository.insertResource(resource)
                resourceRepository.syncWithFirebase()
            } catch (e: Exception) {
                // Handle error
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun updateResource(resource: Resource) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                resourceRepository.updateResource(resource)
                resourceRepository.syncWithFirebase()
            } catch (e: Exception) {
                // Handle error
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun deleteResource(resourceId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                resourceRepository.deleteResource(resourceId)
            } catch (e: Exception) {
                // Handle error
            } finally {
                _isLoading.value = false
            }
        }
    }
}

