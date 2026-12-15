package com.seguridadciudadana.app.domain.usecase

import com.seguridadciudadana.app.domain.model.Incident
import com.seguridadciudadana.app.domain.repository.IncidentRepository

class SaveIncidentUseCase(
    private val repository: IncidentRepository
) {
    suspend operator fun invoke(incident: Incident) {
        repository.saveIncident(incident)
    }
}