package com.seguridadciudadana.app.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.seguridadciudadana.app.domain.model.Incident
import com.seguridadciudadana.app.domain.usecase.GetIncidentsUseCase
import com.seguridadciudadana.app.domain.usecase.SaveIncidentUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.launch

// Datos de un reporte de ejemplo (solo para la demostración)
private data class DemoReport(
    val title: String,
    val category: String,
    val street: String,
    val latitude: Double,
    val longitude: Double,
    val daysAgo: Int,      // hace cuántos días ocurrió
    val district: String
)

data class HomeUiState(
    val incidents: List<Incident> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null
)

class HomeViewModel(
    private val getIncidentsUseCase: GetIncidentsUseCase,
    private val saveIncidentUseCase: SaveIncidentUseCase? = null
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private var hasSeeded = false

    init {
        loadIncidents()
    }

    private fun loadIncidents() {
        viewModelScope.launch {
            getIncidentsUseCase()
                .onStart {
                    _uiState.value = _uiState.value.copy(
                        isLoading = true,
                        error = null
                    )
                }
                .catch { exception ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = exception.message
                            ?: "No se pudieron cargar los incidentes"
                    )
                }
                .collect { incidents ->
                    if (incidents.isEmpty() && !hasSeeded && saveIncidentUseCase != null) {
                        hasSeeded = true
                        seedInitialIncidents()
                    } else {
                        _uiState.value = HomeUiState(
                            incidents = incidents,
                            isLoading = false,
                            error = null
                        )
                    }
                }
        }
    }

    private suspend fun seedInitialIncidents() {
        saveIncidentUseCase?.let { save ->
            save(
                Incident(
                    title = "Hurto de pertenencias",
                    description = "Arrebato de celular cerca a la Av. León Velarde.",
                    category = "Robo / Hurto",
                    location = "Av. León Velarde N° 250, Puerto Maldonado, Madre de Dios",
                    latitude = -12.5933,
                    longitude = -69.1891,
                    date = System.currentTimeMillis() - 86400000,
                    status = "PENDIENTE",
                    reporterEmail = "ciudadano@gmail.com",
                    district = "Puerto Maldonado (Tambopata)"
                )
            )
            save(
                Incident(
                    title = "Semáforo inoperativo",
                    description = "Falla técnica en el semáforo cruce Av. 26 de Diciembre.",
                    category = "Vía Pública / Semáforo",
                    location = "Av. 26 de Diciembre, Puerto Maldonado, Madre de Dios",
                    latitude = -12.5900,
                    longitude = -69.1850,
                    date = System.currentTimeMillis() - 43200000,
                    status = "EN PROCESO",
                    reporterEmail = "vecina@correo.com",
                    district = "Puerto Maldonado (Tambopata)",
                    assignedEntity = "Municipalidad (vías, alumbrado, semáforos)",
                    authorityNote = "Se comunicó a la municipalidad para la reparación del semáforo."
                )
            )
            save(
                Incident(
                    title = "Accidente vehicular leve",
                    description = "Colisión por alcance entre dos mototaxis.",
                    category = "Tránsito / Accidente",
                    location = "Av. Fitzcarrald, Puerto Maldonado, Madre de Dios",
                    latitude = -12.5960,
                    longitude = -69.1920,
                    date = System.currentTimeMillis() - 3600000,
                    status = "ATENDIDO",
                    reporterEmail = "ciudadano@gmail.com",
                    district = "Puerto Maldonado (Tambopata)",
                    assignedEntity = "Policía Nacional del Perú (PNP)",
                    authorityNote = "La PNP acudió al lugar y levantó el acta del accidente."
                )
            )

            // Más reportes de ejemplo para que el mapa de calor muestre zonas.
            // Son datos ficticios de demostración (no son hechos reales).
            val oneDay = 86400000L
            val now = System.currentTimeMillis()
            val pm = "Puerto Maldonado (Tambopata)"
            val demo = listOf(
                DemoReport("Robo de mochila", "Robo / Hurto", "Jr. Loreto", -12.5940, -69.1880, 3, pm),
                DemoReport("Arrebato de cartera", "Robo / Hurto", "Jr. Puno", -12.5928, -69.1898, 10, pm),
                DemoReport("Persona sospechosa", "Sospechoso / Perturbación", "Jr. Billinghurst", -12.5945, -69.1895, 20, pm),
                DemoReport("Pelea en la vía pública", "Violencia / Agresión", "Av. Dos de Mayo", -12.6010, -69.1975, 5, pm),
                DemoReport("Robo de celular", "Robo / Hurto", "Av. Dos de Mayo", -12.6015, -69.1968, 8, pm),
                DemoReport("Choque de motos", "Tránsito / Accidente", "Carretera Interoceánica, Mazuko", -13.0920, -70.3720, 2, "Inambari (Mazuko)")
            )
            demo.forEach { d ->
                save(
                    Incident(
                        title = d.title,
                        description = "Reporte de ejemplo para la demostración del mapa.",
                        category = d.category,
                        location = "${d.street}, ${d.district}, Madre de Dios",
                        latitude = d.latitude,
                        longitude = d.longitude,
                        date = now - d.daysAgo * oneDay,
                        status = "PENDIENTE",
                        reporterEmail = "vecino@correo.com",
                        district = d.district
                    )
                )
            }
        }
    }
}
