package com.seguridadciudadana.app.core.constants

object AppConstants {

    const val APP_NAME = "Seguridad Ciudadana"

    const val DATABASE_NAME = "seguridad_ciudadana_db"

    const val DEFAULT_INCIDENT_STATUS = "PENDIENTE"

    const val DATE_FORMAT = "dd/MM/yyyy"

    const val TIME_FORMAT = "HH:mm"

    // Configuración de MapLibre y OpenStreetMap (Referencia: Puerto Maldonado, Madre de Dios, Perú)
    const val MAP_STYLE_URL = "https://demotiles.maplibre.org/style.json"
    const val DEFAULT_MAP_LATITUDE = -12.5933
    const val DEFAULT_MAP_LONGITUDE = -69.1891
    const val DEFAULT_MAP_ZOOM = 14.0

    // Categoría sensible: casos de violencia familiar o sexual.
    // Son datos sensibles (Ley 29733, art. 2 num. 5), por eso NO se muestran a la comunidad.
    const val SENSITIVE_CATEGORY = "Violencia familiar / sexual"

    val CATEGORIES = listOf(
        "Robo / Hurto",
        "Vía Pública / Semáforo",
        "Tránsito / Accidente",
        "Violencia / Agresión",
        "Sospechoso / Perturbación",
        SENSITIVE_CATEGORY,
        "Otros"
    )

    // Estados del reporte (seguimiento y rendición de cuentas, Ley 27933 art. 3-A lit. p).
    const val STATUS_PENDING = "PENDIENTE"
    const val STATUS_IN_PROGRESS = "EN PROCESO"
    const val STATUS_DONE = "ATENDIDO"
    const val STATUS_REJECTED = "RECHAZADO"

    val STATUSES = listOf(STATUS_PENDING, STATUS_IN_PROGRESS, STATUS_DONE, STATUS_REJECTED)

    // Entidades a las que se puede derivar un caso: la seguridad ciudadana es una
    // acción multisectorial del Estado (Ley 27933, art. 2).
    val ENTITIES = listOf(
        "Policía Nacional del Perú (PNP)",
        "Serenazgo municipal",
        "Bomberos (CGBVP)",
        "SAMU / Salud",
        "Centro Emergencia Mujer / Línea 100",
        "Municipalidad (vías, alumbrado, semáforos)"
    )

    // Devuelve true si el incidente puede verse en las listas públicas de la comunidad.
    fun isPublic(category: String): Boolean = category != SENSITIVE_CATEGORY

    val DEPARTMENTS = listOf(
        "Madre de Dios",
        "Cusco",
        "Lima",
        "Arequipa",
        "Puno",
        "Tacna"
    )

    val CITIES_MADRE_DE_DIOS = listOf(
        "Puerto Maldonado (Tambopata)",
        "Inambari (Mazuko)",
        "Las Piedras",
        "Laberinto",
        "Iñapari (Tahuamanu)",
        "Iberia",
        "Manu / Salvación"
    )

    val OSM_STYLE_JSON = """
    {
      "version": 8,
      "sources": {
        "osm": {
          "type": "raster",
          "tiles": ["https://tile.openstreetmap.org/{z}/{x}/{y}.png"],
          "tileSize": 256,
          "attribution": "© OpenStreetMap contributors"
        }
      },
      "layers": [
        {
          "id": "osm-layer",
          "type": "raster",
          "source": "osm",
          "minzoom": 0,
          "maxzoom": 19
        }
      ]
    }
    """.trimIndent()
}
