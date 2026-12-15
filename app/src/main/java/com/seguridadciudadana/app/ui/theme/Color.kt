package com.seguridadciudadana.app.ui.theme

import androidx.compose.ui.graphics.Color

// Paleta Oficial Identidad Visual
val NavyBlue = Color(0xFF0F172A)         // Azul marino: #0F172A
val PrimaryBlue = Color(0xFF2563EB)      // Azul principal: #2563EB
val SecondaryBlue = Color(0xFF3B82F6)    // Azul secundario: #3B82F6
val BackgroundLight = Color(0xFFF8FAFC)  // Fondo general: #F8FAFC
val SurfaceLight = Color(0xFFFFFFFF)     // Tarjetas: #FFFFFF
val TextPrimary = Color(0xFF0F172A)      // Texto principal: #0F172A
val TextSecondary = Color(0xFF64748B)    // Texto secundario: #64748B

// Contenedores y Bordes
val SurfaceVariantLight = Color(0xFFF1F5F9)
val BorderLight = Color(0xFFE2E8F0)
val PrimaryBlueContainer = Color(0xFFEFF6FF)

// Estados de Incidentes (Especificados)
val StatusPending = Color(0xFFDC2626)      // Estado pendiente: #DC2626
val StatusPendingBg = Color(0xFFFEE2E2)
val StatusPendingText = Color(0xFF991B1B)

val StatusInProgress = Color(0xFFD97706)   // Estado en proceso: #D97706
val StatusInProgressBg = Color(0xFFFEF3C7)
val StatusInProgressText = Color(0xFF92400E)

val StatusResolved = Color(0xFF059669)     // Estado atendido: #059669
val StatusResolvedBg = Color(0xFFD1FAE5)
val StatusResolvedText = Color(0xFF065F46)

val StatusRejected = Color(0xFF64748B)     // Estado rechazado / cerrado
val StatusRejectedBg = Color(0xFFF1F5F9)
val StatusRejectedText = Color(0xFF334155)

// Emergencia y Alertas
val EmergencyRed = Color(0xFFDC2626)
val EmergencyRedContainer = Color(0xFFFEE2E2)
val EmergencyRedDark = Color(0xFF991B1B)

// Modo Oscuro
val BackgroundDark = Color(0xFF0B132B)
val SurfaceDark = Color(0xFF1C2541)
val SurfaceVariantDark = Color(0xFF3A506B)
val TextPrimaryDark = Color(0xFFF8FAFC)
val TextSecondaryDark = Color(0xFFC4CFDF)

// Alias para mantener compatibilidad total en todo el proyecto
val NavyBlueDark = NavyBlue
val NavyBlueMedium = Color(0xFF1E293B)
val NavyBlueLight = SecondaryBlue
val ElectricBlue = PrimaryBlue
val ElectricBlueBright = PrimaryBlue
val ElectricBlueLight = SecondaryBlue
val ElectricBlueContainer = PrimaryBlueContainer
val ElectricBlueGlow = Color(0xFF93C5FD)
val WhitePure = SurfaceLight
val SecondaryOrange = StatusInProgress
val SecondaryOrangeDark = StatusInProgressText
val StatusError = StatusPending
val StatusPendingIcon = StatusPending
val StatusInProgressIcon = StatusInProgress
val StatusResolvedIcon = StatusResolved
val StatusRejectedIcon = StatusRejected
