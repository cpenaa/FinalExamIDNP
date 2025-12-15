package com.example.finalexamidnp.data.dao

import androidx.room.*
import com.example.finalexamidnp.data.entity.ActivityEntity
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

@Dao
interface ActivityDao {

    @Query("SELECT * FROM activities WHERE isCompleted = 0 ORDER BY dueDate ASC")
    fun getPendingActivities(): Flow<List<ActivityEntity>>

    @Query("SELECT * FROM activities")
    fun getAllActivities(): Flow<List<ActivityEntity>>

    @Query("SELECT * FROM activities WHERE id = :id")
    suspend fun getActivityById(id: String): ActivityEntity?

    @Insert
    suspend fun insertActivity(activity: ActivityEntity)

    @Update
    suspend fun updateActivity(activity: ActivityEntity)

    @Delete
    suspend fun deleteActivity(activity: ActivityEntity)

    @Query("DELETE FROM activities WHERE id = :id AND isCompleted = 0")
    suspend fun deletePendingActivity(id: String): Int

    @Query("UPDATE activities SET isCompleted = :completed WHERE id = :id")
    suspend fun updateCompletionStatus(id: String, completed: Boolean)
}