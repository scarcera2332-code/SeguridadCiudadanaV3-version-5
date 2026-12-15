package com.seguridadciudadana.app.domain.model

data class Incident(
    val id: Int = 0,
    val title: String,
    val description: String,
    val category: String,
    val location: String,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val date: Long,
    val status: String = "PENDIENTE",

    // --- Campos nuevos (mejoras basadas en la Ley 27933) ---

    // Correo de quien reportó. Solo lo ven el propio ciudadano y el administrador.
    val reporterEmail: String = "",

    // Distrito o ciudad, para las estadísticas del dashboard (información para el CODISEC).
    val district: String = "",

    // Entidad a la que el administrador deriva el caso (PNP, Serenazgo, Bomberos, etc.).
    val assignedEntity: String = "",

    // Respuesta o motivo que el administrador escribe para el ciudadano (rendición de cuentas).
    val authorityNote: String = ""
)
