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

import androidx.activity.compose.setContent
import androidx.lifecycle.ViewModelProvider
import androidx.room.Room
import com.example.finalexamidnp.data.repository.ActivityRepository
import com.example.finalexamidnp.ui.screens.ActivityScreen
import com.example.finalexamidnp.ui.viewmodel.ActivityViewModel
import com.example.finalexamidnp.data.db.AppDatabase

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Crear la instancia de la base de datos
        val database = Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            "activities_db"
        ).fallbackToDestructiveMigration().build()

        // Crear el repositorio
        val repository = ActivityRepository(database.activityDao())

        // Crear el ViewModel utilizando ViewModelProvider
        val viewModel = ViewModelProvider(
            this,
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                    return ActivityViewModel(repository) as T
                }
            }
        )[ActivityViewModel::class.java]

        // Establecer el contenido de la actividad
        setContent {
            MaterialTheme {
                // Mostrar la pantalla de actividades
                ActivityScreen(viewModel = viewModel)
            }
        }
    }
}