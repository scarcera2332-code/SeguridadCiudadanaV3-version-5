package com.seguridadciudadana.app.data.model

import com.seguridadciudadana.app.data.local.entity.IncidentEntity
import com.seguridadciudadana.app.domain.model.Incident

fun IncidentEntity.toDomain(): Incident {
    return Incident(
        id = id,
        title = title,
        description = description,
        category = category,
        location = location,
        latitude = latitude,
        longitude = longitude,
        date = date,
        status = status,
        reporterEmail = reporterEmail,
        district = district,
        assignedEntity = assignedEntity,
        authorityNote = authorityNote
    )
}

fun Incident.toEntity(): IncidentEntity {
    return IncidentEntity(
        id = id,
        title = title,
        description = description,
        category = category,
        location = location,
        latitude = latitude,
        longitude = longitude,
        date = date,
        status = status,
        reporterEmail = reporterEmail,
        district = district,
        assignedEntity = assignedEntity,
        authorityNote = authorityNote
    )
}
