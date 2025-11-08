package com.agam.disastershield.util

import android.content.Context
import com.agam.disastershield.data.local.DisasterShieldDatabase
import com.agam.disastershield.data.local.mapper.toEntity
import com.agam.disastershield.data.model.Alert
import com.agam.disastershield.data.model.AlertSeverity
import com.agam.disastershield.data.model.EmergencyContact
import com.agam.disastershield.data.model.SafeZone
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

object SampleDataInitializer {
    fun initializeSampleData(context: Context, database: DisasterShieldDatabase) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                // Check if contacts exist by trying to get one
                val testContact = database.emergencyContactDao().getContactById("contact_1")
                
                if (testContact == null) {
                    // Add sample emergency contacts
                    val sampleContacts = listOf(
                        EmergencyContact(
                            id = "contact_1",
                            name = "Emergency Services",
                            phoneNumber = "911",
                            relationship = "Emergency",
                            isPrimary = true
                        ),
                        EmergencyContact(
                            id = "contact_2",
                            name = "Family Member",
                            phoneNumber = "+1234567890",
                            relationship = "Family",
                            isPrimary = false
                        )
                    )
                    
                    sampleContacts.forEach { contact ->
                        database.emergencyContactDao().insertContact(
                            contact.toEntity()
                        )
                    }
                }

                // Check if safe zones exist
                val testZone = database.safeZoneDao().getSafeZoneById("zone_1")
                
                if (testZone == null) {
                    val sampleZones = listOf(
                        SafeZone(
                            id = "zone_1",
                            name = "Community Center",
                            latitude = 28.6139,
                            longitude = 77.2090,
                            capacity = 500,
                            address = "123 Main Street",
                            contactNumber = "+1234567890"
                        ),
                        SafeZone(
                            id = "zone_2",
                            name = "School Gymnasium",
                            latitude = 28.6140,
                            longitude = 77.2091,
                            capacity = 300,
                            address = "456 Oak Avenue",
                            contactNumber = "+1234567891"
                        )
                    )
                    
                    sampleZones.forEach { zone ->
                        database.safeZoneDao().insertSafeZone(
                            zone.toEntity()
                        )
                    }
                }

                // Check if alerts exist
                val testAlert = database.alertDao().getAlertById("alert_1")
                
                if (testAlert == null) {
                    val sampleAlerts = listOf(
                        Alert(
                            id = "alert_1",
                            title = "Weather Alert",
                            message = "Severe weather conditions expected. Stay indoors.",
                            severity = AlertSeverity.HIGH,
                            timestamp = System.currentTimeMillis() - 3600000, // 1 hour ago
                            location = "City Center",
                            latitude = 28.6139,
                            longitude = 77.2090,
                            isRead = false,
                            synced = true
                        ),
                        Alert(
                            id = "alert_2",
                            title = "Evacuation Notice",
                            message = "Evacuation order for Zone A. Proceed to nearest safe zone.",
                            severity = AlertSeverity.CRITICAL,
                            timestamp = System.currentTimeMillis() - 1800000, // 30 minutes ago
                            location = "Zone A",
                            latitude = 28.6140,
                            longitude = 77.2091,
                            isRead = false,
                            synced = true
                        )
                    )
                    
                    sampleAlerts.forEach { alert ->
                        database.alertDao().insertAlert(
                            alert.toEntity()
                        )
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}

