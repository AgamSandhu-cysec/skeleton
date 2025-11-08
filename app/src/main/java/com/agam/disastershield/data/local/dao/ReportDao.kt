package com.agam.disastershield.data.local.dao

import androidx.room.*
import com.agam.disastershield.data.local.entity.ReportEntity
import com.agam.disastershield.data.model.ReportCategory
import com.agam.disastershield.data.model.ReportStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface ReportDao {
    @Query("SELECT * FROM reports ORDER BY timestamp DESC")
    fun getAllReports(): Flow<List<ReportEntity>>

    @Query("SELECT * FROM reports WHERE userId = :userId ORDER BY timestamp DESC")
    fun getReportsByUser(userId: String): Flow<List<ReportEntity>>

    @Query("SELECT * FROM reports WHERE category = :category ORDER BY timestamp DESC")
    fun getReportsByCategory(category: ReportCategory): Flow<List<ReportEntity>>

    @Query("SELECT * FROM reports WHERE status = :status ORDER BY timestamp DESC")
    fun getReportsByStatus(status: ReportStatus): Flow<List<ReportEntity>>

    @Query("SELECT * FROM reports WHERE id = :id")
    suspend fun getReportById(id: String): ReportEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReport(report: ReportEntity)

    @Update
    suspend fun updateReport(report: ReportEntity)

    @Query("SELECT * FROM reports WHERE synced = 0")
    suspend fun getUnsyncedReports(): List<ReportEntity>

    @Query("DELETE FROM reports WHERE id = :id")
    suspend fun deleteReport(id: String)
}

