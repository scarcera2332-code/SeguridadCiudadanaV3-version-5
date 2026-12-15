package com.seguridadciudadana.app.domain.model

import kotlin.math.*
import java.util.Locale

enum class EntityKind(val label: String, val symbol: String, val color: Int) {
    HOSPITAL("Hospital", "+", 0xFFC62828.toInt()),
    POLICE("Comisaría", "PNP", 0xFF1565C0.toInt()),
    MUNICIPALITY("Servicios municipales", "M", 0xFF6A1B9A.toInt()),
    SECURITY("Serenazgo", "S", 0xFF00695C.toInt()),
    SUPPORT("Centro de atención y protección", "C", 0xFFAD1457.toInt())
}

data class DemoEntity(val name: String, val kind: EntityKind, val latitude: Double, val longitude: Double)
data class EntityDistance(val entity: DemoEntity, val kilometers: Double) {
    val distanceLabel: String get() = String.format(Locale("es", "PE"), "%.2f km", kilometers)
}

data class SimulatedDispatch(
    val category: String,
    val latitude: Double,
    val longitude: Double,
    val candidates: List<EntityDistance>
) {
    val nearest: EntityDistance get() = candidates.first()
    val message: String get() = "Comunicación simulada con ${nearest.entity.name}, por el caso «$category». " +
        "Es la entidad de ese tipo más cercana al punto reportado dentro del directorio de demostración " +
        "(${nearest.distanceLabel} en línea recta). No se realizó ninguna comunicación real."
}

/** Offline demonstration directory. These names and facility coordinates are fictional. */
object DispatchSimulator {
    fun kindFor(category: String): EntityKind = when (category) {
        "Tránsito / Accidente" -> EntityKind.HOSPITAL
        "Robo / Hurto", "Violencia / Agresión" -> EntityKind.POLICE
        "Vía Pública / Semáforo", "Otros" -> EntityKind.MUNICIPALITY
        "Sospechoso / Perturbación" -> EntityKind.SECURITY
        "Violencia familiar / sexual" -> EntityKind.SUPPORT
        else -> EntityKind.MUNICIPALITY
    }

    private data class DemoCity(val name: String, val lat: Double, val lon: Double)
    private val cities = listOf(
        DemoCity("Puerto Maldonado", -12.5933, -69.1891),
        DemoCity("Mazuko", -13.101, -70.371),
        DemoCity("Las Piedras", -12.272, -69.153),
        DemoCity("Laberinto", -12.718, -69.587),
        DemoCity("Iñapari", -10.946, -69.576),
        DemoCity("Iberia", -11.409, -69.488),
        DemoCity("Salvación", -12.837, -71.365),
        DemoCity("Cusco", -13.532, -71.967),
        DemoCity("Lima", -12.046, -77.043),
        DemoCity("Arequipa", -16.399, -71.536),
        DemoCity("Puno", -15.840, -70.021),
        DemoCity("Tacna", -18.014, -70.253)
    )
    val directory: List<DemoEntity> = cities.flatMap { city ->
        EntityKind.entries.flatMap { kind ->
            listOf("Norte", "Centro", "Sur").mapIndexed { index, sector ->
                DemoEntity("${kind.label} $sector · ${city.name} (demo)", kind,
                    city.lat + (index - 1) * 0.015 + kind.ordinal * 0.001,
                    city.lon + (index - 1) * 0.009 - kind.ordinal * 0.002)
            }
        }
    }

    fun simulate(category: String, latitude: Double, longitude: Double): SimulatedDispatch {
        require(latitude.isFinite() && latitude in -90.0..90.0 && longitude.isFinite() && longitude in -180.0..180.0) {
            "Selecciona una ubicación válida en el mapa."
        }
        val matches = directory.filter { it.kind == kindFor(category) }
            .map { EntityDistance(it, distanceKm(latitude, longitude, it.latitude, it.longitude)) }
            .sortedBy { it.kilometers }.take(3)
        return SimulatedDispatch(category, latitude, longitude, matches)
    }

    fun distanceKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2).pow(2) + cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLon / 2).pow(2)
        return 6371.0 * 2 * asin(sqrt(a.coerceIn(0.0, 1.0)))
    }
}
