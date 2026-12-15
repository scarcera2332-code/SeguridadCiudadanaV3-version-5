package com.seguridadciudadana.app.ui.panel

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.seguridadciudadana.app.core.constants.AppConstants
import com.seguridadciudadana.app.core.utils.DateUtils
import com.seguridadciudadana.app.domain.model.Incident
import com.seguridadciudadana.app.domain.model.User
import com.seguridadciudadana.app.ui.theme.ElectricBlue
import com.seguridadciudadana.app.ui.theme.ElectricBlueBright
import com.seguridadciudadana.app.ui.theme.ElectricBlueContainer
import com.seguridadciudadana.app.ui.theme.EmergencyRed
import com.seguridadciudadana.app.ui.theme.NavyBlueDark
import com.seguridadciudadana.app.ui.theme.NavyBlueMedium
import com.seguridadciudadana.app.ui.theme.WhitePure
import com.seguridadciudadana.app.ui.components.AppButton

@Composable
fun CitizenPanelScreen(
    currentUser: User,
    allIncidents: List<Incident>,
    onOpenDetail: (Int) -> Unit,
    onNavigateToRegister: () -> Unit
) {
    // Solo los reportes de este usuario
    val myIncidents = allIncidents.filter { it.reporterEmail == currentUser.email }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Card de Bienvenida
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(6.dp, RoundedCornerShape(22.dp)),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = listOf(NavyBlueDark, NavyBlueMedium, ElectricBlue)
                        )
                    )
                    .padding(20.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = WhitePure.copy(alpha = 0.15f),
                            modifier = Modifier.size(38.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = null,
                                    tint = WhitePure,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        Text(
                            text = "Mi Panel Ciudadano",
                            style = MaterialTheme.typography.headlineMedium,
                            color = WhitePure
                        )
                    }

                    Text(
                        text = "Hola, ${currentUser.name}. Aquí puedes verificar el estado de tus reportes.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = WhitePure.copy(alpha = 0.85f)
                    )
                }
            }
        }

        // Resumen en números
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatCard("Mis reportes", "${myIncidents.size}", Modifier.weight(1f))
            StatCard(
                "Pendientes",
                "${myIncidents.count { it.status == AppConstants.STATUS_PENDING }}",
                Modifier.weight(1f)
            )
            StatCard(
                "Atendidos",
                "${myIncidents.count { it.status == AppConstants.STATUS_DONE }}",
                Modifier.weight(1f)
            )
        }

        // Botón para registrar siempre visible
        AppButton(
            text = "Registrar nuevo incidente",
            onClick = onNavigateToRegister,
            modifier = Modifier.fillMaxWidth()
        )

        // Lista de mis reportes con su seguimiento
        SectionCard(title = "Seguimiento de mis reportes") {
            if (myIncidents.isEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Aún no has registrado reportes. Usa el botón superior para emitir una alerta.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            myIncidents.forEachIndexed { index, incident ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onOpenDetail(incident.id) }
                        .padding(vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = incident.title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        StatusBadge(incident.status)
                    }

                    Text(
                        text = "Reportado: ${DateUtils.formatDateTime(incident.date)} • Categoría: ${incident.category}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = "Derivado a: " + incident.assignedEntity.ifBlank { "Aún sin derivar" },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    if (incident.authorityNote.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Row(
                                modifier = Modifier.padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Info,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Respuesta: ${incident.authorityNote}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }

                    if (!AppConstants.isPublic(incident.category)) {
                        Text(
                            text = "🔒 Reporte privado: no se muestra en los mapas comunitarios.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    if (index < myIncidents.size - 1) {
                        HorizontalDivider(
                            modifier = Modifier.padding(top = 8.dp),
                            color = MaterialTheme.colorScheme.outlineVariant
                        )
                    }
                }
            }
        }

        // Derechos sobre tus datos personales
        SectionCard(title = "Tus Datos Personales (Ley 29733)") {
            Text(
                text = "• Guardamos tu nombre, tu correo y los datos del hecho que reportas.\n" +
                    "• Solo se usan para dar seguimiento a tus reportes.\n" +
                    "• Tu nombre y correo no se muestran a otros vecinos; solo los ve la administración.\n" +
                    "• Puedes pedir a la administración corregir o eliminar tus datos.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Participación ciudadana
        SectionCard(title = "Participación en tu Comunidad") {
            Text(
                text = "Puedes integrarte a una Junta Vecinal de Seguridad Ciudadana. " +
                    "Las promueve y capacita la Policía Nacional: acércate a la comisaría de tu sector (Ley 27933, art. 20).",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
