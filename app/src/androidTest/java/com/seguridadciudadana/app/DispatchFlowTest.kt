package com.seguridadciudadana.app

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.seguridadciudadana.app.domain.model.*
import com.seguridadciudadana.app.domain.repository.IncidentRepository
import com.seguridadciudadana.app.domain.usecase.SaveIncidentUseCase
import com.seguridadciudadana.app.ui.incident.IncidentScreen
import com.seguridadciudadana.app.ui.incident.IncidentViewModel
import com.seguridadciudadana.app.ui.theme.SeguridadCiudadanaTheme
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class DispatchFlowTest {
    @get:Rule val compose = createComposeRule()
    private class Repository : IncidentRepository {
        val gate = CompletableDeferred<Unit>()
        var fail = false
        var saved: Incident? = null
        override suspend fun saveIncident(incident: Incident) {
            gate.await()
            if (fail) error("No se pudo guardar")
            saved = incident
        }
        override fun getAllIncidents() = flowOf(emptyList<Incident>())
        override suspend fun getIncidentById(id: Int): Incident? = saved
        override suspend fun updateIncident(incident: Incident) = Unit
        override suspend fun deleteIncident(incident: Incident) = Unit
        override suspend fun deleteAllIncidents() = Unit
        override suspend fun addHistory(incident: Incident, action: String, actor: String, detail: String) = Unit
        override fun getHistory(incidentId: Int) = flowOf(emptyList<IncidentHistory>())
        override fun getAllHistory() = flowOf(emptyList<IncidentHistory>())
    }
    private fun fill(viewModel: IncidentViewModel) {
        viewModel.onTitleChange("Accidente de prueba")
        viewModel.onDescriptionChange("Descripción de demostración")
        viewModel.onCategoryChange("Tránsito / Accidente")
        viewModel.onAvenueChange("Punto B")
        viewModel.onCoordinatesSelected(-12.580, -69.179)
        viewModel.onTruthAcceptedChange(true)
    }

    @Test fun entitiesAppearOnlyAfterSuccessfulSaveAndDisappearForNewReport() {
        val repository = Repository()
        val viewModel = IncidentViewModel(SaveIncidentUseCase(repository))
        compose.setContent {
            SeguridadCiudadanaTheme {
                IncidentScreen(viewModel, currentUser = User("test@example.com", "Prueba", UserRole.CITIZEN))
            }
        }
        compose.onNodeWithTag("dispatch-map").assertDoesNotExist()
        compose.runOnIdle { fill(viewModel); viewModel.saveIncident("test@example.com") }
        compose.runOnIdle { assertTrue(viewModel.uiState.value.isSaving); assertNull(viewModel.uiState.value.dispatch) }
        compose.onNodeWithTag("dispatch-map").assertDoesNotExist()
        compose.runOnIdle { repository.gate.complete(Unit) }
        compose.waitUntil(10000) { viewModel.uiState.value.isSaved }
        compose.onNodeWithText("Notificación de simulación").assertIsDisplayed()
        compose.onNodeWithText("Ver entidades en el mapa").performClick()
        compose.onNodeWithTag("dispatch-map").performScrollTo().assertIsDisplayed()
        var markerTitles = emptyList<String>()
        androidx.test.espresso.Espresso.onView(androidx.test.espresso.matcher.ViewMatchers.isAssignableFrom(
            com.seguridadciudadana.app.ui.components.ScrollSafeMapView::class.java)).check { view, error ->
            if (error != null) throw error
            (view as com.seguridadciudadana.app.ui.components.ScrollSafeMapView).getMapAsync { map ->
                markerTitles = map.markers.mapNotNull { it.title }
            }
        }
        compose.waitUntil(5000) { markerTitles.size == 4 }
        assertEquals(3, markerTitles.count { it.startsWith("Hospital") })
        compose.runOnIdle {
            val dispatch = requireNotNull(viewModel.uiState.value.dispatch)
            assertEquals(EntityKind.HOSPITAL, dispatch.nearest.entity.kind)
            assertEquals(-12.580, dispatch.latitude, 0.000001)
            assertEquals("SIMULACIÓN: ${dispatch.nearest.entity.name}", repository.saved?.assignedEntity)
            assertTrue(requireNotNull(repository.saved).authorityNote.contains("No se realizó ninguna comunicación real"))
        }
        compose.onNodeWithText("Registrar otro incidente").performScrollTo().performClick()
        compose.onNodeWithTag("dispatch-map").assertDoesNotExist()
        compose.runOnIdle { assertNull(viewModel.uiState.value.dispatch); assertFalse(viewModel.uiState.value.isSaved) }
    }

    @Test fun failedSaveDoesNotClaimCommunicationOrShowEntities() {
        val repository = Repository().apply { fail = true; gate.complete(Unit) }
        val viewModel = IncidentViewModel(SaveIncidentUseCase(repository))
        compose.setContent {
            SeguridadCiudadanaTheme {
                IncidentScreen(viewModel, currentUser = User("test@example.com", "Prueba", UserRole.CITIZEN))
            }
        }
        compose.runOnIdle { fill(viewModel); viewModel.saveIncident("test@example.com") }
        compose.waitUntil(5000) { viewModel.uiState.value.error != null }
        compose.onNodeWithTag("dispatch-map").assertDoesNotExist()
        compose.onNodeWithText("Notificación de simulación").assertDoesNotExist()
        compose.runOnIdle { assertNull(viewModel.uiState.value.dispatch); assertNull(repository.saved) }
    }
}
