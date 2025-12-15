package com.example.finalexamidnp.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.finalexamidnp.data.db.entities.ActivityEntity
import com.example.finalexamidnp.ui.viewmodel.ActivityViewModel
import androidx.compose.foundation.text.BasicTextField
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActivityScreen(viewModel: ActivityViewModel) {
    val activities by viewModel.activities.collectAsState(initial = emptyList())

    // Estados locales para los campos de entrada
    var newTitle by remember { mutableStateOf("") }
    var newDescription by remember { mutableStateOf("") }
    var newReminderDays by remember { mutableStateOf("1") }
    var isAdding by remember { mutableStateOf(false) } // Control para visibilidad del formulario

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Activity Reminders") }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { isAdding = !isAdding }) {
                Text(if (isAdding) "-" else "+")
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {
            // Mostrar el formulario de entrada si el FAB está activado
            if (isAdding) {
                ActivityInputForm(
                    title = newTitle,
                    onTitleChange = { newTitle = it },
                    description = newDescription,
                    onDescriptionChange = { newDescription = it },
                    reminderDays = newReminderDays,
                    onReminderDaysChange = { newReminderDays = it },
                    onSave = {
                        if (newTitle.isNotBlank() && newDescription.isNotBlank()) {
                            val reminderDaysInt = newReminderDays.toIntOrNull() ?: 1
                            viewModel.addActivity(
                                ActivityEntity(
                                    title = newTitle,
                                    description = newDescription,
                                    dueDate = Date(),
                                    reminderDaysBefore = reminderDaysInt
                                )
                            )
                            newTitle = ""
                            newDescription = ""
                            newReminderDays = "1"
                            isAdding = false
                        }
                    }
                )
            }

            // Mostrar la lista de actividades
            Box(modifier = Modifier.weight(1f)) {
                if (activities.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No activities to show",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                } else {
                    LazyColumn(modifier = Modifier.fillMaxSize()) {
                        items(activities.size) { index ->
                            val activity = activities[index]
                            ActivityItem(
                                activity = activity,
                                onDelete = { viewModel.deleteActivity(activity) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ActivityInputForm(
    title: String,
    onTitleChange: (String) -> Unit,
    description: String,
    onDescriptionChange: (String) -> Unit,
    reminderDays: String,
    onReminderDaysChange: (String) -> Unit,
    onSave: () -> Unit
) {
    Column(modifier = Modifier.padding(16.dp)) {
        OutlinedTextField(
            value = title,
            onValueChange = onTitleChange,
            label = { Text("Title") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = description,
            onValueChange = onDescriptionChange,
            label = { Text("Description") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = reminderDays,
            onValueChange = onReminderDaysChange,
            label = { Text("Reminder Days (X)") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = onSave, modifier = Modifier.align(Alignment.End)) {
            Text("Save")
        }
    }
}

@Composable
fun ActivityItem(activity: ActivityEntity, onDelete: () -> Unit) {
    Row(
        modifier = Modifier
            .padding(8.dp)
            .fillMaxWidth()
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = activity.title,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = activity.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
        }
        Button(
            onClick = onDelete,
            enabled = activity.isPending
        ) {
            Text("Delete")
        }
    }
}