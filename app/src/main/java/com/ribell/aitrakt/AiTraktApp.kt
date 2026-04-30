package com.ribell.aitrakt

import android.app.Application
import androidx.room.Room
import com.google.firebase.FirebaseApp
import com.ribell.aitrakt.data.local.AppDatabase

class AiTraktApp : Application() {

    lateinit var database: AppDatabase
        private set

    override fun onCreate() {
        super.onCreate()
        try {
            FirebaseApp.initializeApp(this)
        } catch (e: Exception) {
            e.printStackTrace()
            // Log that Firebase initialization failed but don't crash the app
        }

        /* 
        if (BuildConfig.DEBUG) {
            deleteDatabase("aitrakt_db")
        }
        */

        database = Room.databaseBuilder(
            this,
            AppDatabase::class.java,
            "aitrakt_db"
        ).fallbackToDestructiveMigration(dropAllTables = true).build()
    }
}
