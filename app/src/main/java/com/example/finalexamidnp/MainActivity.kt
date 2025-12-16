package com.example.finalexamidnp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.runtime.Composable

// MainActivity.kt
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.finalexamidnp.data.db.StudentApplication
import com.example.finalexamidnp.data.repository.ActivityRepository
import com.example.finalexamidnp.ui.StudentApp
import com.example.finalexamidnp.ui.viewmodel.ActivityViewModel
import com.example.finalexamidnp.utils.AlarmScheduler

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 1. Obtener la instancia de la DB desde la Application class
        val app = application as StudentApplication
        val db = app.database

        // 2. Crear el repositorio
        val repository = ActivityRepository(db.activityDao(), applicationContext)

        // 3. Crear el ViewModel usando una Factory manual

        // Instanciar Scheduler
        val scheduler = AlarmScheduler(applicationContext)
        // (Esto evita usar Dagger/Hilt para mantener el ejemplo simple pero correcto)
        val viewModelFactory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                // Pasamos repositorio Y scheduler
                if (modelClass.isAssignableFrom(ActivityViewModel::class.java)) {
                    return ActivityViewModel(repository, scheduler) as T
                }
                throw IllegalArgumentException("Unknown ViewModel class")
            }
        }

        val viewModel = ViewModelProvider(this, viewModelFactory)[ActivityViewModel::class.java]

        // 4. Establecer el contenido Compose
        setContent {
            MaterialTheme {
                // Llamamos a tu pantalla principal definida en HomeScreen.kt
                StudentApp(viewModel = viewModel)
            }
        }
    }
}