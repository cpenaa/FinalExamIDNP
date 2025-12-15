package com.example.finalexamidnp.data.repository

// --- ActivityRepository.kt ---
import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import com.example.finalexamidnp.data.db.dao.ActivityDao
import com.example.finalexamidnp.data.db.entities.StudentActivity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// Extensión para DataStore
val Context.dataStore by preferencesDataStore(name = "settings")

class ActivityRepository(
    private val dao: ActivityDao,
    private val context: Context
) {
    // DataStore Keys
    private val SHOW_COMPLETED_KEY = booleanPreferencesKey("show_completed")

    // Flujo combinado de actividades desde Room
    val allActivities: Flow<List<StudentActivity>> = dao.getAllActivities()

    // Flujo de preferencia desde DataStore
    val showCompletedFilter: Flow<Boolean> = context.dataStore.data
        .map { preferences -> preferences[SHOW_COMPLETED_KEY] ?: true }

    // Operaciones CRUD
    suspend fun addActivity(activity: StudentActivity) = dao.insertActivity(activity)

    suspend fun updateActivity(activity: StudentActivity) = dao.updateActivity(activity)

    suspend fun deleteActivity(activity: StudentActivity) = dao.deleteActivity(activity)

    // Guardar configuración en DataStore
    suspend fun toggleShowCompleted(show: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[SHOW_COMPLETED_KEY] = show
        }
    }
}