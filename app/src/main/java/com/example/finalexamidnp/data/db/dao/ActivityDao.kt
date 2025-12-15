package com.example.finalexamidnp.data.db.dao

import androidx.room.*
import com.example.finalexamidnp.data.db.entities.ActivityEntity
import kotlinx.coroutines.flow.Flow
import java.util.Date

@Dao
interface ActivityDao {
    @Query("SELECT * FROM activities WHERE isPending = 1 ORDER BY dueDate ASC")
    fun getPendingActivities(): Flow<List<ActivityEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertActivity(activity: ActivityEntity)

    @Update
    suspend fun updateActivity(activity: ActivityEntity)

    @Delete
    suspend fun deleteActivity(activity: ActivityEntity)
}