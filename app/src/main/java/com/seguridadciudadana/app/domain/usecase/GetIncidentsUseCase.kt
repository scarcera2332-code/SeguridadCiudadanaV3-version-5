package com.seguridadciudadana.app.domain.usecase

import com.seguridadciudadana.app.domain.repository.IncidentRepository

class GetIncidentsUseCase(
    private val repository: IncidentRepository
) {
    operator fun invoke() = repository.getAllIncidents()
}