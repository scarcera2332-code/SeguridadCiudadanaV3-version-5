package com.seguridadciudadana.app.domain.model

// Un cambio en la vida de un reporte (historial).
// Sirve para la rendición de cuentas: se ve QUÉ cambió, CUÁNDO y QUIÉN lo hizo
// (Ley 27933, art. 3-A lit. p).
data class IncidentHistory(
    val id: Int = 0,
    val incidentId: Int,          // a qué reporte pertenece
    val incidentTitle: String,    // título del reporte (se guarda por si luego lo eliminan)
    val date: Long,               // fecha y hora del cambio
    val action: String,           // DERIVADO, ESTADO, RESPUESTA o ELIMINADO
    val actor: String,            // correo de quien hizo el cambio
    val detail: String            // explicación corta del cambio
)
