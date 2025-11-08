package com.agam.disastershield.data.local.dao

import androidx.room.*
import com.agam.disastershield.data.local.entity.SafeZoneEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SafeZoneDao {
    @Query("SELECT * FROM safe_zones")
    fun getAllSafeZones(): Flow<List<SafeZoneEntity>>

    @Query("SELECT * FROM safe_zones WHERE id = :id")
    suspend fun getSafeZoneById(id: String): SafeZoneEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSafeZone(safeZone: SafeZoneEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSafeZones(safeZones: List<SafeZoneEntity>)

    @Update
    suspend fun updateSafeZone(safeZone: SafeZoneEntity)

    @Query("SELECT * FROM safe_zones WHERE synced = 0")
    suspend fun getUnsyncedSafeZones(): List<SafeZoneEntity>

    @Query("DELETE FROM safe_zones WHERE id = :id")
    suspend fun deleteSafeZone(id: String)

    @Query("DELETE FROM safe_zones")
    suspend fun deleteAllSafeZones()
}

