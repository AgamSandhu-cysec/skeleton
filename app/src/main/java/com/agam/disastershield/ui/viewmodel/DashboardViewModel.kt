package com.agam.disastershield.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.agam.disastershield.data.model.Alert
import com.agam.disastershield.data.model.EmergencyContact
import com.agam.disastershield.data.model.SafeZone
import com.agam.disastershield.data.repository.AlertRepository
import com.agam.disastershield.data.repository.EmergencyContactRepository
import com.agam.disastershield.data.repository.SafeZoneRepository
import com.agam.disastershield.util.LocationHelper
import com.agam.disastershield.util.SecurityHelper
import com.agam.disastershield.util.SafetyStatusManager
import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class DashboardViewModel(
    private val alertRepository: AlertRepository,
    private val contactRepository: EmergencyContactRepository,
    private val safeZoneRepository: SafeZoneRepository,
    private val context: Context? = null
) : ViewModel() {

    private val _alerts = MutableStateFlow<List<Alert>>(emptyList())
    val alerts: StateFlow<List<Alert>> = _alerts.asStateFlow()

    private val _contacts = MutableStateFlow<List<EmergencyContact>>(emptyList())
    val contacts: StateFlow<List<EmergencyContact>> = _contacts.asStateFlow()

    private val _safeZones = MutableStateFlow<List<SafeZone>>(emptyList())
    val safeZones: StateFlow<List<SafeZone>> = _safeZones.asStateFlow()

    private val _nearestSafeZone = MutableStateFlow<SafeZone?>(null)
    val nearestSafeZone: StateFlow<SafeZone?> = _nearestSafeZone.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    
    private val _safetyStatus = MutableStateFlow<SafetyStatusManager.SafetyStatus?>(null)
    val safetyStatus: StateFlow<SafetyStatusManager.SafetyStatus?> = _safetyStatus.asStateFlow()
    
    private val _safetyStatusLocation = MutableStateFlow<String?>(null)
    val safetyStatusLocation: StateFlow<String?> = _safetyStatusLocation.asStateFlow()

    init {
        loadData()
        loadSafetyStatus()
    }
    
    private fun loadSafetyStatus() {
        context?.let { ctx ->
            viewModelScope.launch {
                SafetyStatusManager.getSafetyStatus(ctx).collect { status ->
                    _safetyStatus.value = status
                }
            }
            viewModelScope.launch {
                SafetyStatusManager.getSafetyStatusLocation(ctx).collect { location ->
                    _safetyStatusLocation.value = location
                }
            }
        }
    }
    
    fun updateSafetyStatus(status: SafetyStatusManager.SafetyStatus, location: String? = null) {
        context?.let { ctx ->
            viewModelScope.launch {
                SafetyStatusManager.setSafetyStatus(ctx, status, location)
            }
        }
    }

    private fun loadData() {
        viewModelScope.launch {
            alertRepository.getAllAlerts().collect { alertList ->
                _alerts.value = alertList
            }
        }

        viewModelScope.launch {
            contactRepository.getAllContacts().collect { contactList ->
                _contacts.value = contactList
            }
        }

        viewModelScope.launch {
            safeZoneRepository.getAllSafeZones().collect { zoneList ->
                _safeZones.value = zoneList
            }
        }
    }

    fun markAlertAsRead(alertId: String) {
        viewModelScope.launch {
            alertRepository.markAsRead(alertId)
        }
    }

    fun findNearestSafeZone(userLat: Double, userLon: Double) {
        val nearest = LocationHelper.findNearestSafeZone(
            userLat,
            userLon,
            _safeZones.value
        )
        _nearestSafeZone.value = nearest
    }

    fun syncData() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                alertRepository.syncWithFirebase()
                safeZoneRepository.syncWithFirebase()
                val userId = getUserId() // This would need to be passed from context
                if (userId != null) {
                    contactRepository.syncWithFirebase(userId)
                }
            } catch (e: Exception) {
                // Handle error
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun addContact(contact: com.agam.disastershield.data.model.EmergencyContact) {
        viewModelScope.launch {
            contactRepository.insertContact(contact)
        }
    }

    fun updateContact(contact: com.agam.disastershield.data.model.EmergencyContact) {
        viewModelScope.launch {
            contactRepository.updateContact(contact)
        }
    }

    fun deleteContact(contactId: String) {
        viewModelScope.launch {
            contactRepository.deleteContact(contactId)
        }
    }

    private fun getUserId(): String? {
        return context?.let { SecurityHelper.getUserId(it) }
    }
}

