package com.agam.disastershield

import android.app.Application
import androidx.room.Room
import com.agam.disastershield.data.local.DisasterShieldDatabase
import com.google.firebase.FirebaseApp
import com.google.firebase.firestore.FirebaseFirestore

class DisasterShieldApplication : Application() {
    val database: DisasterShieldDatabase by lazy {
        Room.databaseBuilder(
            applicationContext,
            DisasterShieldDatabase::class.java,
            "disaster_shield_database"
        )
            .fallbackToDestructiveMigration() // For development - clears DB on version change
            .build()
    }

    val firestore: FirebaseFirestore by lazy {
        FirebaseFirestore.getInstance()
    }

    override fun onCreate() {
        super.onCreate()
        FirebaseApp.initializeApp(this)
    }
}

