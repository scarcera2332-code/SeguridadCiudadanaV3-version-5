package com.seguridadciudadana.app.data.repository

import com.seguridadciudadana.app.data.local.dao.HistoryDao
import com.seguridadciudadana.app.data.local.dao.IncidentDao
import com.seguridadciudadana.app.data.local.entity.IncidentHistoryEntity
import com.seguridadciudadana.app.data.local.entity.toDomain
import com.seguridadciudadana.app.data.model.toDomain
import com.seguridadciudadana.app.data.model.toEntity
import com.seguridadciudadana.app.domain.model.Incident
import com.seguridadciudadana.app.domain.model.IncidentHistory
import com.seguridadciudadana.app.domain.repository.IncidentRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class IncidentRepositoryImpl(
    private val incidentDao: IncidentDao,
    private val historyDao: HistoryDao
) : IncidentRepository {

    override fun getAllIncidents(): Flow<List<Incident>> {
        return incidentDao.getAllIncidents().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun getIncidentById(id: Int): Incident? {
        return incidentDao.getIncidentById(id)?.toDomain()
    }

    override suspend fun saveIncident(incident: Incident) {
        incidentDao.insertIncident(incident.toEntity())
    }

    override suspend fun updateIncident(incident: Incident) {
        incidentDao.updateIncident(incident.toEntity())
    }

    override suspend fun deleteIncident(incident: Incident) {
        incidentDao.deleteIncident(incident.toEntity())
    }

    override suspend fun deleteAllIncidents() {
        incidentDao.deleteAllIncidents()
    }

    override suspend fun addHistory(incident: Incident, action: String, actor: String, detail: String) {
        historyDao.insert(
            IncidentHistoryEntity(
                incidentId = incident.id,
                incidentTitle = incident.title,
                date = System.currentTimeMillis(),
                action = action,
                actor = actor,
                detail = detail
            )
        )
    }

    override fun getHistory(incidentId: Int): Flow<List<IncidentHistory>> {
        return historyDao.getForIncident(incidentId).map { list -> list.map { it.toDomain() } }
    }

    override fun getAllHistory(): Flow<List<IncidentHistory>> {
        return historyDao.getAll().map { list -> list.map { it.toDomain() } }
    }
}
