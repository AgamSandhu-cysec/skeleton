package com.agam.disastershield.util

import android.content.Context
import android.content.Intent
import com.agam.disastershield.service.LocationTrackingService

object LocationTracker {
    fun startTracking(context: Context) {
        val intent = Intent(context, LocationTrackingService::class.java)
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            context.startForegroundService(intent)
        } else {
            @Suppress("DEPRECATION")
            context.startService(intent)
        }
    }

    fun stopTracking(context: Context) {
        val intent = Intent(context, LocationTrackingService::class.java)
        context.stopService(intent)
    }
}

