package com.example.finalexamidnp.ui.viewmodel

// --- ActivityViewModel.kt ---
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.finalexamidnp.data.db.entities.StudentActivity
import com.example.finalexamidnp.data.repository.ActivityRepository
import com.example.finalexamidnp.utils.AlarmScheduler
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
    private val repository: ActivityRepository,
    private val alarmScheduler: AlarmScheduler
) : ViewModel() {

    // Combinamos la lista de Room con la preferencia de DataStore
    val uiState: StateFlow<HomeUiState> = combine(
        repository.allActivities,
        repository.showCompletedFilter
    ) { activities, showCompleted ->
        // Aplicamos el filtro en memoria para la UI
        val filtered = if (showCompleted) activities else activities.filter { !it.isCompleted }
        // Ordenamos: Primero pendientes (por fecha), luego completadas
        val sorted = filtered.sortedWith(compareBy<StudentActivity> { it.isCompleted }.thenBy { it.dueDate })

        HomeUiState(activities = sorted, showCompleted = showCompleted)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), HomeUiState())

    fun addActivity(title: String, desc: String, date: Long, reminder: Int) {
        viewModelScope.launch {
            val activity = StudentActivity(
                title = title,
                description = desc,
                dueDate = date,
                reminderDaysBefore = reminder,
                isCompleted = false
            )
            // 1. Insertar y obtener ID
            val id = repository.addActivity(activity)

            // 2. Programar Alarma
            val savedActivity = activity.copy(id = id.toInt())
            alarmScheduler.schedule(savedActivity)
        }
    }

    fun updateActivityDetails(activity: StudentActivity) {
        viewModelScope.launch {
            // 1. Actualizar DB
            repository.updateActivity(activity)

            // 2. Gestionar Alarma: Cancelar la antigua
            alarmScheduler.cancel(activity)

            // 3. Si sigue pendiente, programamos la nueva
            if (!activity.isCompleted) {
                alarmScheduler.schedule(activity)
            }
        }
    }

    fun attemptDelete(activity: StudentActivity) {
        if (!activity.isCompleted) {
            viewModelScope.launch {
                repository.deleteActivity(activity)
                alarmScheduler.cancel(activity)
            }
        }
    }

    fun toggleTaskCompletion(activity: StudentActivity) {
        viewModelScope.launch {
            val newStatus = !activity.isCompleted
            val updatedActivity = activity.copy(isCompleted = newStatus)

            repository.updateActivity(updatedActivity)

            // Lógica de alarma al completar
            if (newStatus) {
                alarmScheduler.cancel(updatedActivity) // Si se completa, no molestar
            } else {
                alarmScheduler.schedule(updatedActivity) // Si se reactiva, volver a avisar
            }
        }
    }

    fun toggleFilter() {
        viewModelScope.launch {
            val current = uiState.value.showCompleted
            repository.toggleShowCompleted(!current)
        }
    }
}