package com.seguridadciudadana.app

import android.content.Context
import android.content.ContextWrapper
import androidx.test.platform.app.InstrumentationRegistry
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.seguridadciudadana.app.data.repository.AuthRepositoryImpl
import com.seguridadciudadana.app.domain.model.UserRole
import com.seguridadciudadana.app.ui.components.ScrollSafeMapView
import com.seguridadciudadana.app.ui.theme.*
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class RequestedFeaturesTest {
    @get:Rule val compose = createComposeRule()
    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    @Test fun registrationIsExplicitAndPersists() = runBlocking {
        val isolated = object : ContextWrapper(context) {
            override fun getSharedPreferences(name: String, mode: Int) = super.getSharedPreferences("test_accounts", mode)
        }
        isolated.getSharedPreferences("accounts", Context.MODE_PRIVATE).edit().clear().commit()
        try {
            val repo = AuthRepositoryImpl(isolated)
            assertTrue(repo.login("new@example.com", "secret123", true).isFailure)
            assertTrue(repo.registerUser("", "bad", "123", UserRole.CITIZEN).isFailure)
            assertTrue(repo.registerUser("Vecino", "new@example.com", "secret123", UserRole.CITIZEN).isSuccess)
            assertTrue(repo.registerUser("Duplicado", " NEW@example.com ", "secret123", UserRole.CITIZEN).isFailure)
            assertFalse(repo.registeredUsers.value.last().passwordHash.contains("secret123"))
            val restored = AuthRepositoryImpl(isolated)
            assertTrue(restored.login("new@example.com", "wrong", true).isFailure)
            assertTrue(restored.login("new@example.com", "secret123", false).isFailure)
            assertEquals(UserRole.CITIZEN, restored.login("new@example.com", "secret123", true).getOrThrow().role)
        } finally { isolated.getSharedPreferences("accounts", 0).edit().clear().commit() }
    }

    @Test fun registrationFormCreatesCitizenAndNavigates() {
        val isolated = object : ContextWrapper(context) {
            override fun getSharedPreferences(name: String, mode: Int) = super.getSharedPreferences("test_registration_ui", mode)
        }
        isolated.getSharedPreferences("accounts", 0).edit().clear().commit()
        val repo = AuthRepositoryImpl(isolated)
        val viewModel = com.seguridadciudadana.app.ui.auth.LoginViewModel(repo)
        var navigated = false
        compose.setContent {
            SeguridadCiudadanaTheme {
                com.seguridadciudadana.app.ui.auth.LoginScreen(viewModel) { navigated = true }
            }
        }
        try {
            compose.onNodeWithText("¿No tienes cuenta? Regístrate").performScrollTo().performClick()
            compose.onNodeWithText("Nombre completo").performScrollTo().performTextInput("Vecina Prueba")
            compose.onNodeWithText("Correo Electrónico").performScrollTo().performTextInput("vecina@example.com")
            compose.onNodeWithText("Contraseña").performScrollTo().performTextInput("secret123")
            compose.onNodeWithText("Confirmar contraseña").performScrollTo().performTextInput("secret123")
            compose.onNode(isToggleable()).performScrollTo().performClick()
            compose.onNodeWithText("Registrarme").performScrollTo().performClick()
            compose.waitUntil(10000) { navigated }
            compose.runOnIdle { assertEquals("vecina@example.com", repo.currentUser.value?.email) }
        } finally { isolated.getSharedPreferences("accounts", 0).edit().clear().commit() }
    }

    @Test fun themeSwitchUpdatesColorsAndPersists() {
        val prefs = context.getSharedPreferences("appearance", 0)
        val previous = prefs.getAll()["dark"] as? Boolean
        prefs.edit().putBoolean("dark", false).commit()
        lateinit var preference: ThemePreference
        var surface = SurfaceLight
        compose.setContent {
            SeguridadCiudadanaTheme {
                val current = LocalThemePreference.current
                val color = MaterialTheme.colorScheme.surface
                SideEffect { preference = current; surface = color }
            }
        }
        try {
            compose.runOnIdle { assertEquals(SurfaceLight, surface); preference.setDark(true) }
            compose.runOnIdle { assertEquals(SurfaceDark, surface); assertTrue(prefs.getBoolean("dark", false)); preference.setDark(false) }
            compose.runOnIdle { assertEquals(SurfaceLight, surface) }
        } finally {
            if (previous == null) prefs.edit().remove("dark").commit() else prefs.edit().putBoolean("dark", previous).commit()
        }
    }

    @Test fun mapGesturesDoNotScrollPageButOutsideGesturesDo() {
        lateinit var scroll: androidx.compose.foundation.ScrollState
        lateinit var map: ScrollSafeMapView
        compose.setContent {
            scroll = rememberScrollState()
            Column(Modifier.fillMaxSize().verticalScroll(scroll)) {
                AndroidView(factory = {
                    org.maplibre.android.MapLibre.getInstance(it)
                    ScrollSafeMapView(it).also { view -> map = view; view.onCreate(android.os.Bundle()); view.onStart(); view.onResume() }
                }, modifier = Modifier.fillMaxWidth().height(240.dp).testTag("map"))
                Box(Modifier.fillMaxWidth().height(200.dp).testTag("outside"))
                Spacer(Modifier.height(1400.dp))
            }
        }
        try {
            compose.onNodeWithTag("map").performTouchInput { swipeUp() }
            compose.runOnIdle { assertEquals(0, scroll.value) }
            compose.onNodeWithTag("outside").performTouchInput { swipeUp() }
            compose.runOnIdle { assertTrue(scroll.value > 0) }
        } finally { compose.runOnIdle { map.onPause(); map.onStop(); map.onDestroy() } }
    }
}
