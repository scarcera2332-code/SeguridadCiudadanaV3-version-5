package com.seguridadciudadana.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.Factory
import androidx.room.Room
import com.seguridadciudadana.app.core.constants.AppConstants
import com.seguridadciudadana.app.data.local.database.AppDatabase
import com.seguridadciudadana.app.data.repository.AuthRepositoryImpl
import com.seguridadciudadana.app.data.repository.IncidentRepositoryImpl
import com.seguridadciudadana.app.domain.usecase.DeleteAllIncidentsUseCase
import com.seguridadciudadana.app.domain.usecase.GetIncidentsUseCase
import com.seguridadciudadana.app.domain.usecase.SaveIncidentUseCase
import com.seguridadciudadana.app.ui.auth.LoginViewModel
import com.seguridadciudadana.app.ui.home.HomeViewModel
import com.seguridadciudadana.app.ui.incident.IncidentViewModel
import com.seguridadciudadana.app.ui.navigation.AppNavigation
import com.seguridadciudadana.app.ui.theme.SeguridadCiudadanaTheme

class MainActivity : ComponentActivity() {

    private lateinit var database: AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Crear la base de datos local con callback de precarga de incidentes de ejemplo
        database = Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            AppConstants.DATABASE_NAME
        )
            .addCallback(AppDatabase.getPrepopulateCallback { database })
            .fallbackToDestructiveMigration(true)
            .build()

        // Crear los repositorios
        val incidentRepository = IncidentRepositoryImpl(
            database.incidentDao(),
            database.historyDao()
        )
        val authRepository = ViewModelProvider(this)[AuthStore::class.java].repository

        // Crear los casos de uso
        val getIncidentsUseCase = GetIncidentsUseCase(incidentRepository)
        val saveIncidentUseCase = SaveIncidentUseCase(incidentRepository)
        val deleteAllIncidentsUseCase = DeleteAllIncidentsUseCase(incidentRepository)

        // Crear la fábrica de ViewModels
        val factory = object : Factory {

            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(
                modelClass: Class<T>
            ): T {

                return when {
                    modelClass.isAssignableFrom(HomeViewModel::class.java) -> {
                        HomeViewModel(getIncidentsUseCase, saveIncidentUseCase) as T
                    }

                    modelClass.isAssignableFrom(IncidentViewModel::class.java) -> {
                        IncidentViewModel(saveIncidentUseCase) as T
                    }

                    modelClass.isAssignableFrom(LoginViewModel::class.java) -> {
                        LoginViewModel(authRepository) as T
                    }

                    else -> {
                        throw IllegalArgumentException(
                            "ViewModel desconocido: ${modelClass.name}"
                        )
                    }
                }
            }
        }

        // Obtener los ViewModels
        val homeViewModel = ViewModelProvider(
            this,
            factory
        )[HomeViewModel::class.java]

        val incidentViewModel = ViewModelProvider(
            this,
            factory
        )[IncidentViewModel::class.java]

        val loginViewModel = ViewModelProvider(
            this,
            factory
        )[LoginViewModel::class.java]

        // Mostrar la aplicación
        setContent {
            SeguridadCiudadanaTheme {
                AppNavigation(
                    homeViewModel = homeViewModel,
                    incidentViewModel = incidentViewModel,
                    loginViewModel = loginViewModel,
                    authRepository = authRepository,
                    incidentRepository = incidentRepository,
                    deleteAllIncidentsUseCase = deleteAllIncidentsUseCase
                )
            }
        }
    }
}

/** Retain the same session repository when Android recreates the activity. */
class AuthStore(application: android.app.Application) : androidx.lifecycle.AndroidViewModel(application) {
    val repository = AuthRepositoryImpl(application)
}
