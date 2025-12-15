package com.example.finalexamidnp.data.repository

import com.example.finalexamidnp.data.dao.ActivityDao
import com.example.finalexamidnp.data.datastore.PreferencesManager
import com.example.finalexamidnp.data.entity.ActivityEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.time.LocalDate
import javax.inject.Inject

class ActivityRepository @Inject constructor(
    private val activityDao: ActivityDao,
    private val preferencesManager: PreferencesManager
) {

    fun getPendingActivitiesSortedByDate(): Flow<List<ActivityEntity>> {
        return activityDao.getPendingActivities().combine(preferencesManager.notificationsEnabled) {
                activities, _ -> activities.sortedBy { it.dueDate }
        }
    }

    suspend fun addActivity(activity: ActivityEntity) {
        activityDao.insertActivity(activity)
    }

    suspend fun updateActivity(activity: ActivityEntity): Boolean {
        val existing = activityDao.getActivityById(activity.id)
        return if (existing?.isCompleted == false) {
            activityDao.updateActivity(activity)
            true
        } else {
            false
        }
    }

    suspend fun deleteActivity(id: String): Boolean {
        val deleted = activityDao.deletePendingActivity(id)
        return deleted > 0
    }

    suspend fun getActivity(id: String): ActivityEntity? {
        return activityDao.getActivityById(id)
    }

    suspend fun markAsCompleted(id: String) {
        activityDao.updateCompletionStatus(id, true)
    }

    fun getNotificationsEnabled(): Flow<Boolean> {
        return preferencesManager.notificationsEnabled
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        preferencesManager.setNotificationsEnabled(enabled)
    }
}