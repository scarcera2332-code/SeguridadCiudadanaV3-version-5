package com.seguridadciudadana.app.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import kotlinx.coroutines.flow.flowOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.seguridadciudadana.app.core.constants.AppConstants
import com.seguridadciudadana.app.domain.model.UserRole
import com.seguridadciudadana.app.domain.repository.AuthRepository
import com.seguridadciudadana.app.domain.repository.IncidentRepository
import com.seguridadciudadana.app.domain.usecase.DeleteAllIncidentsUseCase
import com.seguridadciudadana.app.ui.admin.AdminIncidentsScreen
import com.seguridadciudadana.app.ui.admin.AdminUsersScreen
import com.seguridadciudadana.app.ui.auth.LoginScreen
import com.seguridadciudadana.app.ui.auth.LoginViewModel
import com.seguridadciudadana.app.ui.emergency.EmergencyScreen
import com.seguridadciudadana.app.ui.home.HomeScreen
import com.seguridadciudadana.app.ui.home.HomeViewModel
import com.seguridadciudadana.app.ui.incident.IncidentDetailScreen
import com.seguridadciudadana.app.ui.incident.IncidentScreen
import com.seguridadciudadana.app.ui.incident.IncidentViewModel
import com.seguridadciudadana.app.ui.panel.AdminDashboardScreen
import com.seguridadciudadana.app.ui.panel.CitizenPanelScreen
import com.seguridadciudadana.app.ui.settings.SettingsScreen
import com.seguridadciudadana.app.ui.theme.NavyBlue
import com.seguridadciudadana.app.ui.theme.PrimaryBlue
import com.seguridadciudadana.app.ui.theme.PrimaryBlueContainer
import com.seguridadciudadana.app.ui.theme.WhitePure

object AppRoutes {
    const val HOME = "home"
    const val INCIDENT = "incident"
    const val EMERGENCY = "emergency"
    const val SETTINGS = "settings"
    const val LOGIN = "login"
    const val INCIDENT_DETAIL = "incident_detail/{incidentId}"
    const val ADMIN_USERS = "admin_users"
    const val ADMIN_INCIDENTS = "admin_incidents"
    const val PANEL = "panel"
}

data class NavItem(
    val route: String,
    val label: String,
    val icon: ImageVector
)

@Composable
fun AppNavigation(
    homeViewModel: HomeViewModel,
    incidentViewModel: IncidentViewModel,
    loginViewModel: LoginViewModel,
    authRepository: AuthRepository? = null,
    incidentRepository: IncidentRepository? = null,
    deleteAllIncidentsUseCase: DeleteAllIncidentsUseCase
) {
    val navController = rememberNavController()
    val loginUiState by loginViewModel.uiState.collectAsState()
    val homeUiState by homeViewModel.uiState.collectAsState()

    val currentUser = loginUiState.loggedUser
    val isAdmin = currentUser?.role == UserRole.ADMIN

    // Incidentes que la comunidad puede ver en los mapas
    val publicIncidents = homeUiState.incidents.filter { AppConstants.isPublic(it.category) }

    // Pestaña de panel según el rol
    val panelItem = when {
        currentUser == null -> NavItem(AppRoutes.LOGIN, "Ingresar", Icons.Default.Lock)
        isAdmin -> NavItem(AppRoutes.PANEL, "Dashboard", Icons.Default.Info)
        else -> NavItem(AppRoutes.PANEL, "Mi panel", Icons.Default.Person)
    }

    val navItems = listOf(
        NavItem(AppRoutes.HOME, "Inicio", Icons.Default.Home),
        NavItem(AppRoutes.INCIDENT, "Registrar", Icons.Default.AddCircle),
        NavItem(AppRoutes.EMERGENCY, "Emergencias", Icons.Default.Phone),
        panelItem,
        NavItem(AppRoutes.SETTINGS, "Ajustes", Icons.Default.Settings)
    )

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    Scaffold(
        bottomBar = {
            Surface(
                modifier = Modifier
                    .shadow(16.dp, RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                    .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp
            ) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 0.dp,
                    modifier = Modifier.padding(vertical = 4.dp)
                ) {
                    navItems.forEach { item ->
                        val selected = currentDestination
                            ?.hierarchy
                            ?.any { it.route == item.route } == true

                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo(AppRoutes.HOME) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = item.label
                                )
                            },
                            label = {
                                Text(
                                    text = item.label,
                                    style = MaterialTheme.typography.labelSmall
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer
                            )
                        )
                    }
                }
            }
        }
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = AppRoutes.HOME,
            modifier = Modifier.padding(paddingValues)
        ) {
            composable(AppRoutes.HOME) {
                HomeScreen(
                    viewModel = homeViewModel,
                    currentUser = loginUiState.loggedUser,
                    onNavigateToDetail = { incidentId ->
                        navController.navigate("incident_detail/$incidentId")
                    },
                    onNavigateToRegister = {
                        navController.navigate(AppRoutes.INCIDENT) {
                            popUpTo(AppRoutes.HOME) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }

            composable(
                route = AppRoutes.INCIDENT_DETAIL,
                arguments = listOf(navArgument("incidentId") { type = NavType.IntType })
            ) { backStackEntry ->
                val incidentId = backStackEntry.arguments?.getInt("incidentId") ?: 0
                val incident = homeUiState.incidents.find { it.id == incidentId }

                // Historial de este reporte (se actualiza solo cuando cambia)
                val historyFlow = remember(incidentId) {
                    incidentRepository?.getHistory(incidentId) ?: flowOf(emptyList())
                }
                val history by historyFlow.collectAsState(initial = emptyList())

                if (incident != null) {
                    IncidentDetailScreen(
                        incident = incident,
                        history = history,
                        showActor = isAdmin,   // solo el administrador ve quién hizo cada cambio
                        onBack = { navController.popBackStack() }
                    )
                }
            }

            composable(AppRoutes.INCIDENT) {
                IncidentScreen(
                    viewModel = incidentViewModel,
                    allIncidents = publicIncidents,
                    currentUser = loginUiState.loggedUser,
                    onNavigateToLogin = {
                        navController.navigate(AppRoutes.LOGIN) {
                            popUpTo(AppRoutes.HOME) { saveState = false }
                            launchSingleTop = true
                        }
                    }
                )
            }

            composable(AppRoutes.EMERGENCY) {
                EmergencyScreen()
            }

            // Panel según el rol del usuario
            composable(AppRoutes.PANEL) {
                // Todo el historial, para ver los reportes eliminados en el dashboard
                val allHistoryFlow = remember {
                    incidentRepository?.getAllHistory() ?: flowOf(emptyList())
                }
                val allHistory by allHistoryFlow.collectAsState(initial = emptyList())

                if (currentUser != null && isAdmin) {
                    AdminDashboardScreen(
                        allIncidents = homeUiState.incidents,
                        allHistory = allHistory,
                        onOpenDetail = { id -> navController.navigate("incident_detail/$id") },
                        onOpenModeration = { navController.navigate(AppRoutes.ADMIN_INCIDENTS) },
                        onOpenUsers = { navController.navigate(AppRoutes.ADMIN_USERS) }
                    )
                } else if (currentUser != null) {
                    CitizenPanelScreen(
                        currentUser = currentUser,
                        allIncidents = homeUiState.incidents,
                        onOpenDetail = { id -> navController.navigate("incident_detail/$id") },
                        onNavigateToRegister = { 
                            navController.navigate(AppRoutes.INCIDENT) {
                                popUpTo(AppRoutes.HOME) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }

            composable(AppRoutes.LOGIN) {
                LoginScreen(
                    viewModel = loginViewModel,
                    onLoginSuccess = {
                        navController.navigate(AppRoutes.PANEL) {
                            popUpTo(AppRoutes.HOME) { saveState = false }
                            launchSingleTop = true
                        }
                    }
                )
            }

            composable(AppRoutes.SETTINGS) {
                SettingsScreen(
                    deleteAllIncidentsUseCase = deleteAllIncidentsUseCase,
                    currentUser = loginUiState.loggedUser,
                    authRepository = authRepository,
                    incidentRepository = incidentRepository,
                    allIncidents = homeUiState.incidents,
                    onNavigateToAdminUsers = {
                        navController.navigate(AppRoutes.ADMIN_USERS)
                    },
                    onNavigateToAdminIncidents = {
                        navController.navigate(AppRoutes.ADMIN_INCIDENTS)
                    },
                    onLogout = {
                        loginViewModel.logout()
                    }
                )
            }

            composable(AppRoutes.ADMIN_USERS) {
                AdminUsersScreen(
                    authRepository = authRepository,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(AppRoutes.ADMIN_INCIDENTS) {
                AdminIncidentsScreen(
                    allIncidents = homeUiState.incidents,
                    incidentRepository = incidentRepository,
                    adminEmail = currentUser?.email ?: "administrador",
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
