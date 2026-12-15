package com.seguridadciudadana.app.ui.emergency

import android.content.Intent
import android.net.Uri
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
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.seguridadciudadana.app.ui.theme.ElectricBlue
import com.seguridadciudadana.app.ui.theme.EmergencyRed
import com.seguridadciudadana.app.ui.theme.EmergencyRedContainer
import com.seguridadciudadana.app.ui.theme.EmergencyRedDark
import com.seguridadciudadana.app.ui.theme.NavyBlueDark
import com.seguridadciudadana.app.ui.theme.SurfaceLight
import com.seguridadciudadana.app.ui.theme.WhitePure

@Composable
fun EmergencyScreen() {

    val context = LocalContext.current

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

            // Header Banner Emergencias
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(8.dp, RoundedCornerShape(24.dp)),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            brush = Brush.horizontalGradient(
                                colors = listOf(EmergencyRedDark, EmergencyRed, NavyBlueDark)
                            )
                        )
                        .padding(22.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = WhitePure.copy(alpha = 0.2f),
                                modifier = Modifier.size(44.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.Phone,
                                        contentDescription = null,
                                        tint = WhitePure,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }

                            Column {
                                Text(
                                    text = "Líneas de Emergencia",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = WhitePure
                                )
                                Text(
                                    text = "Centrales Oficiales 24/7 • Perú",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = WhitePure.copy(alpha = 0.8f)
                                )
                            }
                        }

                        Text(
                            text = "Accede directamente a las entidades de socorro ante peligros inmediatos.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = WhitePure.copy(alpha = 0.9f)
                        )
                    }
                }
            }

            EmergencyCard(
                title = "Policía Nacional del Perú (PNP)",
                description = "Central de emergencias y seguridad ciudadana",
                number = "105",
                buttonText = "Llamar a la Policía (105)",
                onClick = {
                    dialNumber(context, "105")
                }
            )

            EmergencyCard(
                title = "Cuerpo General de Bomberos",
                description = "Atención de incendios, rescate y emergencias",
                number = "116",
                buttonText = "Llamar a Bomberos (116)",
                onClick = {
                    dialNumber(context, "116")
                }
            )

            EmergencyCard(
                title = "SAMU - Urgencias Médicas",
                description = "Sistema de Atención Médica de Urgencia",
                number = "106",
                buttonText = "Llamar al SAMU (106)",
                onClick = {
                    dialNumber(context, "106")
                }
            )

            EmergencyCard(
                title = "Línea 100 (MIMP)",
                description = "Violencia familiar, contra la mujer o sexual. Gratuita y confidencial, 24 horas",
                number = "100",
                buttonText = "Llamar a la Línea 100",
                onClick = {
                    dialNumber(context, "100")
                }
            )

            EmergencyCard(
                title = "Policía de Carreteras",
                description = "Emergencias en vías nacionales y carreteras",
                number = "110",
                buttonText = "Llamar al 110",
                onClick = {
                    dialNumber(context, "110")
                }
            )

            RecommendationCard(
                title = "Serenazgo municipal",
                recommendation = "Cada municipalidad tiene su propio número de Serenazgo. Consúltalo en la " +
                    "página oficial de tu municipalidad (gob.pe) o en la comisaría de tu sector."
            )

            Text(
                text = "¿Qué puedo hacer como ciudadano?",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 8.dp)
            )

            RecommendationCard(
                title = "Sí puedes",
                recommendation = "• Llamar al 105 y dar datos exactos del lugar.\n" +
                    "• Reportar en esta app y hacer seguimiento en \"Mi panel\".\n" +
                    "• Arrestar a una persona SOLO si la sorprendes cometiendo un delito (flagrancia), " +
                    "y entregarla de inmediato a la Policía (Código Procesal Penal, art. 260).\n" +
                    "• Integrarte a una Junta Vecinal en tu comisaría (Ley 27933, art. 20)."
            )

            RecommendationCard(
                title = "No debes",
                recommendation = "• Encerrar o retener a alguien en una casa o local: la ley lo prohíbe (art. 260).\n" +
                    "• Golpear o \"hacer justicia\" por tu cuenta: puedes cometer un delito.\n" +
                    "• Publicar nombres o fotos de sospechosos: podrías acusar a un inocente.\n" +
                    "• Reportar hechos falsos: es delito, hasta 3 años de cárcel (Código Penal, art. 402).\n" +
                    "• Ponerte en riesgo: tu vida vale más que tus pertenencias."
            )

            Text(
                text = "Recomendaciones de Seguridad",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 8.dp)
            )

            RecommendationCard(
                title = "Ante un asalto o robo",
                recommendation = "Mantén la calma, no opongas resistencia física y memoriza rasgos característicos del sospechoso y dirección de huida."
            )

            RecommendationCard(
                title = "Ante una emergencia médica",
                recommendation = "Llama de inmediato al SAMU (106) o Bomberos (116). Indica la dirección exacta con referencias visibles."
            )

            RecommendationCard(
                title = "Uso responsable de líneas de auxilio",
                recommendation = "Utiliza las líneas de emergencia únicamente ante situaciones reales de peligro. Evita realizar llamadas falsas."
            )

            Text(
                text = "Nota: Al pulsar cualquier botón se abrirá el marcador de tu teléfono para que confirmes la llamada de forma segura.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 12.dp)
            )
        }
    }
}

private fun dialNumber(context: android.content.Context, phoneNumber: String) {
    val intent = Intent(
        Intent.ACTION_DIAL,
        Uri.parse("tel:$phoneNumber")
    )
    try {
        context.startActivity(intent)
    } catch (e: Exception) {
        android.widget.Toast.makeText(
            context,
            "No hay app de teléfono. Marca $phoneNumber manualmente.",
            android.widget.Toast.LENGTH_LONG
        ).show()
    }
}

@Composable
private fun EmergencyCard(
    title: String,
    description: String,
    number: String,
    buttonText: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 3.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier.padding(start = 12.dp)
                ) {
                    Text(
                        text = number,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }
            }

            Button(
                onClick = onClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = EmergencyRed,
                    contentColor = WhitePure
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Phone,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = buttonText,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Composable
private fun RecommendationCard(
    title: String,
    recommendation: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold
                )
            }

            Text(
                text = recommendation,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
