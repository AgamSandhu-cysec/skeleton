package com.agam.disastershield.util

import android.content.Context
import com.agam.disastershield.data.model.ActivityLog
import com.agam.disastershield.data.model.ActivityType
import com.agam.disastershield.data.local.DisasterShieldDatabase
import com.agam.disastershield.data.local.entity.ActivityLogEntity
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import org.json.JSONObject

object ActivityLogger {
    fun logActivity(
        context: Context,
        activityType: ActivityType,
        description: String,
        metadata: Map<String, Any>? = null
    ) {
        val userId = SecurityHelper.getUserId(context) ?: "unknown"
        val log = ActivityLog(
            id = System.currentTimeMillis().toString() + "_" + userId,
            userId = userId,
            activityType = activityType,
            description = description,
            timestamp = System.currentTimeMillis(),
            metadata = metadata,
            synced = false
        )

        // Save to local database
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val app = context.applicationContext as? com.agam.disastershield.DisasterShieldApplication
                app?.database?.activityLogDao()?.insertLog(
                    ActivityLogEntity(
                        id = log.id,
                        userId = log.userId,
                        activityType = log.activityType,
                        description = log.description,
                        timestamp = log.timestamp,
                        metadata = metadata?.let { JSONObject(it).toString() },
                        synced = false
                    )
                )

                // Sync to Firebase
                syncToFirebase(context, log)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private suspend fun syncToFirebase(context: Context, log: ActivityLog) {
        try {
            val firestore = FirebaseFirestore.getInstance()
            firestore.collection("activity_logs").document(log.id).set(
                mapOf(
                    "userId" to log.userId,
                    "activityType" to log.activityType.name,
                    "description" to log.description,
                    "timestamp" to log.timestamp,
                    "metadata" to (log.metadata ?: emptyMap())
                )
            ).await()

            // Mark as synced
            val app = context.applicationContext as? com.agam.disastershield.DisasterShieldApplication
            app?.database?.activityLogDao()?.markAsSynced(log.id)
        } catch (e: Exception) {
            // Handle offline scenario - will sync later
        }
    }
}

