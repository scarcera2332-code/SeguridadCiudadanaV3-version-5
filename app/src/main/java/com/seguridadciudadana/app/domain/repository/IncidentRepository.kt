package com.seguridadciudadana.app.domain.repository

import com.seguridadciudadana.app.domain.model.Incident
import com.seguridadciudadana.app.domain.model.IncidentHistory
import kotlinx.coroutines.flow.Flow

interface IncidentRepository {

    fun getAllIncidents(): Flow<List<Incident>>

    suspend fun getIncidentById(id: Int): Incident?

    suspend fun saveIncident(incident: Incident)

    suspend fun updateIncident(incident: Incident)

    suspend fun deleteIncident(incident: Incident)

    suspend fun deleteAllIncidents()

    // --- Historial de cambios (rendición de cuentas) ---

    // Registra un cambio: action = DERIVADO, ESTADO, RESPUESTA o ELIMINADO
    suspend fun addHistory(incident: Incident, action: String, actor: String, detail: String)

    // Historial de un reporte (línea de tiempo)
    fun getHistory(incidentId: Int): Flow<List<IncidentHistory>>

    // Todo el historial (para el administrador)
    fun getAllHistory(): Flow<List<IncidentHistory>>
}
