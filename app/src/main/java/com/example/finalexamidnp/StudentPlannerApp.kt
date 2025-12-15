package com.example.finalexamidnp

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class StudentPlannerApp : Application() {
    // This class is used by Hilt to initialize dependency injection.
    // The body can remain empty.
}