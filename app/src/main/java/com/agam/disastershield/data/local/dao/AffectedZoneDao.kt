package com.agam.disastershield.data.local.dao

import androidx.room.*
import com.agam.disastershield.data.local.entity.AffectedZoneEntity
import com.agam.disastershield.data.model.ZoneSeverity
import kotlinx.coroutines.flow.Flow

@Dao
interface AffectedZoneDao {
    @Query("SELECT * FROM affected_zones WHERE isActive = 1 ORDER BY timestamp DESC")
    fun getAllActiveZones(): Flow<List<AffectedZoneEntity>>

    @Query("SELECT * FROM affected_zones ORDER BY timestamp DESC")
    fun getAllZones(): Flow<List<AffectedZoneEntity>>

    @Query("SELECT * FROM affected_zones WHERE id = :id")
    suspend fun getZoneById(id: String): AffectedZoneEntity?

    @Query("SELECT * FROM affected_zones WHERE severity = :severity AND isActive = 1")
    fun getZonesBySeverity(severity: ZoneSeverity): Flow<List<AffectedZoneEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertZone(zone: AffectedZoneEntity)

    @Update
    suspend fun updateZone(zone: AffectedZoneEntity)

    @Query("UPDATE affected_zones SET isActive = 0 WHERE id = :id")
    suspend fun deactivateZone(id: String)

    @Query("SELECT * FROM affected_zones WHERE synced = 0")
    suspend fun getUnsyncedZones(): List<AffectedZoneEntity>

    @Query("DELETE FROM affected_zones WHERE id = :id")
    suspend fun deleteZone(id: String)
}

