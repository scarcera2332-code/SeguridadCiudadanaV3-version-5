package com.seguridadciudadana.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.seguridadciudadana.app.domain.model.IncidentHistory

// Tabla "incident_history": una fila por cada cambio de un reporte.
@Entity(tableName = "incident_history")
data class IncidentHistoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val incidentId: Int,
    val incidentTitle: String,
    val date: Long,
    val action: String,
    val actor: String,
    val detail: String
)

// Conversión entre la tabla (Entity) y el modelo que usa la app
fun IncidentHistoryEntity.toDomain() = IncidentHistory(
    id = id,
    incidentId = incidentId,
    incidentTitle = incidentTitle,
    date = date,
    action = action,
    actor = actor,
    detail = detail
)
