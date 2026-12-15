package com.seguridadciudadana.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "incidents")
data class IncidentEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val description: String,
    val category: String,
    val location: String,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val date: Long,
    val status: String = "PENDIENTE",
    val reporterEmail: String = "",
    val district: String = "",
    val assignedEntity: String = "",
    val authorityNote: String = ""
)
