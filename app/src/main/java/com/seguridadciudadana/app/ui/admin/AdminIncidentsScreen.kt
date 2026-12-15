package com.seguridadciudadana.app.ui.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.seguridadciudadana.app.core.constants.AppConstants
import com.seguridadciudadana.app.core.utils.DateUtils
import com.seguridadciudadana.app.domain.model.Incident
import com.seguridadciudadana.app.domain.repository.IncidentRepository
import com.seguridadciudadana.app.ui.components.AppButton
import com.seguridadciudadana.app.ui.panel.StatusBadge
import com.seguridadciudadana.app.ui.theme.EmergencyRed
import com.seguridadciudadana.app.ui.theme.NavyBlue
import com.seguridadciudadana.app.ui.theme.PrimaryBlue
import com.seguridadciudadana.app.ui.theme.PrimaryBlueContainer
import com.seguridadciudadana.app.ui.theme.SurfaceLight
import com.seguridadciudadana.app.ui.theme.WhitePure
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminIncidentsScreen(
    allIncidents: List<Incident>,
    incidentRepository: IncidentRepository?,
    adminEmail: String,
    onBack: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Moderar y Derivar Incidentes",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Regresar",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = "Cada caso se deriva a la entidad competente: la seguridad ciudadana es una " +
                            "acción multisectorial del Estado (Ley 27933, art. 2). Escribe una respuesta para " +
                            "que el ciudadano vea el seguimiento en \"Mi panel\".",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            if (allIncidents.isEmpty()) {
                Text(
                    text = "No hay incidentes registrados para moderar.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                allIncidents.forEach { incident ->
                    ModerationCard(incident, incidentRepository, adminEmail, coroutineScope)
                }
            }
        }
    }
}

// Tarjeta de un incidente con las acciones del administrador
@Composable
private fun ModerationCard(
    incident: Incident,
    incidentRepository: IncidentRepository?,
    adminEmail: String,
    coroutineScope: CoroutineScope
) {
    var note by remember(incident.id) { mutableStateOf(incident.authorityNote) }
    var message by remember(incident.id) { mutableStateOf<String?>(null) }
    var showDeleteConfirmation by remember(incident.id) { mutableStateOf(false) }

    val categoryIcon = when (incident.category) {
        "Robo / Hurto" -> Icons.Default.Warning
        "Vía Pública / Semáforo" -> Icons.Default.LocationOn
        "Tránsito / Accidente" -> Icons.Default.Warning
        "Violencia / Agresión" -> Icons.Default.Warning
        "Sospechoso / Perturbación" -> Icons.Default.Person
        AppConstants.SENSITIVE_CATEGORY -> Icons.Default.Lock
        else -> Icons.Default.Info
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = categoryIcon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )

                    Text(
                        text = incident.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold
                    )
                }

                StatusBadge(status = incident.status)
            }

            Text(
                text = incident.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = "Categoría: ${incident.category} • Ubicación: ${incident.location}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(
                text = "Fecha: ${DateUtils.formatDateTime(incident.date)} • Reportado por: " + incident.reporterEmail.ifBlank { "sin dato" },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (!AppConstants.isPublic(incident.category)) {
                Text(
                    text = "🔒 Caso privado: no visible para la comunidad.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.Bold
                )
            }

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Text(
                    text = "Derivado a: " + incident.assignedEntity.ifBlank { "Sin derivar" },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    fontWeight = FontWeight.Bold
                )
            }

            // 1) Derivar a una entidad
            Text(
                text = "Derivar a la Entidad Competente:",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.SemiBold
            )

            AppConstants.ENTITIES.chunked(2).forEach { rowEntities ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    rowEntities.forEach { entity ->
                        val selected = incident.assignedEntity == entity
                        FilterChip(
                            selected = selected,
                            onClick = {
                                if (incident.assignedEntity != entity) {
                                    coroutineScope.launch {
                                        incidentRepository?.updateIncident(incident.copy(assignedEntity = entity))
                                        // Queda registrado en el historial
                                        incidentRepository?.addHistory(
                                            incident, "DERIVADO", adminEmail, "Derivado a $entity"
                                        )
                                    }
                                }
                            },
                            label = { Text(entity, style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = PrimaryBlue,
                                selectedLabelColor = WhitePure
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // 2) Respuesta para el ciudadano
            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("Respuesta o motivo para el ciudadano", style = MaterialTheme.typography.bodySmall) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            )

            AppButton(
                text = "Guardar respuesta institucional",
                onClick = {
                    if (note.isNotBlank()) {
                        coroutineScope.launch {
                            incidentRepository?.updateIncident(incident.copy(authorityNote = note.trim()))
                            incidentRepository?.addHistory(incident, "RESPUESTA", adminEmail, note.trim())
                        }
                        message = "Respuesta guardada correctamente."
                    } else {
                        message = "Escribe una respuesta antes de guardar."
                    }
                }
            )

            // 3) Cambiar estado
            Text(
                text = "Cambiar Estado del Reporte:",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.SemiBold
            )

            AppConstants.STATUSES.chunked(2).forEach { rowStatuses ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    rowStatuses.forEach { st ->
                        val selected = incident.status.equals(st, ignoreCase = true)
                        FilterChip(
                            selected = selected,
                            onClick = {
                                if (st == AppConstants.STATUS_REJECTED && note.isBlank()) {
                                    message = "Para rechazar, escribe primero el motivo en la respuesta."
                                } else if (st != incident.status) {
                                    coroutineScope.launch {
                                        incidentRepository?.updateIncident(
                                            incident.copy(status = st, authorityNote = note.trim())
                                        )
                                        // Ej.: "PENDIENTE → EN PROCESO"
                                        var detail = "${incident.status} → $st"
                                        if (st == AppConstants.STATUS_REJECTED) detail += ". Motivo: ${note.trim()}"
                                        incidentRepository?.addHistory(incident, "ESTADO", adminEmail, detail)
                                    }
                                    message = null
                                }
                            },
                            label = { Text(st, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = PrimaryBlue,
                                selectedLabelColor = WhitePure
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            message?.let {
                Text(text = it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(4.dp))

            OutlinedButton(
                onClick = {
                    // Eliminar exige un motivo, que queda en el historial (rendición de cuentas)
                    if (note.isBlank()) {
                        message = "Para eliminar, escribe primero el motivo en la respuesta."
                    } else {
                        showDeleteConfirmation = true
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, EmergencyRed)
            ) {
                Text("Eliminar este incidente", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelMedium)
            }
        }
    }

    if (showDeleteConfirmation) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirmation = false },
            title = { Text("Confirmar Eliminación", fontWeight = FontWeight.Bold) },
            text = { Text("¿Deseas eliminar permanentemente el reporte \"${incident.title}\"?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirmation = false
                        coroutineScope.launch {
                            // Antes de borrar se deja constancia en el historial
                            incidentRepository?.addHistory(
                                incident, "ELIMINADO", adminEmail, "Motivo: ${note.trim()}"
                            )
                            incidentRepository?.deleteIncident(incident)
                        }
                    }
                ) {
                    Text("Eliminar", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirmation = false }) {
                    Text("Cancelar")
                }
            },
            shape = RoundedCornerShape(20.dp)
        )
    }
}
