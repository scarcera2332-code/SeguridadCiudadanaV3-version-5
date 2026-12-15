package com.seguridadciudadana.app.ui.incident

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.os.Bundle
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.seguridadciudadana.app.core.constants.AppConstants
import com.seguridadciudadana.app.domain.model.EntityKind
import com.seguridadciudadana.app.domain.model.SimulatedDispatch
import com.seguridadciudadana.app.ui.components.AppButton
import com.seguridadciudadana.app.ui.components.ScrollSafeMapView
import org.maplibre.android.MapLibre
import org.maplibre.android.annotations.IconFactory
import org.maplibre.android.annotations.MarkerOptions
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.geometry.LatLngBounds
import org.maplibre.android.maps.Style

@Composable
fun DispatchReceiptScreen(dispatch: SimulatedDispatch, onNewReport: () -> Unit) {
    var showNotice by rememberSaveable(dispatch) { mutableStateOf(true) }
    Scaffold { padding ->
        Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text("Reporte registrado", style = MaterialTheme.typography.headlineSmall)
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Comunicación simulada", style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer)
                    Text(dispatch.message, color = MaterialTheme.colorScheme.onPrimaryContainer)
                }
            }
            Text("Entidades correspondientes al caso", style = MaterialTheme.typography.titleMedium)
            Text("${dispatch.category} → ${dispatch.nearest.entity.kind.label}")
            DispatchMap(dispatch)
            Text("Ubicaciones y entidades ficticias. El borde dorado identifica la entidad seleccionada; el pin marca tu reporte.",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            dispatch.candidates.forEachIndexed { index, candidate ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp)) {
                        Text(if (index == 0) "Destino simulado · ${candidate.entity.name}" else candidate.entity.name,
                            style = MaterialTheme.typography.titleSmall)
                        Text("${candidate.distanceLabel} del reporte · distancia en línea recta")
                    }
                }
            }
            Text("Puedes consultar la derivación simulada en el detalle de tu reporte desde Mi panel.")
            AppButton("Registrar otro incidente", onClick = onNewReport)
        }
    }
    if (showNotice) {
        AlertDialog(onDismissRequest = { showNotice = false },
            title = { Text("Notificación de simulación") },
            text = { Text(dispatch.message) },
            confirmButton = { TextButton(onClick = { showNotice = false }) { Text("Ver entidades en el mapa") } })
    }
}

@Suppress("DEPRECATION")
@Composable
private fun DispatchMap(dispatch: SimulatedDispatch) {
    val context = LocalContext.current
    val owner = LocalLifecycleOwner.current
    val mapView = remember(dispatch) {
        MapLibre.getInstance(context)
        ScrollSafeMapView(context).apply {
            onCreate(Bundle())
            getMapAsync { map ->
                map.setStyle(Style.Builder().fromJson(AppConstants.OSM_STYLE_JSON))
                val point = LatLng(dispatch.latitude, dispatch.longitude)
                map.addMarker(MarkerOptions().position(point).title("Ubicación del reporte").snippet(dispatch.category))
                val bounds = LatLngBounds.Builder().include(point)
                dispatch.candidates.forEachIndexed { index, candidate ->
                    val entity = candidate.entity
                    val location = LatLng(entity.latitude, entity.longitude)
                    bounds.include(location)
                    map.addMarker(MarkerOptions().position(location).title(entity.name)
                        .snippet(if (index == 0) "Destino simulado · ${candidate.distanceLabel}" else "Alternativa · ${candidate.distanceLabel}")
                        .icon(IconFactory.getInstance(context).fromBitmap(entityIcon(entity.kind, index == 0))))
                }
                post { map.moveCamera(CameraUpdateFactory.newLatLngBounds(bounds.build(), 64)) }
            }
        }
    }
    DisposableEffect(mapView, owner) {
        if (owner.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) mapView.onStart()
        if (owner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) mapView.onResume()
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> mapView.onStart()
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                Lifecycle.Event.ON_STOP -> mapView.onStop()
                else -> Unit
            }
        }
        owner.lifecycle.addObserver(observer)
        onDispose {
            owner.lifecycle.removeObserver(observer)
            mapView.onPause()
            mapView.onStop()
            mapView.onDestroy()
        }
    }
    AndroidView(factory = { mapView }, modifier = Modifier.fillMaxWidth().height(320.dp).testTag("dispatch-map"))
}

/** Hospital cross, police shield, municipal building, patrol car and support person. */
internal fun entityIcon(kind: EntityKind, selected: Boolean): Bitmap {
    val bitmap = Bitmap.createBitmap(72, 80, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    paint.color = if (selected) 0xFFFFC107.toInt() else android.graphics.Color.WHITE
    canvas.drawCircle(36f, 36f, 35f, paint)
    paint.color = kind.color
    canvas.drawCircle(36f, 36f, 29f, paint)
    canvas.drawPath(Path().apply { moveTo(26f, 59f); lineTo(36f, 79f); lineTo(46f, 59f); close() }, paint)
    paint.color = android.graphics.Color.WHITE
    when (kind) {
        EntityKind.HOSPITAL -> {
            canvas.drawRect(30f, 17f, 42f, 55f, paint)
            canvas.drawRect(17f, 30f, 55f, 42f, paint)
        }
        EntityKind.POLICE -> {
            canvas.drawPath(Path().apply {
                moveTo(19f, 20f); lineTo(36f, 15f); lineTo(53f, 20f); lineTo(50f, 43f)
                lineTo(36f, 57f); lineTo(22f, 43f); close()
            }, paint)
            paint.color = kind.color; paint.textSize = 15f; paint.textAlign = Paint.Align.CENTER; paint.isFakeBoldText = true
            canvas.drawText("PNP", 36f, 39f, paint)
        }
        EntityKind.MUNICIPALITY -> {
            canvas.drawPath(Path().apply { moveTo(15f, 28f); lineTo(36f, 14f); lineTo(57f, 28f); close() }, paint)
            listOf(20f, 33f, 46f).forEach { x -> canvas.drawRect(x, 31f, x + 6f, 50f, paint) }
            canvas.drawRect(15f, 52f, 57f, 57f, paint)
        }
        EntityKind.SECURITY -> {
            canvas.drawRoundRect(16f, 30f, 56f, 48f, 4f, 4f, paint)
            canvas.drawRect(24f, 22f, 48f, 33f, paint)
            canvas.drawCircle(24f, 50f, 5f, paint); canvas.drawCircle(48f, 50f, 5f, paint)
            canvas.drawRect(31f, 16f, 41f, 20f, paint)
        }
        EntityKind.SUPPORT -> {
            canvas.drawCircle(36f, 24f, 9f, paint)
            canvas.drawRoundRect(21f, 36f, 51f, 56f, 10f, 10f, paint)
        }
    }
    return bitmap
}
