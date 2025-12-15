package com.example.finalexamidnp.data.db

// StudentApplication.kt
import android.app.Application
import androidx.room.Room

class StudentApplication : Application() {
    // Instancia única de la base de datos
    lateinit var database: AppDatabase
        private set

    override fun onCreate() {
        super.onCreate()
        database = Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            "student_db"
        ).build()
    }
}