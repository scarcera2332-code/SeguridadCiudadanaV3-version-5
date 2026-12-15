package com.seguridadciudadana.app.ui.admin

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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.seguridadciudadana.app.domain.model.UserRole
import com.seguridadciudadana.app.domain.repository.AuthRepository
import com.seguridadciudadana.app.ui.components.AppButton
import com.seguridadciudadana.app.ui.components.AppTextField
import com.seguridadciudadana.app.ui.theme.EmergencyRed
import com.seguridadciudadana.app.ui.theme.EmergencyRedContainer
import com.seguridadciudadana.app.ui.theme.NavyBlue
import com.seguridadciudadana.app.ui.theme.PrimaryBlue
import com.seguridadciudadana.app.ui.theme.PrimaryBlueContainer
import com.seguridadciudadana.app.ui.theme.SurfaceLight
import com.seguridadciudadana.app.ui.theme.WhitePure
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminUsersScreen(
    authRepository: AuthRepository?,
    onBack: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    val registeredUsers = authRepository?.registeredUsers?.collectAsState()?.value ?: emptyList()

    var selectedUserEmail by remember { mutableStateOf("") }
    var newPasswordInput by remember { mutableStateOf("") }
    var adminUserMessage by remember { mutableStateOf<String?>(null) }

    var newAccName by remember { mutableStateOf("") }
    var newAccEmail by remember { mutableStateOf("") }
    var newAccPassword by remember { mutableStateOf("") }
    var newAccRole by remember { mutableStateOf(UserRole.CITIZEN) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Gestión de Usuarios",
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

            Text(
                text = "Usuarios Registrados en el Sistema",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold
            )

            registeredUsers.forEach { record ->
                val initials = getInitials(record.user.name)
                val isAdminRole = record.user.role == UserRole.ADMIN

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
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
                                // Avatar con Iniciales del Usuario
                                Surface(
                                    shape = CircleShape,
                                    color = if (isAdminRole) EmergencyRedContainer else PrimaryBlueContainer,
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = initials,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isAdminRole) EmergencyRed else PrimaryBlue
                                        )
                                    }
                                }

                                Column {
                                    Text(
                                        text = record.user.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = record.user.email,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (isAdminRole) EmergencyRedContainer else PrimaryBlueContainer
                            ) {
                                Text(
                                    text = if (isAdminRole) "Administrador" else "Ciudadano",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isAdminRole) EmergencyRed else PrimaryBlue,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Text(
                            text = "Contraseña: protegida (no se muestra por confidencialidad)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        OutlinedButton(
                            onClick = {
                                selectedUserEmail = record.user.email
                                newPasswordInput = ""
                                adminUserMessage = null
                            },
                            modifier = Modifier.padding(top = 2.dp),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, PrimaryBlue)
                        ) {
                            Text("Modificar Contraseña", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }

            if (selectedUserEmail.isNotBlank()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.5.dp, PrimaryBlue),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Actualizar Contraseña para:\n$selectedUserEmail",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )

                        AppTextField(
                            value = newPasswordInput,
                            onValueChange = { newPasswordInput = it },
                            label = "Nueva Contraseña",
                            placeholder = "Mínimo 6 caracteres",
                            leadingIcon = Icons.Default.Lock
                        )

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            AppButton(
                                text = "Guardar",
                                onClick = {
                                    coroutineScope.launch {
                                        val res = authRepository?.updateUserPassword(selectedUserEmail, newPasswordInput)
                                        if (res?.isSuccess == true) {
                                            adminUserMessage = "Contraseña actualizada para $selectedUserEmail."
                                            newPasswordInput = ""
                                            selectedUserEmail = ""
                                        } else {
                                            adminUserMessage = res?.exceptionOrNull()?.message ?: "Error al actualizar."
                                        }
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            )

                            OutlinedButton(
                                onClick = { selectedUserEmail = "" },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.height(52.dp)
                            ) {
                                Text("Cancelar")
                            }
                        }
                    }
                }
            }

            adminUserMessage?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Cuadro para Registrar Nuevo Usuario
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
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "➕ Crear Nuevo Usuario en Sistema",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold
                    )

                    AppTextField(
                        value = newAccName,
                        onValueChange = { newAccName = it },
                        label = "Nombre Completo",
                        placeholder = "Ej. Carlos Mendoza",
                        leadingIcon = Icons.Default.Person
                    )

                    AppTextField(
                        value = newAccEmail,
                        onValueChange = { newAccEmail = it },
                        label = "Correo Electrónico",
                        placeholder = "correo@seguridad.gob.pe",
                        leadingIcon = Icons.Default.Person
                    )

                    AppTextField(
                        value = newAccPassword,
                        onValueChange = { newAccPassword = it },
                        label = "Contraseña Inicial",
                        placeholder = "••••••••",
                        leadingIcon = Icons.Default.Lock
                    )

                    Text(
                        text = "Asignar Rol:",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Medium
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        FilterChip(
                            selected = newAccRole == UserRole.CITIZEN,
                            onClick = { newAccRole = UserRole.CITIZEN },
                            label = { Text("Ciudadano") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = PrimaryBlue,
                                selectedLabelColor = WhitePure
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        )

                        FilterChip(
                            selected = newAccRole == UserRole.ADMIN,
                            onClick = { newAccRole = UserRole.ADMIN },
                            label = { Text("Administrador") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EmergencyRed,
                                selectedLabelColor = WhitePure
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    AppButton(
                        text = "Registrar Cuenta en Sistema",
                        onClick = {
                            coroutineScope.launch {
                                val res = authRepository?.registerUser(newAccName, newAccEmail, newAccPassword, newAccRole)
                                if (res?.isSuccess == true) {
                                    adminUserMessage = "Cuenta $newAccEmail registrada correctamente."
                                    newAccName = ""
                                    newAccEmail = ""
                                    newAccPassword = ""
                                } else {
                                    adminUserMessage = res?.exceptionOrNull()?.message ?: "Error al crear cuenta."
                                }
                            }
                        }
                    )
                }
            }
        }
    }
}

// Función auxiliar para obtener las iniciales del usuario
private fun getInitials(name: String): String {
    val parts = name.trim().split(" ")
    return when {
        parts.size >= 2 -> "${parts[0].firstOrNull()?.uppercaseChar() ?: ""}${parts[1].firstOrNull()?.uppercaseChar() ?: ""}"
        parts.isNotEmpty() && parts[0].isNotEmpty() -> parts[0].take(2).uppercase()
        else -> "U"
    }
}
