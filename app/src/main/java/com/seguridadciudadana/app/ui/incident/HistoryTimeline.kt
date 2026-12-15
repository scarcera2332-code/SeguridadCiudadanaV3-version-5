package com.seguridadciudadana.app.ui.incident

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.seguridadciudadana.app.core.utils.DateUtils
import com.seguridadciudadana.app.domain.model.Incident
import com.seguridadciudadana.app.domain.model.IncidentHistory
import com.seguridadciudadana.app.ui.theme.EmergencyRed
import com.seguridadciudadana.app.ui.theme.NavyBlue
import com.seguridadciudadana.app.ui.theme.PrimaryBlue
import com.seguridadciudadana.app.ui.theme.StatusInProgress
import com.seguridadciudadana.app.ui.theme.StatusResolved
import com.seguridadciudadana.app.ui.theme.SurfaceLight
import com.seguridadciudadana.app.ui.theme.TextSecondary

// LÍNEA DE TIEMPO DEL REPORTE
// Muestra cada paso: creado, derivado, cambios de estado y respuestas.
// Rendición de cuentas: el ciudadano ve qué se hizo con su reporte y cuándo
// (Ley 27933, art. 3-A lit. p).
//
// showActor = true solo para el administrador: el correo de quien hizo el cambio
// no se muestra al público (Ley 29733, art. 17, confidencialidad).
@Composable
fun HistoryTimeline(
    incident: Incident,
    history: List<IncidentHistory>,
    showActor: Boolean
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = "Historial del reporte",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 6.dp)
            )

            // El primer paso siempre es la creación del reporte
            TimelineItem(
                title = "Reporte creado",
                detail = "Estado inicial: PENDIENTE",
                date = incident.date,
                actor = if (showActor) incident.reporterEmail else "",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                isLast = history.isEmpty()
            )

            // Luego, cada cambio guardado en el historial
            history.forEachIndexed { index, entry ->
                TimelineItem(
                    title = actionTitle(entry.action),
                    detail = entry.detail,
                    date = entry.date,
                    actor = if (showActor) entry.actor else "",
                    color = actionColor(entry.action),
                    isLast = index == history.lastIndex
                )
            }
        }
    }
}

// Un punto de la línea de tiempo: un círculo de color, una línea vertical y el texto
@Composable
private fun TimelineItem(
    title: String,
    detail: String,
    date: Long,
    actor: String,
    color: Color,
    isLast: Boolean
) {
    Row {
        // Columna izquierda: círculo y línea que une con el siguiente paso
        Column(
            modifier = Modifier.width(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .padding(top = 4.dp)
                    .size(12.dp)
                    .background(color, CircleShape)
            )
            if (!isLast) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .height(48.dp)
                        .background(MaterialTheme.colorScheme.outlineVariant)
                )
            }
        }
        Spacer(modifier = Modifier.width(8.dp))
        // Columna derecha: texto del paso
        Column(modifier = Modifier.padding(bottom = 8.dp)) {
            Text(text = title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            Text(text = detail, style = MaterialTheme.typography.bodySmall)
            Text(
                text = DateUtils.formatDateTime(date) + if (actor.isNotBlank()) " • $actor" else "",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

// Texto que se muestra para cada tipo de acción
private fun actionTitle(action: String): String = when (action) {
    "DERIVADO" -> "Derivado a una entidad"
    "ESTADO" -> "Cambio de estado"
    "RESPUESTA" -> "Respuesta de la autoridad"
    "ELIMINADO" -> "Reporte eliminado"
    else -> action
}

// Color del círculo según la acción (usa los colores del tema de la app)
private fun actionColor(action: String): Color = when (action) {
    "DERIVADO" -> PrimaryBlue
    "ESTADO" -> StatusInProgress
    "RESPUESTA" -> StatusResolved
    "ELIMINADO" -> EmergencyRed
    else -> Color.Gray
}
