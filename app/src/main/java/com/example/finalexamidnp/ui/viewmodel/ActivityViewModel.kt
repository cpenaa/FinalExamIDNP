package com.example.finalexamidnp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import com.example.finalexamidnp.data.db.entities.ActivityEntity
import com.example.finalexamidnp.data.repository.ActivityRepository

class ActivityViewModel(private val repository: ActivityRepository) : ViewModel() {
    private val _activities = MutableStateFlow<List<ActivityEntity>>(emptyList())
    val activities: StateFlow<List<ActivityEntity>> get() = _activities

    init {
        viewModelScope.launch {
            repository.getPendingActivities().collect { activities ->
                _activities.value = activities
            }
        }
    }

    fun addActivity(activity: ActivityEntity) {
        viewModelScope.launch {
            repository.addActivity(activity)
        }
    }

    fun updateActivity(activity: ActivityEntity) {
        viewModelScope.launch {
            repository.updateActivity(activity)
        }
    }

    fun deleteActivity(activity: ActivityEntity) {
        viewModelScope.launch {
            repository.deleteActivity(activity)
        }
    }
}