package com.agam.disastershield.util

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import androidx.core.content.ContextCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.tasks.Task
import kotlinx.coroutines.tasks.await
import kotlin.math.*

object LocationHelper {
    fun hasLocationPermission(context: Context): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED
    }

    fun getCurrentLocation(context: Context): Task<Location>? {
        if (!hasLocationPermission(context)) {
            return null
        }
        val fusedLocationClient: FusedLocationProviderClient =
            LocationServices.getFusedLocationProviderClient(context)
        return fusedLocationClient.lastLocation
    }

    fun calculateDistance(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val earthRadius = 6371.0 // km
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2).pow(2) +
                cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
                sin(dLon / 2).pow(2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return earthRadius * c
    }

    fun findNearestSafeZone(
        userLat: Double,
        userLon: Double,
        safeZones: List<com.agam.disastershield.data.model.SafeZone>
    ): com.agam.disastershield.data.model.SafeZone? {
        return safeZones.minByOrNull { zone ->
            calculateDistance(userLat, userLon, zone.latitude, zone.longitude)
        }
    }

    suspend fun sendImmediateLocationUpdate(
        context: Context,
        location: Location,
        alertType: com.agam.disastershield.data.model.AlertType
    ) {
        val userId = SecurityHelper.getUserId(context) ?: return
        val batteryLevel = BatteryHelper.getBatteryLevel(context)
        
        val locationUpdate = com.agam.disastershield.data.local.entity.LocationUpdateEntity(
            id = System.currentTimeMillis().toString() + "_" + userId,
            userId = userId,
            latitude = location.latitude,
            longitude = location.longitude,
            accuracy = location.accuracy,
            timestamp = System.currentTimeMillis(),
            batteryLevel = batteryLevel,
            alertType = alertType,
            synced = false
        )

        // Save to local database
        val app = context.applicationContext as? com.agam.disastershield.DisasterShieldApplication
        app?.database?.locationUpdateDao()?.insertLocationUpdate(locationUpdate)

        // Sync to Firebase immediately
        try {
            val firestore = com.google.firebase.firestore.FirebaseFirestore.getInstance()
            firestore.collection("location_updates").add(
                mapOf(
                    "userId" to userId,
                    "latitude" to location.latitude,
                    "longitude" to location.longitude,
                    "accuracy" to location.accuracy,
                    "timestamp" to System.currentTimeMillis(),
                    "batteryLevel" to batteryLevel,
                    "alertType" to alertType.name
                )
            ).await()
            
            app?.database?.locationUpdateDao()?.markAsSynced(locationUpdate.id)
        } catch (e: Exception) {
            // Handle offline scenario
        }
    }
}

