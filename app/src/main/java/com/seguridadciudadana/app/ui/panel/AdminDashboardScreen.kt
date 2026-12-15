package com.seguridadciudadana.app.ui.panel

import android.content.Intent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.seguridadciudadana.app.domain.model.IncidentHistory
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.seguridadciudadana.app.core.constants.AppConstants
import com.seguridadciudadana.app.core.utils.DateUtils
import com.seguridadciudadana.app.domain.model.Incident
import com.seguridadciudadana.app.ui.components.AppButton
import com.seguridadciudadana.app.ui.theme.NavyBlue
import com.seguridadciudadana.app.ui.theme.NavyBlueMedium
import com.seguridadciudadana.app.ui.theme.PrimaryBlue
import com.seguridadciudadana.app.ui.theme.PrimaryBlueContainer
import com.seguridadciudadana.app.ui.theme.StatusInProgress
import com.seguridadciudadana.app.ui.theme.StatusInProgressBg
import com.seguridadciudadana.app.ui.theme.StatusPending
import com.seguridadciudadana.app.ui.theme.StatusPendingBg
import com.seguridadciudadana.app.ui.theme.StatusRejectedText
import com.seguridadciudadana.app.ui.theme.StatusResolved
import com.seguridadciudadana.app.ui.theme.StatusResolvedBg
import com.seguridadciudadana.app.ui.theme.TextSecondary
import com.seguridadciudadana.app.ui.theme.WhitePure

// Opciones del filtro de fecha
private const val PERIOD_ALL = "Todo"
private const val PERIOD_7 = "Últimos 7 días"
private const val PERIOD_30 = "Últimos 30 días"
private const val ALL_DISTRICTS = "Todos los distritos"

// Milisegundos que tiene un día (24 h × 60 min × 60 s × 1000 ms)
private const val ONE_DAY_MS = 24L * 60 * 60 * 1000

@Composable
fun AdminDashboardScreen(
    allIncidents: List<Incident>,
    allHistory: List<IncidentHistory>,
    onOpenDetail: (Int) -> Unit,
    onOpenModeration: () -> Unit,
    onOpenUsers: () -> Unit
) {
    val context = LocalContext.current

    // --- Filtros (lo que el administrador elige arriba) ---
    var period by remember { mutableStateOf(PERIOD_ALL) }
    var district by remember { mutableStateOf(ALL_DISTRICTS) }

    // Fecha mínima según el periodo elegido
    val now = System.currentTimeMillis()
    val minDate = when (period) {
        PERIOD_7 -> now - 7 * ONE_DAY_MS
        PERIOD_30 -> now - 30 * ONE_DAY_MS
        else -> 0L
    }

    // Incidentes que cumplen los dos filtros.
    // Todo lo de abajo (números, gráficos y mapa) usa esta lista.
    val incidents = allIncidents.filter { incident ->
        incident.date >= minDate &&
            (district == ALL_DISTRICTS || incident.district == district)
    }

    val total = incidents.size

    // Conteos reales por estado
    val pending = incidents.count { it.status == AppConstants.STATUS_PENDING }
    val inProgress = incidents.count { it.status == AppConstants.STATUS_IN_PROGRESS }
    val done = incidents.count { it.status == AppConstants.STATUS_DONE }
    val rejected = incidents.count { it.status == AppConstants.STATUS_REJECTED }

    // Conteos por categoría y por distrito
    val byCategory = incidents.groupBy { it.category }
    val byDistrict = incidents.groupBy { it.district.ifBlank { "Sin distrito" } }

    // Los 3 pendientes más antiguos
    val oldestPending = incidents
        .filter { it.status == AppConstants.STATUS_PENDING }
        .sortedBy { it.date }
        .take(3)

    // Reportes eliminados (quedan en el historial aunque el reporte ya no exista)
    val deleted = allHistory.filter { it.action == "ELIMINADO" }.take(5)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Executive Header Card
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
                            colors = listOf(NavyBlue, NavyBlueMedium, PrimaryBlue)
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
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = null,
                                    tint = WhitePure,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        Column {
                            Text(
                                text = "Dashboard Institucional",
                                style = MaterialTheme.typography.headlineMedium,
                                color = WhitePure,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Comité Distrital de Seguridad (CODISEC)",
                                style = MaterialTheme.typography.bodySmall,
                                color = WhitePure.copy(alpha = 0.7f)
                            )
                        }
                    }

                    Text(
                        text = "Resumen de reportes ciudadanos para la toma de decisiones y gestión de la seguridad.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = WhitePure.copy(alpha = 0.85f)
                    )
                }
            }
        }

        // --- Filtros por periodo y distrito ---
        SectionCard(title = "Filtros") {
            Text("Periodo:", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(PERIOD_ALL, PERIOD_7, PERIOD_30).forEach { option ->
                    FilterChip(
                        selected = period == option,
                        onClick = { period = option },
                        label = { Text(option) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = PrimaryBlue,
                            selectedLabelColor = WhitePure
                        )
                    )
                }
            }
            Text("Distrito:", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                (listOf(ALL_DISTRICTS) + AppConstants.CITIES_MADRE_DE_DIOS).forEach { option ->
                    FilterChip(
                        selected = district == option,
                        onClick = { district = option },
                        label = { Text(option) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = PrimaryBlue,
                            selectedLabelColor = WhitePure
                        )
                    )
                }
            }
        }

        // Indicadores Estadísticos Principales
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ColoredDashboardStatCard("Total", "$total", PrimaryBlueContainer, PrimaryBlue, Modifier.weight(1f))
            ColoredDashboardStatCard("Pendientes", "$pending", StatusPendingBg, StatusPending, Modifier.weight(1f))
            ColoredDashboardStatCard("En Proceso", "$inProgress", StatusInProgressBg, StatusInProgress, Modifier.weight(1f))
            ColoredDashboardStatCard("Atendidos", "$done", StatusResolvedBg, StatusResolved, Modifier.weight(1f))
        }

        // Gráfico Circular de Distribución de Estados (Real Data Canvas)
        SectionCard(title = "Distribución Visual por Estado") {
            if (total == 0) {
                Text(
                    text = "Sin datos de incidentes registrados para visualizar.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    // Canvas Gráfico Anular
                    StatusDonutChart(
                        pending = pending,
                        inProgress = inProgress,
                        done = done,
                        rejected = rejected,
                        total = total,
                        modifier = Modifier.size(110.dp)
                    )

                    // Leyenda del Gráfico
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        ChartLegendItem("Pendientes ($pending)", StatusPending)
                        ChartLegendItem("En Proceso ($inProgress)", StatusInProgress)
                        ChartLegendItem("Atendidos ($done)", StatusResolved)
                        ChartLegendItem("Rechazados ($rejected)", StatusRejectedText)
                    }
                }
            }
        }

        // Mapa del delito (puntos o mapa de calor) con los incidentes filtrados
        CrimeMapCard(incidents = incidents)

        SectionCard(title = "Desglose por Estado") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                BarRow(AppConstants.STATUS_PENDING, pending, total)
                BarRow(AppConstants.STATUS_IN_PROGRESS, inProgress, total)
                BarRow(AppConstants.STATUS_DONE, done, total)
                BarRow(AppConstants.STATUS_REJECTED, rejected, total)
            }
        }

        SectionCard(title = "Desglose por Categoría") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                byCategory.forEach { (category, list) ->
                    BarRow(category, list.size, total)
                }
            }
        }

        SectionCard(title = "Desglose por Distrito") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                byDistrict.forEach { (district, list) ->
                    BarRow(district, list.size, total)
                }
            }
        }

        SectionCard(title = "Pendientes Prioritarios con Más Tiempo") {
            if (oldestPending.isEmpty()) {
                Text(
                    "No hay reportes pendientes de atención.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    oldestPending.forEach { incident ->
                        // Al tocar, abre el detalle con su historial
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = StatusPendingBg,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenDetail(incident.id) }
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Info,
                                    contentDescription = null,
                                    tint = StatusPending,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "• ${incident.title} — desde ${DateUtils.formatDateTime(incident.date)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = StatusPending,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }
        }

        // Rendición de cuentas: los reportes borrados no desaparecen sin rastro
        SectionCard(title = "Reportes eliminados recientemente") {
            if (deleted.isEmpty()) {
                Text(
                    "No se ha eliminado ningún reporte.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            deleted.forEach { entry ->
                Text(
                    text = "• ${entry.incidentTitle} — ${DateUtils.formatDateTime(entry.date)}\n" +
                        "  Por: ${entry.actor}. ${entry.detail}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        // Accesos directos a las herramientas de gestión
        AppButton(
            text = "Moderar y derivar incidentes",
            onClick = onOpenModeration,
            icon = Icons.Default.Info
        )

        OutlinedButton(
            onClick = onOpenUsers,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, PrimaryBlue)
        ) {
            Icon(Icons.Default.Person, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Gestionar usuarios", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge)
        }

        OutlinedButton(
            onClick = {
                val summary = buildSummaryText(
                    period, district, total, pending, inProgress, done, rejected, byCategory, byDistrict
                )
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, summary)
                }
                context.startActivity(Intent.createChooser(intent, "Compartir resumen CODISEC"))
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Icon(Icons.Default.Share, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Compartir resumen CODISEC (sin datos personales)", color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.labelMedium)
        }
    }
}

// Gráfico Anular Anulado por Canvas con Datos Reales
@Composable
private fun StatusDonutChart(
    pending: Int,
    inProgress: Int,
    done: Int,
    rejected: Int,
    total: Int,
    modifier: Modifier = Modifier
) {
    Box(contentAlignment = Alignment.Center, modifier = modifier) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 16.dp.toPx()
            val startAngleOffset = -90f

            val pendingAngle = (pending.toFloat() / total) * 360f
            val inProgressAngle = (inProgress.toFloat() / total) * 360f
            val doneAngle = (done.toFloat() / total) * 360f
            val rejectedAngle = (rejected.toFloat() / total) * 360f

            var currentAngle = startAngleOffset

            // Pendiente Arc
            if (pendingAngle > 0f) {
                drawArc(
                    color = StatusPending,
                    startAngle = currentAngle,
                    sweepAngle = pendingAngle,
                    useCenter = false,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
                currentAngle += pendingAngle
            }

            // En proceso Arc
            if (inProgressAngle > 0f) {
                drawArc(
                    color = StatusInProgress,
                    startAngle = currentAngle,
                    sweepAngle = inProgressAngle,
                    useCenter = false,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
                currentAngle += inProgressAngle
            }

            // Atendido Arc
            if (doneAngle > 0f) {
                drawArc(
                    color = StatusResolved,
                    startAngle = currentAngle,
                    sweepAngle = doneAngle,
                    useCenter = false,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
                currentAngle += doneAngle
            }

            // Rechazado Arc
            if (rejectedAngle > 0f) {
                drawArc(
                    color = StatusRejectedText,
                    startAngle = currentAngle,
                    sweepAngle = rejectedAngle,
                    useCenter = false,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
            }
        }

        Text(
            text = "$total",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun ChartLegendItem(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun ColoredDashboardStatCard(
    label: String,
    value: String,
    bgColor: Color,
    textColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                color = textColor,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = textColor.copy(alpha = 0.9f),
                fontWeight = FontWeight.Medium,
                maxLines = 1
            )
        }
    }
}

private fun buildSummaryText(
    period: String,
    district: String,
    total: Int,
    pending: Int,
    inProgress: Int,
    done: Int,
    rejected: Int,
    byCategory: Map<String, List<Incident>>,
    byDistrict: Map<String, List<Incident>>
): String {
    var text = "Resumen de reportes ciudadanos - ${AppConstants.APP_NAME}\n"
    text += "Fecha: ${DateUtils.formatDateTime(System.currentTimeMillis())}\n"
    text += "Filtros: $period, $district\n\n"
    text += "Total: $total\n"
    text += "Pendientes: $pending | En proceso: $inProgress | Atendidos: $done | Rechazados: $rejected\n\n"
    text += "Por categoría:\n"
    byCategory.forEach { (category, list) -> text += "- $category: ${list.size}\n" }
    text += "\nPor distrito:\n"
    byDistrict.forEach { (district, list) -> text += "- $district: ${list.size}\n" }
    return text
}
