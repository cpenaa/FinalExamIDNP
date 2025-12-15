package com.example.finalexamidnp.data.repository

import com.example.finalexamidnp.data.db.dao.ActivityDao
import com.example.finalexamidnp.data.db.entities.ActivityEntity
import kotlinx.coroutines.flow.Flow

class ActivityRepository(private val activityDao: ActivityDao) {

    fun getPendingActivities(): Flow<List<ActivityEntity>> {
        return activityDao.getPendingActivities()
    }

    suspend fun addActivity(activity: ActivityEntity) {
        activityDao.insertActivity(activity)
    }

    suspend fun updateActivity(activity: ActivityEntity) {
        if (activity.isPending) {
            activityDao.updateActivity(activity)
        }
    }

    suspend fun deleteActivity(activity: ActivityEntity) {
        if (activity.isPending) {
            activityDao.deleteActivity(activity)
        }
    }
}