package com.agam.disastershield.service

import android.app.*
import android.content.Context
import android.content.Intent
import android.location.Location
import android.os.Binder
import android.os.Build
import android.os.IBinder
import android.os.Looper
import androidx.core.app.NotificationCompat
import com.agam.disastershield.MainActivity
import com.agam.disastershield.data.local.DisasterShieldDatabase
import com.agam.disastershield.data.local.entity.LocationUpdateEntity
import com.agam.disastershield.data.model.AlertType
import com.agam.disastershield.util.BatteryHelper
import com.agam.disastershield.util.SecurityHelper
import com.google.android.gms.location.*
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class LocationTrackingService : Service() {
    private val binder = LocalBinder()
    private var fusedLocationClient: FusedLocationProviderClient? = null
    private var locationCallback: LocationCallback? = null
    private var database: DisasterShieldDatabase? = null
    private var firestore: FirebaseFirestore? = null
    private var userId: String? = null

    inner class LocalBinder : Binder() {
        fun getService(): LocationTrackingService = this@LocationTrackingService
    }

    override fun onBind(intent: Intent?): IBinder {
        return binder
    }

    override fun onCreate() {
        super.onCreate()
        val app = applicationContext as? com.agam.disastershield.DisasterShieldApplication
        database = app?.database
        firestore = app?.firestore
        userId = SecurityHelper.getUserId(this)
        
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
        
        createNotificationChannel()
        startForeground(1, createNotification())
        
        startLocationUpdates()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                "location_tracking",
                "Location Tracking",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Tracks your location for disaster management"
            }
            val notificationManager = getSystemService(NotificationManager::class.java)
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun createNotification(): Notification {
        val intent = Intent(this, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            this, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, "location_tracking")
            .setContentTitle("Disaster Shield")
            .setContentText("Location tracking active")
            .setSmallIcon(android.R.drawable.ic_menu_mylocation)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    private fun startLocationUpdates() {
        val locationRequest = LocationRequest.create().apply {
            interval = 120000 // 2 minutes
            fastestInterval = 60000 // 1 minute minimum
            priority = LocationRequest.PRIORITY_HIGH_ACCURACY
        }

        locationCallback = object : LocationCallback() {
            override fun onLocationResult(locationResult: LocationResult) {
                locationResult.lastLocation?.let { location ->
                    handleLocationUpdate(location)
                }
            }
        }

        fusedLocationClient?.requestLocationUpdates(
            locationRequest,
            locationCallback!!,
            Looper.getMainLooper()
        )
    }

    private fun handleLocationUpdate(location: Location) {
        val userId = this.userId ?: return
        val batteryLevel = BatteryHelper.getBatteryLevel(this)
        
        val locationUpdate = LocationUpdateEntity(
            id = System.currentTimeMillis().toString() + "_" + userId,
            userId = userId,
            latitude = location.latitude,
            longitude = location.longitude,
            accuracy = location.accuracy,
            timestamp = System.currentTimeMillis(),
            batteryLevel = batteryLevel,
            alertType = AlertType.PERIODIC_UPDATE,
            synced = false
        )

        // Save to local database
        CoroutineScope(Dispatchers.IO).launch {
            database?.locationUpdateDao()?.insertLocationUpdate(locationUpdate)
            
            // Sync to Firebase
            syncLocationToFirebase(locationUpdate)
        }
    }

    private suspend fun syncLocationToFirebase(locationUpdate: LocationUpdateEntity) {
        try {
            firestore?.collection("location_updates")?.add(
                mapOf(
                    "userId" to locationUpdate.userId,
                    "latitude" to locationUpdate.latitude,
                    "longitude" to locationUpdate.longitude,
                    "accuracy" to locationUpdate.accuracy,
                    "timestamp" to locationUpdate.timestamp,
                    "batteryLevel" to locationUpdate.batteryLevel,
                    "alertType" to locationUpdate.alertType.name
                )
            )?.await()
            
            database?.locationUpdateDao()?.markAsSynced(locationUpdate.id)
        } catch (e: Exception) {
            // Handle offline scenario
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        locationCallback?.let {
            fusedLocationClient?.removeLocationUpdates(it)
        }
    }
}

