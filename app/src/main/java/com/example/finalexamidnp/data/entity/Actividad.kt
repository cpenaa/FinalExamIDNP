package com.example.finalexamidnp.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.example.finalexamidnp.data.converter.DateConverter
import java.time.LocalDate
import java.util.UUID

@Entity(tableName = "activities")
@TypeConverters(DateConverter::class)
data class ActivityEntity(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val description: String,
    val dueDate: LocalDate,
    val reminderDaysBefore: Int = 0,
    val isCompleted: Boolean = false,
    val reminderId: Int? = null
) {
    fun isPending(): Boolean = !isCompleted
    fun isOverdue(): Boolean = !isCompleted && dueDate.isBefore(LocalDate.now())
}