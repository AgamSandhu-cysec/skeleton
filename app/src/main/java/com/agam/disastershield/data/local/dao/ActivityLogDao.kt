package com.agam.disastershield.data.local.dao

import androidx.room.*
import com.agam.disastershield.data.local.entity.ActivityLogEntity
import com.agam.disastershield.data.model.ActivityType
import kotlinx.coroutines.flow.Flow

@Dao
interface ActivityLogDao {
    @Query("SELECT * FROM activity_logs ORDER BY timestamp DESC")
    fun getAllLogs(): Flow<List<ActivityLogEntity>>

    @Query("SELECT * FROM activity_logs WHERE userId = :userId ORDER BY timestamp DESC")
    fun getLogsByUser(userId: String): Flow<List<ActivityLogEntity>>

    @Query("SELECT * FROM activity_logs WHERE activityType = :activityType ORDER BY timestamp DESC")
    fun getLogsByType(activityType: ActivityType): Flow<List<ActivityLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: ActivityLogEntity)

    @Query("SELECT * FROM activity_logs WHERE synced = 0")
    suspend fun getUnsyncedLogs(): List<ActivityLogEntity>

    @Query("UPDATE activity_logs SET synced = 1 WHERE id = :id")
    suspend fun markAsSynced(id: String)

    @Query("DELETE FROM activity_logs WHERE timestamp < :beforeTimestamp")
    suspend fun deleteOldLogs(beforeTimestamp: Long)
}

