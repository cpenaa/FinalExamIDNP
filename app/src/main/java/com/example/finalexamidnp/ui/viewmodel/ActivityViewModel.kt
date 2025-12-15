package com.example.finalexamidnp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.finalexamidnp.data.entity.ActivityEntity
import com.example.finalexamidnp.data.repository.ActivityRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

data class ActivityUiState(
    val activities: List<ActivityEntity> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val showAddDialog: Boolean = false,
    val notificationsEnabled: Boolean = true
)

@HiltViewModel
class ActivityViewModel @Inject constructor(
    private val repository: ActivityRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ActivityUiState())
    val uiState: StateFlow<ActivityUiState> = _uiState.asStateFlow()

    init {
        loadActivities()
        loadNotificationSettings()
    }

    private fun loadActivities() {
        viewModelScope.launch {
            repository.getPendingActivitiesSortedByDate().collect { activities ->
                _uiState.update { it.copy(activities = activities) }
            }
        }
    }

    private fun loadNotificationSettings() {
        viewModelScope.launch {
            repository.getNotificationsEnabled().collect { enabled ->
                _uiState.update { it.copy(notificationsEnabled = enabled) }
            }
        }
    }

    fun addActivity(
        title: String,
        description: String,
        dueDate: LocalDate,
        reminderDaysBefore: Int
    ) {
        viewModelScope.launch {
            val activity = ActivityEntity(
                title = title,
                description = description,
                dueDate = dueDate,
                reminderDaysBefore = reminderDaysBefore
            )
            repository.addActivity(activity)
            // En una implementación completa, aquí se programaría la notificación
            // a través del Foreground Service
        }
    }

    fun updateActivity(activity: ActivityEntity) {
        viewModelScope.launch {
            val success = repository.updateActivity(activity)
            if (!success) {
                _uiState.update { it.copy(error = "No se puede modificar una actividad completada") }
            }
        }
    }

    fun deleteActivity(id: String) {
        viewModelScope.launch {
            val success = repository.deleteActivity(id)
            if (!success) {
                _uiState.update { it.copy(error = "No se puede eliminar una actividad completada") }
            }
        }
    }

    fun showAddDialog(show: Boolean) {
        _uiState.update { it.copy(showAddDialog = show) }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }

    fun toggleNotifications(enabled: Boolean) {
        viewModelScope.launch {
            repository.setNotificationsEnabled(enabled)
        }
    }
}