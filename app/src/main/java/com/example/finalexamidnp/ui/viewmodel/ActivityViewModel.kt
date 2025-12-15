package com.example.finalexamidnp.ui.viewmodel

// --- ActivityViewModel.kt ---
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.finalexamidnp.data.db.entities.StudentActivity
import com.example.finalexamidnp.data.repository.ActivityRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId

// Estado de la UI
data class HomeUiState(
    val activities: List<StudentActivity> = emptyList(),
    val showCompleted: Boolean = true
)

class ActivityViewModel(
    private val repository: ActivityRepository
) : ViewModel() {

    // Combinamos Room y DataStore en un solo estado de UI
    val uiState: StateFlow<HomeUiState> = combine(
        repository.allActivities,
        repository.showCompletedFilter
    ) { activities, showCompleted ->
        val filtered = if (showCompleted) activities else activities.filter { !it.isCompleted }
        HomeUiState(activities = filtered, showCompleted = showCompleted)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), HomeUiState())

    fun addActivity(title: String, desc: String, date: Long, reminder: Int) {
        viewModelScope.launch {
            val newActivity = StudentActivity(
                title = title,
                description = desc,
                dueDate = date,
                reminderDaysBefore = reminder
            )
            repository.addActivity(newActivity)
            // Aquí se podría programar el AlarmManager que dispare el Service
        }
    }

    fun attemptDelete(activity: StudentActivity) {
        // Regla de Negocio: Eliminar únicamente si aún está pendiente
        if (!activity.isCompleted) {
            viewModelScope.launch { repository.deleteActivity(activity) }
        }
    }

    fun attemptUpdate(activity: StudentActivity) {
        // Regla de Negocio: Modificar únicamente si aún está pendiente
        if (!activity.isCompleted) {
            viewModelScope.launch { repository.updateActivity(activity) }
        }
    }

    fun toggleTaskCompletion(activity: StudentActivity) {
        viewModelScope.launch {
            repository.updateActivity(activity.copy(isCompleted = !activity.isCompleted))
        }
    }
}