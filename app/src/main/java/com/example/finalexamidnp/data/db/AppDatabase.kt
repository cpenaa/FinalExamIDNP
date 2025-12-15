package com.example.finalexamidnp.data.db

// --- AppDatabase.kt ---
import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.finalexamidnp.data.db.dao.ActivityDao
import com.example.finalexamidnp.data.db.entities.StudentActivity

@Database(entities = [StudentActivity::class], version = 1)
abstract class AppDatabase : RoomDatabase() {
    abstract fun activityDao(): ActivityDao
}