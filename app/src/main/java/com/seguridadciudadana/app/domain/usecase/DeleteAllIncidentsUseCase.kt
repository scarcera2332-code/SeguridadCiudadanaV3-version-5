package com.seguridadciudadana.app.domain.usecase

import com.seguridadciudadana.app.domain.repository.IncidentRepository

class DeleteAllIncidentsUseCase(
    private val repository: IncidentRepository
) {
    suspend operator fun invoke() {
        repository.deleteAllIncidents()
    }
}