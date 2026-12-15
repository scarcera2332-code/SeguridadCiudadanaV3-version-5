package com.seguridadciudadana.app.ui.incident

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.seguridadciudadana.app.core.constants.AppConstants
import com.seguridadciudadana.app.domain.model.Incident
import com.seguridadciudadana.app.domain.model.DispatchSimulator
import com.seguridadciudadana.app.domain.model.SimulatedDispatch
import com.seguridadciudadana.app.domain.usecase.SaveIncidentUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class IncidentUiState(
    val title: String = "",
    val description: String = "",
    val category: String = AppConstants.CATEGORIES.first(),
    val department: String = "Madre de Dios",
    val city: String = AppConstants.CITIES_MADRE_DE_DIOS.first(),
    val avenue: String = "",
    val latitude: Double? = AppConstants.DEFAULT_MAP_LATITUDE,
    val longitude: Double? = AppConstants.DEFAULT_MAP_LONGITUDE,
    val truthAccepted: Boolean = false,
    val isSaving: Boolean = false,
    val isSaved: Boolean = false,
    val error: String? = null,
    val dispatch: SimulatedDispatch? = null,
    val reporterEmail: String = ""
)

class IncidentViewModel(
    private val saveIncidentUseCase: SaveIncidentUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(IncidentUiState())
    val uiState: StateFlow<IncidentUiState> = _uiState.asStateFlow()

    fun onTruthAcceptedChange(value: Boolean) {
        _uiState.update {
            it.copy(truthAccepted = value, error = null, isSaved = false)
        }
    }

    fun onTitleChange(value: String) {
        _uiState.update {
            it.copy(title = value, error = null, isSaved = false)
        }
    }

    fun onDescriptionChange(value: String) {
        _uiState.update {
            it.copy(description = value, error = null, isSaved = false)
        }
    }

    fun onCategoryChange(value: String) {
        _uiState.update {
            it.copy(category = value, error = null, isSaved = false)
        }
    }

    fun onDepartmentChange(value: String) {
        _uiState.update {
            it.copy(department = value, error = null, isSaved = false)
        }
    }

    fun onCityChange(value: String) {
        _uiState.update {
            it.copy(city = value, error = null, isSaved = false)
        }
    }

    fun onAvenueChange(value: String) {
        _uiState.update {
            it.copy(avenue = value, error = null, isSaved = false)
        }
    }

    fun onCoordinatesSelected(latitude: Double, longitude: Double) {
        _uiState.update {
            it.copy(latitude = latitude, longitude = longitude, error = null, isSaved = false)
        }
    }

    fun resetForm() {
        _uiState.value = IncidentUiState()
    }

    // reporterEmail: correo del usuario que inició sesión
    fun saveIncident(reporterEmail: String) {
        val currentState = _uiState.value
        if (currentState.isSaving || currentState.isSaved) return

        when {
            reporterEmail.isBlank() -> {
                _uiState.update { it.copy(error = "Inicia sesión para registrar el incidente.") }
                return
            }
            currentState.latitude == null || currentState.longitude == null -> {
                _uiState.update { it.copy(error = "Selecciona la ubicación del incidente.") }
                return
            }
            currentState.title.isBlank() -> {
                _uiState.update { it.copy(error = "Ingresa un título para el incidente.") }
                return
            }
            currentState.description.isBlank() -> {
                _uiState.update { it.copy(error = "Ingresa una descripción del incidente.") }
                return
            }
            currentState.avenue.isBlank() -> {
                _uiState.update { it.copy(error = "Ingresa la calle, avenida o referencia de ubicación.") }
                return
            }
            !currentState.truthAccepted -> {
                _uiState.update { it.copy(error = "Debes marcar la casilla de declaración de veracidad para registrar.") }
                return
            }
        }

        if (currentState.isSaving) return

        val fullLocation = listOf(currentState.avenue.trim(), currentState.city.trim(), currentState.department.trim())
            .filter { it.isNotBlank() }
            .joinToString(", ")

        viewModelScope.launch {
            _uiState.update {
                it.copy(isSaving = true, error = null, isSaved = false)
            }

            try {
                val dispatch = DispatchSimulator.simulate(currentState.category,
                    requireNotNull(currentState.latitude), requireNotNull(currentState.longitude))
                val incident = Incident(
                    title = currentState.title.trim(),
                    description = currentState.description.trim(),
                    category = currentState.category.trim(),
                    location = fullLocation,
                    latitude = currentState.latitude,
                    longitude = currentState.longitude,
                    date = System.currentTimeMillis(),
                    reporterEmail = reporterEmail,
                    district = currentState.city,
                    assignedEntity = "SIMULACIÓN: ${dispatch.nearest.entity.name}",
                    authorityNote = dispatch.message
                )

                saveIncidentUseCase(incident)

                _uiState.value = currentState.copy(
                    isSaved = true, isSaving = false, error = null,
                    dispatch = dispatch, reporterEmail = reporterEmail
                )

            } catch (exception: Exception) {
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        error = exception.message
                            ?: "No se pudo guardar el incidente."
                    )
                }
            }
        }
    }
}
