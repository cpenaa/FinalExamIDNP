package com.example.finalexamidnp.data.db.dao

// --- ActivityDao.kt ---
import androidx.room.*
import com.example.finalexamidnp.data.db.entities.StudentActivity
import kotlinx.coroutines.flow.Flow

@Dao
interface ActivityDao {
    // Ordena por fecha de cumplimiento ascendente
    @Query("SELECT * FROM activities ORDER BY dueDate ASC")
    fun getAllActivities(): Flow<List<StudentActivity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertActivity(activity: StudentActivity): Long

    @Delete
    suspend fun deleteActivity(activity: StudentActivity)

    @Update
    suspend fun updateActivity(activity: StudentActivity)
}