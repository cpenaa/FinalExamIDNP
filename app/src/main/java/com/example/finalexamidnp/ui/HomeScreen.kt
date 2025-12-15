package com.example.finalexamidnp.ui

// --- HomeScreen.kt ---
import android.content.Intent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.finalexamidnp.data.db.entities.StudentActivity
import com.example.finalexamidnp.ui.viewmodel.ActivityViewModel
import com.example.finalexamidnp.utils.ReminderForegroundService
import java.text.SimpleDateFormat
import java.util.*

// --- HomeScreen.kt Actualizado ---
import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentApp(viewModel: ActivityViewModel) {
    val state by viewModel.uiState.collectAsState()
    var showDialog by remember { mutableStateOf(false) }
    val context = LocalContext.current

    // 1. Preparamos el lanzador para pedir permisos
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            // Si el usuario acepta, iniciamos el servicio
            startReminderService(context)
        } else {
            // Aquí podrías mostrar un SnackBar explicando por qué necesitas el permiso
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Agenda Estudiantil") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.primary
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Agregar Actividad")
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {

            // BOTÓN ACTUALIZADO
            Button(
                onClick = {
                    // 2. Comprobamos la versión de Android
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        // Android 13+: Verificar permiso
                        val hasPermission = ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.POST_NOTIFICATIONS
                        ) == PackageManager.PERMISSION_GRANTED

                        if (hasPermission) {
                            startReminderService(context)
                        } else {
                            // Solicitar permiso
                            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                    } else {
                        // Android 12 o inferior: No requiere permiso en tiempo de ejecución
                        startReminderService(context)
                    }
                },
                modifier = Modifier.padding(16.dp)
            ) {
                Text("Probar Notificación Service")
            }

            ActivityList(
                activities = state.activities,
                onDelete = { viewModel.attemptDelete(it) },
                onToggleComplete = { viewModel.toggleTaskCompletion(it) }
            )
        }

        if (showDialog) {
            AddActivityDialog(
                onDismiss = { showDialog = false },
                onConfirm = { title, desc, date, reminder ->
                    viewModel.addActivity(title, desc, date, reminder)
                    showDialog = false
                }
            )
        }
    }
}

// Función auxiliar para iniciar el servicio
fun startReminderService(context: Context) {
    val intent = Intent(context, ReminderForegroundService::class.java).apply {
        putExtra(ReminderForegroundService.EXTRA_TITLE, "¡Revisa tus tareas urgentes!")
    }
    // Para servicios en primer plano, es obligatorio usar startForegroundService en API 26+
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        context.startForegroundService(intent)
    } else {
        context.startService(intent)
    }
}


@Composable
fun ActivityList(
    activities: List<StudentActivity>,
    onDelete: (StudentActivity) -> Unit,
    onToggleComplete: (StudentActivity) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(activities, key = { it.id }) { activity ->
            ActivityItem(activity, onDelete, onToggleComplete)
        }
    }
}

@Composable
fun ActivityItem(
    activity: StudentActivity,
    onDelete: (StudentActivity) -> Unit,
    onToggleComplete: (StudentActivity) -> Unit
) {
    val dateFormatter = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())

    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (activity.isCompleted) Color.LightGray else MaterialTheme.colorScheme.surfaceVariant
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = activity.title,
                    style = MaterialTheme.typography.titleMedium,
                    textDecoration = if (activity.isCompleted) TextDecoration.LineThrough else null
                )
                Text(
                    text = "Vence: ${dateFormatter.format(Date(activity.dueDate))}",
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    text = activity.description,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 2
                )
            }

            Row {
                Checkbox(
                    checked = activity.isCompleted,
                    onCheckedChange = { onToggleComplete(activity) }
                )
                // Botón eliminar solo si no está completa (según requerimiento de "pendiente")
                // Aunque la regla de negocio está en VM, la UI puede ocultar la opción también.
                if (!activity.isCompleted) {
                    IconButton(onClick = { onDelete(activity) }) {
                        Icon(Icons.Default.Delete, contentDescription = "Eliminar", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}

@Composable
fun AddActivityDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String, Long, Int) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    // Simplificación: Fecha actual + 1 día por defecto
    var dueDate by remember { mutableLongStateOf(System.currentTimeMillis() + 86400000) }
    var reminderDays by remember { mutableStateOf("1") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Nueva Actividad") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Título") })
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Descripción") })
                OutlinedTextField(
                    value = reminderDays,
                    onValueChange = { if (it.all { char -> char.isDigit() }) reminderDays = it },
                    label = { Text("Días aviso antes") }
                )
                Text("Fecha: ${SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date(dueDate))}")
            }
        },
        confirmButton = {
            Button(onClick = {
                if (title.isNotEmpty()) {
                    onConfirm(title, description, dueDate, reminderDays.toIntOrNull() ?: 0)
                }
            }) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}