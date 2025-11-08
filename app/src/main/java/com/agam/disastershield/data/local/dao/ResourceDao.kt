package com.agam.disastershield.data.local.dao

import androidx.room.*
import com.agam.disastershield.data.local.entity.ResourceEntity
import com.agam.disastershield.data.model.ResourceType
import kotlinx.coroutines.flow.Flow

@Dao
interface ResourceDao {
    @Query("SELECT * FROM resources")
    fun getAllResources(): Flow<List<ResourceEntity>>

    @Query("SELECT * FROM resources WHERE type = :type")
    fun getResourcesByType(type: ResourceType): Flow<List<ResourceEntity>>

    @Query("SELECT * FROM resources WHERE id = :id")
    suspend fun getResourceById(id: String): ResourceEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertResource(resource: ResourceEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertResources(resources: List<ResourceEntity>)

    @Update
    suspend fun updateResource(resource: ResourceEntity)

    @Query("SELECT * FROM resources WHERE synced = 0")
    suspend fun getUnsyncedResources(): List<ResourceEntity>

    @Query("DELETE FROM resources WHERE id = :id")
    suspend fun deleteResource(id: String)

    @Query("DELETE FROM resources")
    suspend fun deleteAllResources()
}

