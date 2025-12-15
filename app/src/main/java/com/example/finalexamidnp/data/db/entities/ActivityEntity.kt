package com.example.finalexamidnp.data.db.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "activities")
data class StudentActivity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String,
    val dueDate: Long, // Timestamp en milisegundos
    val reminderDaysBefore: Int,
    val isCompleted: Boolean = false
)