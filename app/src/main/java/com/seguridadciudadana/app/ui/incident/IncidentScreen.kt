package com.seguridadciudadana.app.ui.incident

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.ViewGroup
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import com.seguridadciudadana.app.core.utils.AddressLocator
import kotlinx.coroutines.launch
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
import com.seguridadciudadana.app.domain.model.Incident
import com.seguridadciudadana.app.domain.model.User
import com.seguridadciudadana.app.ui.components.AppButton
import com.seguridadciudadana.app.ui.components.AppTextField
import com.seguridadciudadana.app.ui.theme.EmergencyRed
import com.seguridadciudadana.app.ui.theme.EmergencyRedContainer
import com.seguridadciudadana.app.ui.theme.NavyBlue
import com.seguridadciudadana.app.ui.theme.NavyBlueMedium
import com.seguridadciudadana.app.ui.theme.PrimaryBlue
import com.seguridadciudadana.app.ui.theme.PrimaryBlueContainer
import com.seguridadciudadana.app.ui.theme.StatusResolved
import com.seguridadciudadana.app.ui.theme.StatusResolvedBg
import com.seguridadciudadana.app.ui.theme.SurfaceLight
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
fun IncidentScreen(
    viewModel: IncidentViewModel,
    allIncidents: List<Incident> = emptyList(),
    currentUser: User? = null,
    onNavigateToLogin: (() -> Unit)? = null
) {
    val uiState by viewModel.uiState.collectAsState()

    val dispatch = uiState.dispatch
    if (uiState.isSaved && dispatch != null && currentUser?.email == uiState.reporterEmail) {
        DispatchReceiptScreen(dispatch = dispatch, onNewReport = viewModel::resetForm)
        return
    }

    LaunchedEffect(currentUser?.email) {
        if (uiState.isSaved && currentUser?.email != uiState.reporterEmail) viewModel.resetForm()
    }

    // Para buscar la dirección en el mapa
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var locateMessage by remember { mutableStateOf<String?>(null) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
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

            // Header Banner Formulario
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
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = null,
                                tint = WhitePure,
                                modifier = Modifier.size(24.dp)
                            )
                            Text(
                                text = "Registrar Incidente",
                                style = MaterialTheme.typography.headlineMedium,
                                color = WhitePure,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Text(
                            text = "Ayúdanos a mantener segura tu comunidad en Madre de Dios.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = WhitePure.copy(alpha = 0.85f)
                        )
                    }
                }
            }

            // InfoCard de Aviso Legal y Prevención
            InfoCard(
                title = "Antes de reportar un hecho",
                text = "Este reporte ayuda a tu comunidad y a las autoridades, pero NO reemplaza una " +
                    "denuncia policial. Si el hecho está ocurriendo en este momento, llama al 105 (PNP)."
            )

            if (currentUser == null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    ),
                    border = BorderStroke(1.dp, EmergencyRed.copy(alpha = 0.3f))
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = null,
                                tint = EmergencyRed
                            )
                            Text(
                                text = "Inicio de Sesión Requerido",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.error,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Text(
                            text = "Para registrar nuevos incidentes en el sistema, debes iniciar sesión con tu cuenta de Ciudadano o Administrador.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        if (onNavigateToLogin != null) {
                            AppButton(
                                text = "Ir a Iniciar Sesión",
                                onClick = onNavigateToLogin
                            )
                        }
                    }
                }
            } else {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    elevation = CardDefaults.cardElevation(
                        defaultElevation = 3.dp
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {

                        // SECCIÓN 1: DATOS DEL INCIDENTE
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(4.dp, 18.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(PrimaryBlue)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "1. Datos del Incidente",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Registrando como: ${currentUser.name} (${currentUser.email})",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        AppTextField(
                            value = uiState.title,
                            onValueChange = viewModel::onTitleChange,
                            label = "Título del incidente",
                            placeholder = "Ej. Robo de vehículo / Objeto abandonado",
                            leadingIcon = Icons.Default.Info,
                            isError = uiState.error != null && uiState.title.isBlank()
                        )

                        AppTextField(
                            value = uiState.description,
                            onValueChange = viewModel::onDescriptionChange,
                            label = "Descripción detallada",
                            placeholder = "Describe lo sucedido, hora estimada y características...",
                            singleLine = false,
                            maxLines = 5,
                            leadingIcon = Icons.Default.Info,
                            isError = uiState.error != null && uiState.description.isBlank()
                        )

                        // SECCIÓN 2: CATEGORÍA
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(4.dp, 18.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(PrimaryBlue)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "2. Categoría y Clasificación",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            AppConstants.CATEGORIES.chunked(2).forEach { rowCategories ->
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    rowCategories.forEach { cat ->
                                        val selected = uiState.category == cat
                                        FilterChip(
                                            selected = selected,
                                            onClick = { viewModel.onCategoryChange(cat) },
                                            label = {
                                                Text(
                                                    cat,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                                                )
                                            },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = PrimaryBlue,
                                                selectedLabelColor = WhitePure
                                            ),
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                        }

                        // Caso sensible: violencia familiar o sexual
                        if (uiState.category == AppConstants.SENSITIVE_CATEGORY) {
                            SensitiveCaseCard()
                        }

                        // SECCIÓN 3: UBICACIÓN
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(4.dp, 18.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(PrimaryBlue)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "3. Ubicación y Referencias",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        AppDropdownMenu(
                            label = "Departamento:",
                            selectedValue = uiState.department,
                            options = AppConstants.DEPARTMENTS,
                            onOptionSelected = viewModel::onDepartmentChange
                        )

                        AppDropdownMenu(
                            label = "Ciudad / Distrito:",
                            selectedValue = uiState.city,
                            options = AppConstants.CITIES_MADRE_DE_DIOS,
                            onOptionSelected = viewModel::onCityChange
                        )

                        AppTextField(
                            value = uiState.avenue,
                            onValueChange = viewModel::onAvenueChange,
                            label = "Avenida / Calle / Número / Referencia",
                            placeholder = "Ej. Av. León Velarde N° 250",
                            leadingIcon = Icons.Default.LocationOn,
                            isError = uiState.error != null && uiState.avenue.isBlank()
                        )

                        // Botón para buscar la dirección escrita y marcarla en el mapa
                        OutlinedButton(
                            onClick = {
                                if (uiState.avenue.isBlank()) {
                                    locateMessage = "Escribe primero la avenida, jirón o calle."
                                } else {
                                    locateMessage = "Buscando la dirección..."
                                    scope.launch {
                                        val found = AddressLocator.find(context, fullAddress(uiState))
                                        if (found != null) {
                                            viewModel.onCoordinatesSelected(found.first, found.second)
                                            locateMessage = "Dirección ubicada en el mapa. Si no es exacta, toca el punto correcto."
                                        } else {
                                            locateMessage = "No se encontró la dirección. Toca en el mapa el lugar del hecho."
                                        }
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Default.LocationOn, contentDescription = null)
                            Text("  Ubicar dirección en el mapa")
                        }

                        locateMessage?.let {
                            Text(
                                text = it,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        LocationPickerMapCard(
                            latitude = uiState.latitude,
                            longitude = uiState.longitude,
                            allIncidents = allIncidents,
                            onLocationSelected = viewModel::onCoordinatesSelected
                        )

                        // SECCIÓN 4: DECLARACIÓN Y CONFIRMACIÓN
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(10.dp)
                            ) {
                                Checkbox(
                                    checked = uiState.truthAccepted,
                                    onCheckedChange = viewModel::onTruthAcceptedChange,
                                    colors = CheckboxDefaults.colors(checkedColor = PrimaryBlue)
                                )
                                Text(
                                    text = "Declaro que la información es verdadera. Sé que reportar hechos " +
                                        "falsos a la autoridad es delito (Código Penal, art. 402).",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }

                        // Banner de Error o Éxito directamente sobre el Botón
                        if (uiState.error != null) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.errorContainer,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Warning,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = uiState.error.orEmpty(),
                                        color = MaterialTheme.colorScheme.error,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }

                        if (uiState.isSaved) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = StatusResolvedBg,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.Info,
                                            contentDescription = null,
                                            tint = StatusResolved,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "✓ ¡Incidente registrado correctamente!",
                                            color = StatusResolved,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Text(
                                        text = "Puedes hacer el seguimiento de tu reporte en la pestaña \"Mi panel\".",
                                        color = StatusResolved,
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                    OutlinedButton(
                                        onClick = { viewModel.resetForm() },
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(1.dp, StatusResolved),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("Registrar otro incidente", color = StatusResolved, style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        AppButton(
                            text = if (uiState.isSaving) {
                                "Guardando incidente..."
                            } else {
                                "Registrar incidente"
                            },
                            onClick = {
                                scope.launch {
                                    // Si la persona no marcó el punto en el mapa (sigue en el punto
                                    // por defecto), se busca la dirección escrita para ubicar el
                                    // reporte en su zona antes de guardarlo.
                                    val notMoved = uiState.latitude == AppConstants.DEFAULT_MAP_LATITUDE &&
                                        uiState.longitude == AppConstants.DEFAULT_MAP_LONGITUDE
                                    if (notMoved && uiState.avenue.isNotBlank()) {
                                        val found = AddressLocator.find(context, fullAddress(uiState))
                                        if (found != null) {
                                            viewModel.onCoordinatesSelected(found.first, found.second)
                                        }
                                    }
                                    viewModel.saveIncident(currentUser.email)
                                }
                            },
                            enabled = !uiState.isSaving
                        )
                    }
                }
            }
        }
    }
}

// Arma la dirección completa para buscarla. Ej.:
// "Jr. Loreto 250, Puerto Maldonado, Madre de Dios, Perú"
// (se quita lo que está entre paréntesis, como "(Tambopata)", para que la búsqueda funcione mejor)
private fun fullAddress(state: IncidentUiState): String {
    val city = state.city.substringBefore(" (")
    return "${state.avenue.trim()}, $city, ${state.department}, Perú"
}

// Tarjeta informativa de aviso
@Composable
fun InfoCard(title: String, text: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        ),
        border = BorderStroke(1.dp, PrimaryBlue.copy(alpha = 0.3f))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = Icons.Default.Info,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp)
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = text,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

// Se muestra cuando la categoría es "Violencia familiar / sexual"
@Composable
private fun SensitiveCaseCard() {
    val context = LocalContext.current
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer
        ),
        border = BorderStroke(1.dp, EmergencyRed.copy(alpha = 0.3f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = null,
                    tint = EmergencyRed
                )
                Text(
                    text = "Reporte Privado y Confidencial",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = EmergencyRed
                )
            }

            Text(
                text = "Este caso NO se mostrará a la comunidad: solo lo verán tú y el administrador. " +
                    "Para orientación gratuita y confidencial llama a la Línea 100 del MIMP. " +
                    "Si hay peligro inmediato, llama al 105.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )

            OutlinedButton(
                onClick = {
                    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:100"))
                    try {
                        context.startActivity(intent)
                    } catch (e: Exception) {
                        // Sin app de teléfono
                    }
                },
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, EmergencyRed)
            ) {
                Icon(
                    imageVector = Icons.Default.Phone,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Llamar a la Línea 100", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AppDropdownMenu(
    label: String,
    selectedValue: String,
    options: List<String>,
    onOptionSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = !expanded }
        ) {
            OutlinedTextField(
                value = selectedValue,
                onValueChange = {},
                readOnly = true,
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
                shape = RoundedCornerShape(14.dp)
            )

            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                options.forEach { selectionOption ->
                    DropdownMenuItem(
                        text = { Text(selectionOption, style = MaterialTheme.typography.bodyMedium) },
                        onClick = {
                            onOptionSelected(selectionOption)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

@Suppress("DEPRECATION")
@Composable
private fun LocationPickerMapCard(
    latitude: Double?,
    longitude: Double?,
    allIncidents: List<Incident>,
    onLocationSelected: (Double, Double) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val initialLat = latitude ?: AppConstants.DEFAULT_MAP_LATITUDE
    val initialLng = longitude ?: AppConstants.DEFAULT_MAP_LONGITUDE

    var activeMapInstance by remember { mutableStateOf<MapLibreMap?>(null) }

    fun refreshMapMarkers(map: MapLibreMap, currentSelectedLat: Double, currentSelectedLng: Double) {
        map.clear()

        // 1. Mostrar todos los incidentes ya registrados en el mapa
        allIncidents.forEachIndexed { index, inc ->
            val lat = inc.latitude ?: (AppConstants.DEFAULT_MAP_LATITUDE + (index * 0.003 - 0.003))
            val lng = inc.longitude ?: (AppConstants.DEFAULT_MAP_LONGITUDE + (index * 0.003 - 0.003))

            map.addMarker(
                MarkerOptions()
                    .position(LatLng(lat, lng))
                    .title("Reportado: ${inc.title}")
                    .snippet("${inc.category} • ${inc.location}")
            )
        }

        // 2. Mostrar el marcador del nuevo incidente
        map.addMarker(
            MarkerOptions()
                .position(LatLng(currentSelectedLat, currentSelectedLng))
                .title("📍 Nueva Ubicación Seleccionada")
        )
    }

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
                    .target(LatLng(initialLat, initialLng))
                    .zoom(AppConstants.DEFAULT_MAP_ZOOM)
                    .build()

                refreshMapMarkers(map, initialLat, initialLng)

                map.addOnMapClickListener { latLng ->
                    onLocationSelected(latLng.latitude, latLng.longitude)
                    refreshMapMarkers(map, latLng.latitude, latLng.longitude)
                    true
                }
            }
        }
    }

    activeMapInstance?.let { map ->
        refreshMapMarkers(map, initialLat, initialLng)
    }

    // Cuando cambian las coordenadas (por ejemplo, al ubicar la dirección escrita),
    // la cámara del mapa se mueve hasta ese punto.
    LaunchedEffect(latitude, longitude) {
        activeMapInstance?.easeCamera(
            CameraUpdateFactory.newLatLngZoom(LatLng(initialLat, initialLng), 16.0)
        )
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

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "Selección en Mapa (Toca en el mapa para marcar el lugar exacto):",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.Medium
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
                .clip(RoundedCornerShape(16.dp))
        ) {
            AndroidView(
                factory = { mapView },
                modifier = Modifier.fillMaxSize()
            )

            // Botones Flotantes de Zoom
            Column(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(10.dp),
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
    }
}
