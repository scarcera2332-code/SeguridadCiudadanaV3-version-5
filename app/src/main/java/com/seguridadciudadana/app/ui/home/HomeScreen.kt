package com.seguridadciudadana.app.ui.home

import android.os.Bundle
import android.view.ViewGroup
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.seguridadciudadana.app.core.constants.AppConstants
import com.seguridadciudadana.app.core.utils.DateUtils
import com.seguridadciudadana.app.domain.model.Incident
import com.seguridadciudadana.app.domain.model.User
import com.seguridadciudadana.app.domain.model.UserRole
import com.seguridadciudadana.app.ui.components.AppButton
import com.seguridadciudadana.app.ui.panel.StatusBadge
import com.seguridadciudadana.app.ui.theme.BackgroundLight
import com.seguridadciudadana.app.ui.theme.NavyBlue
import com.seguridadciudadana.app.ui.theme.NavyBlueMedium
import com.seguridadciudadana.app.ui.theme.PrimaryBlue
import com.seguridadciudadana.app.ui.theme.PrimaryBlueContainer
import com.seguridadciudadana.app.ui.theme.SecondaryBlue
import com.seguridadciudadana.app.ui.theme.StatusInProgress
import com.seguridadciudadana.app.ui.theme.StatusInProgressBg
import com.seguridadciudadana.app.ui.theme.StatusPending
import com.seguridadciudadana.app.ui.theme.StatusPendingBg
import com.seguridadciudadana.app.ui.theme.StatusResolved
import com.seguridadciudadana.app.ui.theme.StatusResolvedBg
import com.seguridadciudadana.app.ui.theme.SurfaceLight
import com.seguridadciudadana.app.ui.theme.TextPrimary
import com.seguridadciudadana.app.ui.theme.TextSecondary
import com.seguridadciudadana.app.ui.theme.WhitePure
import org.maplibre.android.MapLibre
import org.maplibre.android.annotations.MarkerOptions
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    currentUser: User? = null,
    onNavigateToDetail: ((Int) -> Unit)? = null,
    onNavigateToRegister: (() -> Unit)? = null
) {
    val uiState by viewModel.uiState.collectAsState()

    var showOnlyMyIncidents by remember { mutableStateOf(false) }

    val isAdmin = currentUser?.role == UserRole.ADMIN

    // Filtrar incidentes visibles
    val visibleIncidents = uiState.incidents.filter { incident ->
        isAdmin ||
            AppConstants.isPublic(incident.category) ||
            incident.reporterEmail == currentUser?.email
    }

    val displayedIncidents = if (showOnlyMyIncidents && currentUser != null) {
        visibleIncidents.filter { it.reporterEmail == currentUser.email }
    } else {
        visibleIncidents
    }

    val totalIncidents = displayedIncidents.size
    val pendingIncidents = displayedIncidents.count {
        it.status.equals("PENDIENTE", ignoreCase = true)
    }
    val inProgressIncidents = displayedIncidents.count {
        it.status.equals("EN PROCESO", ignoreCase = true)
    }
    val resolvedIncidents = displayedIncidents.count {
        it.status.equals("ATENDIDO", ignoreCase = true)
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 16.dp,
                bottom = 32.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            // 1. Encabezado Institucional y Tarjeta de Bienvenida con Botón Destacado
            item {
                HeaderWelcomeCard(
                    currentUser = currentUser,
                    onNavigateToRegister = onNavigateToRegister
                )
            }

            // 2. Filtros interactivos ("Todos los incidentes" / "Mis incidentes")
            if (currentUser != null) {
                item {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        FilterChip(
                            selected = !showOnlyMyIncidents,
                            onClick = { showOnlyMyIncidents = false },
                            label = { Text("Todos los incidentes", style = MaterialTheme.typography.labelMedium) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Info,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = PrimaryBlue,
                                selectedLabelColor = WhitePure,
                                selectedLeadingIconColor = WhitePure
                            ),
                            shape = RoundedCornerShape(12.dp)
                        )

                        FilterChip(
                            selected = showOnlyMyIncidents,
                            onClick = { showOnlyMyIncidents = true },
                            label = { Text("Mis incidentes", style = MaterialTheme.typography.labelMedium) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = PrimaryBlue,
                                selectedLabelColor = WhitePure,
                                selectedLeadingIconColor = WhitePure
                            ),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                }
            }

            // 3. Mapa de Incidentes con Marco Moderno
            item {
                IncidentMapCard(
                    incidents = displayedIncidents
                )
            }

            // 4. Título de Sección Estadísticas
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(4.dp, 20.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(PrimaryBlue)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (showOnlyMyIncidents) "Resumen de mis incidentes" else "Resumen estadístico",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            // 5. Tarjetas Estadísticas con Iconos, Números Grandes y Colores Equilibrados
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ColoredStatCard(
                        title = "Total",
                        value = totalIncidents.toString(),
                        bgColor = PrimaryBlueContainer,
                        textColor = PrimaryBlue,
                        accentColor = PrimaryBlue,
                        modifier = Modifier.weight(1f)
                    )

                    ColoredStatCard(
                        title = "Pendientes",
                        value = pendingIncidents.toString(),
                        bgColor = StatusPendingBg,
                        textColor = StatusPending,
                        accentColor = StatusPending,
                        modifier = Modifier.weight(1f)
                    )

                    ColoredStatCard(
                        title = "En Proceso",
                        value = inProgressIncidents.toString(),
                        bgColor = StatusInProgressBg,
                        textColor = StatusInProgress,
                        accentColor = StatusInProgress,
                        modifier = Modifier.weight(1f)
                    )

                    ColoredStatCard(
                        title = "Atendidos",
                        value = resolvedIncidents.toString(),
                        bgColor = StatusResolvedBg,
                        textColor = StatusResolved,
                        accentColor = StatusResolved,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // 6. Título de Lista de Reportes Recientes
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(top = 8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(4.dp, 20.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(NavyBlueMedium)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (showOnlyMyIncidents) "Mis reportes activos" else "Reportes comunitarios recientes",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            when {
                uiState.isLoading -> {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)

                            Text(
                                text = "Cargando incidentes...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                uiState.error != null -> {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.errorContainer
                            )
                        ) {
                            Text(
                                text = uiState.error
                                    ?: "Ocurrió un error al cargar los incidentes.",
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                }

                displayedIncidents.isEmpty() -> {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            ),
                            elevation = CardDefaults.cardElevation(
                                defaultElevation = 2.dp
                            )
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(32.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                                    modifier = Modifier.size(44.dp)
                                )

                                Text(
                                    text = "Sin incidentes registrados",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Bold
                                )

                                Text(
                                    text = "Cuando registres un incidente, aparecerá listado aquí con su seguimiento.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                else -> {
                    items(
                        items = displayedIncidents,
                        key = { incident -> incident.id }
                    ) { incident ->
                        ModernIncidentCard(
                            incident = incident,
                            onClick = { onNavigateToDetail?.invoke(incident.id) }
                        )
                    }
                }
            }
        }
    }
}

// Banner Encabezado con Icono Institucional y Tarjeta de Bienvenida
@Composable
private fun HeaderWelcomeCard(
    currentUser: User?,
    onNavigateToRegister: (() -> Unit)?
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(6.dp, RoundedCornerShape(22.dp)),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.Transparent
        )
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
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Fila Superior: Escudo, Título y Badge
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = WhitePure.copy(alpha = 0.15f),
                            modifier = Modifier.size(42.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = "Escudo de Seguridad",
                                    tint = WhitePure,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }

                        Column {
                            Text(
                                text = "Seguridad Ciudadana",
                                style = MaterialTheme.typography.headlineMedium,
                                color = WhitePure,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Madre de Dios • Plataforma Oficial",
                                style = MaterialTheme.typography.bodySmall,
                                color = WhitePure.copy(alpha = 0.8f)
                            )
                        }
                    }

                    // Badge informativo de rol
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = SecondaryBlue.copy(alpha = 0.35f),
                        modifier = Modifier.padding(start = 8.dp)
                    ) {
                        Text(
                            text = if (currentUser?.role == UserRole.ADMIN) "ADMIN" else if (currentUser != null) "CIUDADANO" else "INVITADO",
                            style = MaterialTheme.typography.labelSmall,
                            color = WhitePure,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }

                Text(
                    text = if (currentUser != null) "Bienvenido(a), ${currentUser.name}" else "Tu comunidad, más segura y conectada",
                    style = MaterialTheme.typography.titleLarge,
                    color = WhitePure,
                    fontWeight = FontWeight.SemiBold
                )

                Text(
                    text = "Consulta alertas en tu zona, monitorea incidentes o emite un reporte preventivo.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = WhitePure.copy(alpha = 0.85f)
                )

                // Botón Destacado para Registrar Incidentes
                if (onNavigateToRegister != null) {
                    Spacer(modifier = Modifier.height(4.dp))
                    AppButton(
                        text = "Registrar nuevo incidente",
                        onClick = onNavigateToRegister,
                        icon = Icons.Default.AddCircle
                    )
                }
            }
        }
    }
}

// Tarjeta del Mapa de Incidentes
@Suppress("DEPRECATION")
@Composable
private fun IncidentMapCard(
    incidents: List<Incident>,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var activeMapInstance by remember { mutableStateOf<MapLibreMap?>(null) }

    val mapView = remember {
        MapLibre.getInstance(context)
        com.seguridadciudadana.app.ui.components.ScrollSafeMapView(context).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            onCreate(Bundle())
            getMapAsync { map ->
                activeMapInstance = map
                map.setStyle(Style.Builder().fromJson(AppConstants.OSM_STYLE_JSON))
                map.cameraPosition = CameraPosition.Builder()
                    .target(LatLng(AppConstants.DEFAULT_MAP_LATITUDE, AppConstants.DEFAULT_MAP_LONGITUDE))
                    .zoom(AppConstants.DEFAULT_MAP_ZOOM)
                    .build()
            }
        }
    }

    mapView.getMapAsync { map ->
        map.clear()
        incidents.forEachIndexed { index, incident ->
            val lat = incident.latitude ?: (AppConstants.DEFAULT_MAP_LATITUDE + (index * 0.003 - 0.003))
            val lng = incident.longitude ?: (AppConstants.DEFAULT_MAP_LONGITUDE + (index * 0.003 - 0.003))

            map.addMarker(
                MarkerOptions()
                    .position(LatLng(lat, lng))
                    .title(incident.title)
                    .snippet("${incident.category} • ${incident.location}")
            )
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> mapView.onStart()
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                Lifecycle.Event.ON_STOP -> mapView.onStop()
                Lifecycle.Event.ON_DESTROY -> mapView.onDestroy()
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )

                    Text(
                        text = "Mapa de Incidentes",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = "${incidents.size} Marcadores",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(230.dp)
                    .clip(RoundedCornerShape(16.dp))
            ) {
                AndroidView(
                    factory = { mapView },
                    modifier = Modifier.fillMaxSize()
                )

                // Botones Flotantes de Zoom estilizados
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SmallFloatingActionButton(
                        onClick = {
                            activeMapInstance?.easeCamera(CameraUpdateFactory.zoomIn())
                        },
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.primary,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Acercar (+)")
                    }

                    SmallFloatingActionButton(
                        onClick = {
                            activeMapInstance?.easeCamera(CameraUpdateFactory.zoomOut())
                        },
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.primary,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = "−",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            Text(
                text = "Mapa interactivo OpenStreetMap vía MapLibre SDK • Toca un marcador para ver detalles",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

// Tarjeta Estadística Diferenciada por Color
@Composable
private fun ColoredStatCard(
    title: String,
    value: String,
    bgColor: Color,
    textColor: Color,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = bgColor
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(accentColor)
            )

            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                color = textColor,
                fontWeight = FontWeight.ExtraBold
            )

            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall,
                color = textColor.copy(alpha = 0.9f),
                fontWeight = FontWeight.Medium,
                maxLines = 1
            )
        }
    }
}

// Tarjeta de Incidente Rediseñada
@Composable
private fun ModernIncidentCard(
    incident: Incident,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = incident.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold
                    )

                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.padding(top = 4.dp)
                    ) {
                        Text(
                            text = incident.category,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                StatusBadge(status = incident.status)
            }

            Text(
                text = incident.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 3
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = incident.location,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.DateRange,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = DateUtils.formatDateTime(incident.date),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Ver detalles completos",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}
