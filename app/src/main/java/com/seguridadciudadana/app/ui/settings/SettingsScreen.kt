package com.seguridadciudadana.app.ui.settings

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.seguridadciudadana.app.domain.model.Incident
import com.seguridadciudadana.app.domain.model.User
import com.seguridadciudadana.app.domain.model.UserRole
import com.seguridadciudadana.app.domain.repository.AuthRepository
import com.seguridadciudadana.app.domain.repository.IncidentRepository
import com.seguridadciudadana.app.domain.usecase.DeleteAllIncidentsUseCase
import com.seguridadciudadana.app.ui.components.AppButton
import com.seguridadciudadana.app.ui.theme.ElectricBlue
import com.seguridadciudadana.app.ui.theme.ElectricBlueBright
import com.seguridadciudadana.app.ui.theme.ElectricBlueContainer
import com.seguridadciudadana.app.ui.theme.EmergencyRed
import com.seguridadciudadana.app.ui.theme.EmergencyRedContainer
import com.seguridadciudadana.app.ui.theme.NavyBlueDark
import com.seguridadciudadana.app.ui.theme.NavyBlueMedium
import com.seguridadciudadana.app.ui.theme.SurfaceLight
import com.seguridadciudadana.app.ui.theme.WhitePure
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(
    deleteAllIncidentsUseCase: DeleteAllIncidentsUseCase,
    currentUser: User? = null,
    authRepository: AuthRepository? = null,
    incidentRepository: IncidentRepository? = null,
    allIncidents: List<Incident> = emptyList(),
    onNavigateToAdminUsers: (() -> Unit)? = null,
    onNavigateToAdminIncidents: (() -> Unit)? = null,
    onLogout: (() -> Unit)? = null
) {
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showTermsDialog by remember { mutableStateOf(false) }
    var showPrivacyDialog by remember { mutableStateOf(false) }

    var message by remember { mutableStateOf<String?>(null) }
    val coroutineScope = rememberCoroutineScope()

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

            val theme = com.seguridadciudadana.app.ui.theme.LocalThemePreference.current
            Card(modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.fillMaxWidth().padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Apariencia", style = MaterialTheme.typography.titleMedium)
                        Text(if (theme.dark) "Modo oscuro" else "Modo claro", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    androidx.compose.material3.Switch(checked = theme.dark, onCheckedChange = theme.setDark,
                        modifier = Modifier.semantics { contentDescription = "Modo oscuro" })
                }
            }

            // Header Banner Configuración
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
                                        imageVector = Icons.Default.Settings,
                                        contentDescription = null,
                                        tint = WhitePure,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }

                            Text(
                                text = "Configuración",
                                style = MaterialTheme.typography.headlineMedium,
                                color = WhitePure
                            )
                        }

                        Text(
                            text = "Información institucional, términos legales y gestión del perfil.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = WhitePure.copy(alpha = 0.85f)
                        )
                    }
                }
            }

            // Tarjeta de Sesión
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Perfil de Sesión Activo",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    if (currentUser != null) {
                        Text(
                            text = "Usuario: ${currentUser.name}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "Correo: ${currentUser.email}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (currentUser.role == UserRole.ADMIN) EmergencyRedContainer else ElectricBlueContainer
                        ) {
                            Text(
                                text = "Rol: ${if (currentUser.role == UserRole.ADMIN) "ADMINISTRADOR MUNICIPAL" else "CIUDADANO REGISTRADO"}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (currentUser.role == UserRole.ADMIN) EmergencyRed else ElectricBlueBright,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                fontWeight = FontWeight.Bold
                            )
                        }

                        if (onLogout != null) {
                            OutlinedButton(
                                onClick = onLogout,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(46.dp)
                                    .padding(top = 4.dp),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                            ) {
                                Text("Cerrar Sesión", color = MaterialTheme.colorScheme.onSurface)
                            }
                        }
                    } else {
                        Text(
                            text = "Sesión no iniciada (Modo Consulta)",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // PANEL DE ACCESOS DIRECTOS PARA ADMINISTRADOR
            if (currentUser?.role == UserRole.ADMIN) {

                Text(
                    text = "⚙ Panel de Control del Administrador",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 4.dp)
                )

                // Portal 1: Gestión de Usuarios y Contraseñas
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, EmergencyRed.copy(alpha = 0.4f)),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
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
                                text = "Gestión de Usuarios y Contraseñas",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.error,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Text(
                            text = "Accede a la interfaz dedicada para ver usuarios registrados, modificar contraseñas y crear nuevas cuentas.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        if (onNavigateToAdminUsers != null) {
                            Button(
                                onClick = onNavigateToAdminUsers,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = EmergencyRed,
                                    contentColor = WhitePure
                                )
                            ) {
                                Text("Abrir Gestión de Usuarios", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }

                // Portal 2: Moderación e Inspección de Incidentes
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.4f)),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Moderación e Inspección de Incidentes",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Text(
                            text = "Accede a la interfaz dedicada para modificar estados de incidentes (PENDIENTE, EN PROCESO, ATENDIDO, RECHAZADO) o derivar casos.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        if (onNavigateToAdminIncidents != null) {
                            AppButton(
                                text = "Abrir Moderación de Incidentes",
                                onClick = onNavigateToAdminIncidents
                            )
                        }
                    }
                }
            }

            // Tarjeta 1: Información de la Aplicación
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Seguridad Ciudadana",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold
                    )

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = "Versión 1.0 (Producción Inicial)",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Text(
                        text = "Plataforma comunitaria para el reporte, registro y consulta de incidentes en el ámbito de la seguridad ciudadana.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Tarjeta 2: Normas y Condiciones de Uso
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Normas y Condiciones de Uso",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "Consulta el marco normativo y las condiciones de responsabilidad ciudadana para el uso de la plataforma.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    OutlinedButton(
                        onClick = { showTermsDialog = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, ElectricBlue)
                    ) {
                        Text("Ver Normas y Condiciones de Uso", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }

            // Tarjeta 3: Política de Privacidad
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Política de Privacidad (Ley 29733)",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "Conoce cómo protegemos tus datos personales y el almacenamiento local seguro en tu dispositivo.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    OutlinedButton(
                        onClick = { showPrivacyDialog = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, ElectricBlue)
                    ) {
                        Text("Ver Política de Privacidad", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }

            // Tarjeta 4: Gestión de Datos (VISIBILIDAD ADMINISTRADORES)
            if (currentUser?.role == UserRole.ADMIN) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, EmergencyRed.copy(alpha = 0.5f)),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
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
                                text = "Gestión de Datos del Sistema",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.error,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Text(
                            text = "Modo Administrador Activo: Tienes permisos para limpiar la base de datos local del sistema.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Button(
                            onClick = {
                                showDeleteDialog = true
                                message = null
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = EmergencyRed,
                                contentColor = WhitePure
                            )
                        ) {
                            Text(
                                text = "Eliminar historial completo (ADMIN)",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }

                        message?.let {
                            Text(
                                text = it,
                                color = MaterialTheme.colorScheme.primary,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }
        }
    }

    // Modal de Normas y Condiciones
    if (showTermsDialog) {
        AlertDialog(
            onDismissRequest = { showTermsDialog = false },
            title = {
                Text(
                    text = "Normas y Condiciones de Uso",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.verticalScroll(rememberScrollState())
                ) {
                    Text(
                        text = "1. Propósito Informativo y Preventivo:\nLa aplicación Seguridad Ciudadana es una plataforma comunitaria diseñada para registrar, mapear y consultar incidentes reportados por ciudadanos.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        text = "2. Responsabilidad del Usuario:\nEl usuario se compromete a emitir únicamente información verídica y verificada. Queda prohibida la generación de reportes falsos, difamatorios o malintencionados. Denunciar a la autoridad un hecho falso a sabiendas es delito (Código Penal, art. 402).",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        text = "3. Ausencia de Notificación Policial Directa:\nEsta plataforma NO sustituye las denuncias penales ni las llamadas de emergencia a las autoridades (Policía 105, Bomberos 116, Serenazgo). Ante peligro inminente, utilice la pestaña de Emergencias.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showTermsDialog = false }) {
                    Text("Cerrar", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                }
            },
            shape = RoundedCornerShape(20.dp)
        )
    }

    // Modal de Política de Privacidad
    if (showPrivacyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            title = {
                Text(
                    text = "Política de Privacidad (Ley 29733)",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.verticalScroll(rememberScrollState())
                ) {
                    Text(
                        text = "1. Almacenamiento Local Seguro:\nToda la información de incidentes registrados se almacena de forma local mediante Room Database en la memoria protegida de tu dispositivo.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        text = "2. Uso de Geolocalización:\nLa selección de coordenadas en el mapa se realiza de manera manual punto por punto. La aplicación NO realiza seguimiento GPS continuo ni rastreo en segundo plano. Para ubicar en el mapa la dirección que escribes (avenida, jirón, calle), el texto de esa dirección se envía al servicio de ubicación del teléfono (Google); nunca se envían tu nombre ni tu correo.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        text = "3. No Compartición con Terceros:\nNo vendemos, rastreamos ni comercializamos datos de navegación ni identificadores de usuarios a empresas ni terceros.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        text = "4. Qué datos guardamos y para qué (Ley 29733):\nNombre, correo y los reportes que envías (con su ubicación). Se usan solo para dar seguimiento a tus reportes y para estadísticas sin datos personales. Tu identidad solo la ve la administración.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        text = "5. Casos sensibles:\nLos reportes de violencia familiar o sexual no se muestran a la comunidad (datos sensibles, Ley 29733 art. 2).",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        text = "6. Tus derechos:\nPuedes pedir a la administración acceder, corregir o eliminar tus datos.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showPrivacyDialog = false }) {
                    Text("Cerrar", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                }
            },
            shape = RoundedCornerShape(20.dp)
        )
    }

    // Modal de Borrado Masivo
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Eliminar todos los incidentes", fontWeight = FontWeight.Bold) },
            text = {
                Text("¿Estás seguro de que deseas eliminar todos los incidentes guardados? Esta acción borrará permanentemente la base de datos local.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        coroutineScope.launch {
                            try {
                                // Antes de borrar, se deja constancia de cada reporte en el historial
                                allIncidents.forEach { incident ->
                                    incidentRepository?.addHistory(
                                        incident,
                                        "ELIMINADO",
                                        currentUser?.email ?: "administrador",
                                        "Eliminación masiva desde Ajustes"
                                    )
                                }
                                deleteAllIncidentsUseCase()
                                message = "Todos los incidentes fueron eliminados correctamente."
                            } catch (exception: Exception) {
                                message = "No se pudieron eliminar los incidentes."
                            }
                        }
                    }
                ) {
                    Text("Eliminar", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancelar")
                }
            },
            shape = RoundedCornerShape(20.dp)
        )
    }
}
