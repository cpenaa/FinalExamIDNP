package com.example.finalexamidnp.ui

// --- HomeScreen.kt ---
import android.content.Intent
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
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.material3.DisplayMode
import android.provider.Settings
import android.net.Uri
import android.app.AlarmManager
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentApp(viewModel: ActivityViewModel) {
    // Estado que viene del ViewModel (Base de datos)
    val state by viewModel.uiState.collectAsState()

    // Estados locales de la UI
    var showDialog by remember { mutableStateOf(false) }
    var activityToEdit by remember { mutableStateOf<StudentActivity?>(null) } // Si es null = Crear, Si tiene datos = Editar

    val context = LocalContext.current

    // Lanzador para pedir permisos de notificación en Android 13+
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            // Permiso concedido
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Agenda Estudiantil") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.primary
                ),
                actions = {
                    // BOTÓN DE FILTRO (DataStore)
                    IconButton(onClick = { viewModel.toggleFilter() }) {
                        Icon(
                            imageVector = if (state.showCompleted) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                            contentDescription = "Filtrar completadas",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = {
                activityToEdit = null // Limpiamos para indicar que es una NUEVA actividad
                showDialog = true
            }) {
                Icon(Icons.Default.Add, contentDescription = "Agregar Actividad")
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {

            // Botón para probar servicio (Opcional, útil para debug)
            Button(
                onClick = {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        val hasPermission = ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.POST_NOTIFICATIONS
                        ) == PackageManager.PERMISSION_GRANTED

                        if (!hasPermission) {
                            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            startReminderService(context)
                        }
                    } else {
                        startReminderService(context)
                    }
                },
                modifier = Modifier.padding(16.dp)
            ) {
                Text("Probar Notificación Manual")
            }

            // Lista de Actividades
            ActivityList(
                activities = state.activities,
                onDelete = { viewModel.attemptDelete(it) },
                onToggleComplete = { viewModel.toggleTaskCompletion(it) },
                onEdit = { activity ->
                    activityToEdit = activity // Cargamos la actividad a editar
                    showDialog = true // Abrimos el diálogo
                }
            )
        }

        // Lógica de visualización del Diálogo
        if (showDialog) {
            ActivityFormDialog(
                activityToEdit = activityToEdit, // Pasamos la actividad (o null)
                onDismiss = { showDialog = false },
                onConfirm = { title, desc, date, reminder ->
                    if (activityToEdit == null) {
                        // CASO CREAR
                        viewModel.addActivity(title, desc, date, reminder)
                    } else {
                        // CASO EDITAR
                        // Creamos una copia actualizada manteniendo el ID original
                        val updatedActivity = activityToEdit!!.copy(
                            title = title,
                            description = desc,
                            dueDate = date,
                            reminderDaysBefore = reminder
                        )
                        viewModel.updateActivityDetails(updatedActivity)
                    }
                    showDialog = false
                }
            )
        }
    }
}

// Función auxiliar
fun startReminderService(context: android.content.Context) {
    val intent = Intent(context, ReminderForegroundService::class.java).apply {
        putExtra(ReminderForegroundService.EXTRA_TITLE, "¡Revisa tus tareas urgentes!")
    }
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
    onToggleComplete: (StudentActivity) -> Unit,
    onEdit: (StudentActivity) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(activities, key = { it.id }) { activity ->
            ActivityItem(activity, onDelete, onToggleComplete, onEdit)
        }
    }
}

@Composable
fun ActivityItem(
    activity: StudentActivity,
    onDelete: (StudentActivity) -> Unit,
    onToggleComplete: (StudentActivity) -> Unit,
    onEdit: (StudentActivity) -> Unit
) {
    val dateFormatter = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())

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
                if (activity.description.isNotEmpty()) {
                    Text(
                        text = activity.description,
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 2
                    )
                }
                // Mostrar aviso configurado
                if (activity.reminderDaysBefore == 0) {
                    Text("Aviso: Mismo día", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                } else {
                    Text("Aviso: ${activity.reminderDaysBefore} días antes", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = activity.isCompleted,
                    onCheckedChange = { onToggleComplete(activity) }
                )

                // Mostrar botones de acción SOLO si está pendiente
                if (!activity.isCompleted) {
                    // Botón Editar
                    IconButton(onClick = { onEdit(activity) }) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Editar",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    // Botón Eliminar
                    IconButton(onClick = { onDelete(activity) }) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Eliminar",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActivityFormDialog(
    activityToEdit: StudentActivity? = null,
    onDismiss: () -> Unit,
    onConfirm: (String, String, Long, Int) -> Unit
) {
    val context = LocalContext.current

    // Si activityToEdit NO es nulo, cargamos sus datos iniciales
    var title by remember { mutableStateOf(activityToEdit?.title ?: "") }
    var description by remember { mutableStateOf(activityToEdit?.description ?: "") }
    var reminderDays by remember { mutableStateOf(activityToEdit?.reminderDaysBefore?.toString() ?: "0") }

    // Fecha inicial (del objeto o actual)
    val initialDate = activityToEdit?.dueDate ?: System.currentTimeMillis()
    val calendar = Calendar.getInstance().apply { timeInMillis = initialDate }

    // Variables temporales para los selectores
    var selectedDateMillis by remember { mutableLongStateOf(initialDate) }
    var selectedHour by remember { mutableIntStateOf(calendar.get(Calendar.HOUR_OF_DAY)) }
    var selectedMinute by remember { mutableIntStateOf(calendar.get(Calendar.MINUTE)) }

    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }

    val displayDateFormatter = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    val displayTimeFormatter = SimpleDateFormat("HH:mm", Locale.getDefault())

    // --- Componentes DatePicker y TimePicker ---
    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = selectedDateMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { selectedDateMillis = it }
                    showDatePicker = false
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("Cancelar") } }
        ) { DatePicker(state = datePickerState) }
    }

    if (showTimePicker) {
        val timePickerState = rememberTimePickerState(initialHour = selectedHour, initialMinute = selectedMinute, is24Hour = true)
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    selectedHour = timePickerState.hour
                    selectedMinute = timePickerState.minute
                    showTimePicker = false
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { showTimePicker = false }) { Text("Cancelar") } },
            text = { TimePicker(state = timePickerState) }
        )
    }

    // --- Formulario Principal ---
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (activityToEdit == null) "Nueva Actividad" else "Editar Actividad") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Título") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Descripción") },
                    modifier = Modifier.fillMaxWidth()
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { showDatePicker = true }, modifier = Modifier.weight(1f)) {
                        Text(displayDateFormatter.format(Date(selectedDateMillis)))
                    }
                    OutlinedButton(onClick = { showTimePicker = true }, modifier = Modifier.weight(1f)) {
                        // Mostramos la hora seleccionada (aunque sea UTC o Local, para visualizar)
                        val cal = Calendar.getInstance().apply {
                            set(Calendar.HOUR_OF_DAY, selectedHour)
                            set(Calendar.MINUTE, selectedMinute)
                        }
                        Text(displayTimeFormatter.format(cal.time))
                    }
                }

                OutlinedTextField(
                    value = reminderDays,
                    onValueChange = { if (it.all { char -> char.isDigit() }) reminderDays = it },
                    label = { Text("Días aviso antes") },
                    modifier = Modifier.fillMaxWidth(),
                    supportingText = { Text("0 = Mismo día. Ejemplo: pon 1 para aviso 24h antes.") }
                )
            }
        },
        confirmButton = {
            Button(onClick = {
                val alarmManager = context.getSystemService(AlarmManager::class.java)

                // Verificación de permiso de Alarmas Exactas (Android 12+)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    if (!alarmManager.canScheduleExactAlarms()) {
                        val intent = Intent(
                            Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                            Uri.parse("package:${context.packageName}")
                        )
                        context.startActivity(intent)
                        return@Button
                    }
                }

                if (title.isNotEmpty()) {
                    // Combinamos fecha y hora correctamente
                    val utcCalendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
                    utcCalendar.timeInMillis = selectedDateMillis

                    val localCalendar = Calendar.getInstance()
                    localCalendar.set(Calendar.YEAR, utcCalendar.get(Calendar.YEAR))
                    localCalendar.set(Calendar.MONTH, utcCalendar.get(Calendar.MONTH))
                    localCalendar.set(Calendar.DAY_OF_MONTH, utcCalendar.get(Calendar.DAY_OF_MONTH))
                    localCalendar.set(Calendar.HOUR_OF_DAY, selectedHour)
                    localCalendar.set(Calendar.MINUTE, selectedMinute)
                    localCalendar.set(Calendar.SECOND, 0)
                    localCalendar.set(Calendar.MILLISECOND, 0)

                    onConfirm(
                        title,
                        description,
                        localCalendar.timeInMillis,
                        reminderDays.toIntOrNull() ?: 0
                    )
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