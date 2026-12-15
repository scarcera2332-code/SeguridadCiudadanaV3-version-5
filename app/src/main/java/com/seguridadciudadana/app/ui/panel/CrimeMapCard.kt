package com.seguridadciudadana.app.ui.panel

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.os.Bundle
import android.view.ViewGroup
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.seguridadciudadana.app.core.constants.AppConstants
import com.seguridadciudadana.app.domain.model.Incident
import com.seguridadciudadana.app.ui.theme.PrimaryBlue
import com.seguridadciudadana.app.ui.theme.TextSecondary
import com.seguridadciudadana.app.ui.theme.WhitePure
import org.maplibre.android.MapLibre
import org.maplibre.android.annotations.IconFactory
import org.maplibre.android.annotations.MarkerOptions
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style
import org.maplibre.android.style.expressions.Expression.heatmapDensity
import org.maplibre.android.style.expressions.Expression.interpolate
import org.maplibre.android.style.expressions.Expression.linear
import org.maplibre.android.style.expressions.Expression.rgb
import org.maplibre.android.style.expressions.Expression.rgba
import org.maplibre.android.style.expressions.Expression.stop
import org.maplibre.android.style.layers.HeatmapLayer
import org.maplibre.android.style.layers.Property
import org.maplibre.android.style.layers.PropertyFactory.heatmapColor
import org.maplibre.android.style.layers.PropertyFactory.heatmapIntensity
import org.maplibre.android.style.layers.PropertyFactory.heatmapOpacity
import org.maplibre.android.style.layers.PropertyFactory.heatmapRadius
import org.maplibre.android.style.layers.PropertyFactory.visibility
import org.maplibre.android.style.sources.GeoJsonSource
import org.maplibre.geojson.Feature
import org.maplibre.geojson.FeatureCollection
import org.maplibre.geojson.Point

// MAPA DEL DELITO
// Muestra en el mapa los incidentes filtrados, para ver en qué zonas se
// concentran. Es información para el Comité Distrital (CODISEC),
// Ley 27933 art. 17.6 lit. g.
//
// Tiene dos vistas:
//  - "Mapa de calor": manchas amarillas, naranjas y rojas. Mientras más
//    reportes hay juntos en una zona, más roja se ve.
//  - "Puntos": un círculo de color por cada incidente, según su categoría.

private const val VIEW_POINTS = "Puntos"
private const val VIEW_HEAT = "Mapa de calor"

// Nombres internos de la fuente de datos y de la capa de calor en el mapa
private const val HEAT_SOURCE_ID = "fuente-incidentes"
private const val HEAT_LAYER_ID = "capa-calor"

// Color de cada categoría (como número de color de Android: 0xAARRGGBB)
fun categoryColor(category: String): Int = when (category) {
    "Robo / Hurto" -> 0xFFC62828.toInt()                 // rojo
    "Vía Pública / Semáforo" -> 0xFFF9A825.toInt()       // amarillo
    "Tránsito / Accidente" -> 0xFFEF6C00.toInt()         // naranja
    "Violencia / Agresión" -> 0xFF6A1B9A.toInt()         // morado
    "Sospechoso / Perturbación" -> 0xFF1565C0.toInt()    // azul
    AppConstants.SENSITIVE_CATEGORY -> 0xFFAD1457.toInt() // fucsia
    else -> 0xFF616161.toInt()                            // gris (Otros)
}

// Dibuja un círculo de color para usarlo como marcador en el mapa
private fun circleBitmap(color: Int): Bitmap {
    val size = 44
    val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    paint.color = android.graphics.Color.WHITE           // borde blanco
    canvas.drawCircle(size / 2f, size / 2f, size / 2f, paint)
    paint.color = color                                   // relleno del color de la categoría
    canvas.drawCircle(size / 2f, size / 2f, size / 2f - 5, paint)
    return bitmap
}

// Convierte la lista de incidentes en puntos geográficos (formato GeoJSON),
// que es lo que necesita la capa de calor
private fun toFeatureCollection(incidents: List<Incident>): FeatureCollection {
    val features = incidents.mapNotNull { incident ->
        val lat = incident.latitude ?: return@mapNotNull null
        val lng = incident.longitude ?: return@mapNotNull null
        Feature.fromGeometry(Point.fromLngLat(lng, lat))   // ojo: primero longitud, luego latitud
    }
    return FeatureCollection.fromFeatures(features)
}

// Crea la capa de calor: transparente -> amarillo -> naranja -> rojo
private fun createHeatLayer(): HeatmapLayer {
    return HeatmapLayer(HEAT_LAYER_ID, HEAT_SOURCE_ID).withProperties(
        heatmapColor(
            interpolate(
                linear(), heatmapDensity(),
                stop(0.0, rgba(255, 255, 0, 0)),     // sin reportes: transparente
                stop(0.2, rgb(255, 255, 0)),         // pocos: amarillo
                stop(0.5, rgb(255, 165, 0)),         // varios: naranja
                stop(1.0, rgb(255, 0, 0))            // muchos: rojo
            )
        ),
        heatmapRadius(45f),       // tamaño de cada mancha (en píxeles)
        heatmapIntensity(1.2f),   // qué tan rápido se vuelve rojo
        heatmapOpacity(0.75f)     // un poco transparente para ver las calles
    )
}

@Suppress("DEPRECATION")
@Composable
fun CrimeMapCard(incidents: List<Incident>) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    // Vista elegida: mapa de calor o puntos
    var viewMode by remember { mutableStateOf(VIEW_HEAT) }

    // Se crea el mapa una sola vez
    val mapView = remember {
        MapLibre.getInstance(context)
        com.seguridadciudadana.app.ui.components.ScrollSafeMapView(context).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            onCreate(Bundle())
            getMapAsync { map ->
                map.setStyle(Style.Builder().fromJson(AppConstants.OSM_STYLE_JSON)) { style ->
                    // Cuando el estilo termina de cargar, se agregan la fuente y la capa de calor
                    style.addSource(GeoJsonSource(HEAT_SOURCE_ID))
                    style.addLayer(createHeatLayer())
                }
                map.cameraPosition = CameraPosition.Builder()
                    .target(LatLng(AppConstants.DEFAULT_MAP_LATITUDE, AppConstants.DEFAULT_MAP_LONGITUDE))
                    .zoom(13.0)
                    .build()
            }
        }
    }

    // Cada vez que cambian los incidentes (filtros) o la vista, se redibuja el mapa
    mapView.getMapAsync { map ->
        map.getStyle { style ->
            // 1) Datos de la capa de calor
            style.getSourceAs<GeoJsonSource>(HEAT_SOURCE_ID)?.setGeoJson(toFeatureCollection(incidents))

            // 2) Mostrar u ocultar la capa de calor
            style.getLayer(HEAT_LAYER_ID)?.setProperties(
                visibility(if (viewMode == VIEW_HEAT) Property.VISIBLE else Property.NONE)
            )

            // 3) Puntos de colores (solo en la vista "Puntos")
            map.clear()
            if (viewMode == VIEW_POINTS) {
                val iconFactory = IconFactory.getInstance(context)
                incidents.forEach { incident ->
                    val lat = incident.latitude ?: return@forEach      // sin coordenadas: no se dibuja
                    val lng = incident.longitude ?: return@forEach
                    map.addMarker(
                        MarkerOptions()
                            .position(LatLng(lat, lng))
                            .title(incident.title)
                            .snippet("${incident.category} • ${incident.status}")
                            .icon(iconFactory.fromBitmap(circleBitmap(categoryColor(incident.category))))
                    )
                }
            }
        }
    }

    // El mapa necesita saber cuándo la pantalla se abre, pausa o cierra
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
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    SectionCard(title = "Mapa del Delito") {
        // Selector de vista
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(VIEW_HEAT, VIEW_POINTS).forEach { option ->
                FilterChip(
                    selected = viewMode == option,
                    onClick = { viewMode = option },
                    label = { Text(option) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = PrimaryBlue,
                        selectedLabelColor = WhitePure
                    )
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp)
                .clip(RoundedCornerShape(14.dp))
        ) {
            AndroidView(factory = { mapView }, modifier = Modifier.fillMaxSize())
        }

        if (incidents.isEmpty()) {
            Text(
                "No hay incidentes con los filtros elegidos.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (viewMode == VIEW_HEAT) {
            // Leyenda del mapa de calor: barra de colores de "menos" a "más" reportes
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(12.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(0xFFFFFF00), Color(0xFFFFA500), Color(0xFFFF0000))
                        )
                    )
            )
            Row(modifier = Modifier.fillMaxWidth()) {
                Text("Menos reportes", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
                Text("Más reportes", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            // Leyenda de los puntos: solo las categorías que aparecen en el mapa
            incidents.map { it.category }.distinct().forEach { category ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .background(Color(categoryColor(category)), CircleShape)
                    )
                    val count = incidents.count { it.category == category }
                    Text(text = "$category ($count)", style = MaterialTheme.typography.bodySmall)
                }
            }
            Text(
                text = "Toca un punto para ver el título y el estado.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
