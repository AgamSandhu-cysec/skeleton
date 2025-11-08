package com.agam.disastershield.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.agam.disastershield.data.local.dao.*
import com.agam.disastershield.data.local.entity.*

@Database(
    entities = [
        AlertEntity::class,
        SafeZoneEntity::class,
        EmergencyContactEntity::class,
        ResourceEntity::class,
        ReportEntity::class,
        LocationUpdateEntity::class,
        ActivityLogEntity::class,
        AffectedZoneEntity::class
    ],
    version = 4,
    exportSchema = false
)
abstract class DisasterShieldDatabase : RoomDatabase() {
    abstract fun alertDao(): AlertDao
    abstract fun safeZoneDao(): SafeZoneDao
    abstract fun emergencyContactDao(): EmergencyContactDao
    abstract fun resourceDao(): ResourceDao
    abstract fun reportDao(): ReportDao
    abstract fun locationUpdateDao(): LocationUpdateDao
    abstract fun activityLogDao(): ActivityLogDao
    abstract fun affectedZoneDao(): AffectedZoneDao
}

