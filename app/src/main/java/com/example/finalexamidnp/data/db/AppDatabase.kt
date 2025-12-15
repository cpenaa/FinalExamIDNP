package com.example.finalexamidnp.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.finalexamidnp.data.db.dao.ActivityDao
import com.example.finalexamidnp.data.db.entities.ActivityEntity

@Database(entities = [ActivityEntity::class], version = 1, exportSchema = false)
@TypeConverters(DateConverter::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun activityDao(): ActivityDao
}