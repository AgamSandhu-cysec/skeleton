package com.agam.disastershield.util

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.net.Uri
import android.telephony.SmsManager
import androidx.core.content.ContextCompat
import com.agam.disastershield.data.model.ActivityType
import com.agam.disastershield.data.model.EmergencyContact
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

object SOSHelper {
    fun hasSmsPermission(context: Context): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.SEND_SMS
        ) == PackageManager.PERMISSION_GRANTED
    }

    suspend fun sendSOSMessage(
        context: Context,
        contacts: List<EmergencyContact>,
        location: Location?,
        userId: String
    ) {
        val batteryLevel = BatteryHelper.getBatteryLevel(context)
        val locationText = if (location != null) {
            "My location: https://maps.google.com/?q=${location.latitude},${location.longitude}"
        } else {
            "Location unavailable"
        }

        val message = "SOS ALERT! I need immediate help. $locationText"

        // Log SOS trigger
        ActivityLogger.logActivity(
            context,
            ActivityType.SOS_TRIGGERED,
            "SOS alert triggered",
            mapOf(
                "contactsCount" to contacts.size,
                "hasLocation" to (location != null),
                "batteryLevel" to (batteryLevel ?: -1)
            )
        )

        // Call primary contact automatically
        contacts.firstOrNull { it.isPrimary }?.let { primaryContact ->
            callEmergency(context, primaryContact.phoneNumber)
            ActivityLogger.logActivity(
                context,
                ActivityType.SOS_CALL_MADE,
                "Called primary contact: ${primaryContact.name}",
                mapOf("phoneNumber" to primaryContact.phoneNumber)
            )
        }

        // Send SMS to primary contact
        contacts.firstOrNull { it.isPrimary }?.let { primaryContact ->
            if (hasSmsPermission(context)) {
                try {
                    val smsManager: SmsManager = SmsManager.getDefault()
                    smsManager.sendTextMessage(
                        primaryContact.phoneNumber,
                        null,
                        message,
                        null,
                        null
                    )
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }

        // Send to all contacts
        contacts.forEach { contact ->
            if (hasSmsPermission(context)) {
                try {
                    val smsManager: SmsManager = SmsManager.getDefault()
                    smsManager.sendTextMessage(
                        contact.phoneNumber,
                        null,
                        message,
                        null,
                        null
                    )
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }

        // Send location update to Firebase with SOS alert type (if available)
        if (location != null) {
            try {
                val firestore = FirebaseFirestore.getInstance()
                val locationData = mapOf(
                    "userId" to userId,
                    "latitude" to location.latitude,
                    "longitude" to location.longitude,
                    "accuracy" to location.accuracy,
                    "timestamp" to System.currentTimeMillis(),
                    "batteryLevel" to batteryLevel,
                    "alertType" to "SOS"
                )
                
                // Store in location_updates collection
                firestore.collection("location_updates").add(locationData).await()
                
                // Also store in sos_alerts collection
                firestore.collection("sos_alerts").add(
                    mapOf(
                        "userId" to userId,
                        "timestamp" to System.currentTimeMillis(),
                        "latitude" to location.latitude,
                        "longitude" to location.longitude,
                        "accuracy" to location.accuracy,
                        "batteryLevel" to batteryLevel,
                        "message" to message,
                        "status" to "ACTIVE"
                    )
                ).await()
            } catch (e: Exception) {
                // Firebase not configured - continue without error
                // Location is already saved locally via LocationHelper
            }
        }
    }

    fun callEmergency(context: Context, phoneNumber: String) {
        // First try ACTION_CALL (requires CALL_PHONE permission)
        if (ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CALL_PHONE
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            try {
                val callIntent = Intent(Intent.ACTION_CALL).apply {
                    data = Uri.parse("tel:$phoneNumber")
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK
                }
                context.startActivity(callIntent)
            } catch (e: Exception) {
                // Fallback to ACTION_DIAL if CALL fails
                val dialIntent = Intent(Intent.ACTION_DIAL).apply {
                    data = Uri.parse("tel:$phoneNumber")
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK
                }
                context.startActivity(dialIntent)
            }
        } else {
            // Use ACTION_DIAL as fallback (doesn't require permission, opens dialer)
            val dialIntent = Intent(Intent.ACTION_DIAL).apply {
                data = Uri.parse("tel:$phoneNumber")
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            try {
                context.startActivity(dialIntent)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}

