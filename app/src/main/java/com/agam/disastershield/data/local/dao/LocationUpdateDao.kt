package com.agam.disastershield.data.local.dao

import androidx.room.*
import com.agam.disastershield.data.local.entity.LocationUpdateEntity
import com.agam.disastershield.data.model.AlertType
import kotlinx.coroutines.flow.Flow

@Dao
interface LocationUpdateDao {
    @Query("SELECT * FROM location_updates WHERE userId = :userId ORDER BY timestamp DESC LIMIT 1")
    fun getLatestLocation(userId: String): Flow<LocationUpdateEntity?>

    @Query("SELECT * FROM location_updates WHERE userId = :userId ORDER BY timestamp DESC")
    fun getLocationHistory(userId: String): Flow<List<LocationUpdateEntity>>

    @Query("SELECT * FROM location_updates WHERE alertType = :alertType ORDER BY timestamp DESC")
    fun getLocationsByAlertType(alertType: AlertType): Flow<List<LocationUpdateEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLocationUpdate(location: LocationUpdateEntity)

    @Query("SELECT * FROM location_updates WHERE synced = 0")
    suspend fun getUnsyncedLocations(): List<LocationUpdateEntity>

    @Query("UPDATE location_updates SET synced = 1 WHERE id = :id")
    suspend fun markAsSynced(id: String)

    @Query("DELETE FROM location_updates WHERE timestamp < :beforeTimestamp")
    suspend fun deleteOldLocations(beforeTimestamp: Long)
}

