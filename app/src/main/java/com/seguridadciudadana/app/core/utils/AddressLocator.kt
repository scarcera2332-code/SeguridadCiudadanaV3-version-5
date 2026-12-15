package com.seguridadciudadana.app.core.utils

import android.content.Context
import android.location.Geocoder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale

// BUSCAR UNA DIRECCIÓN EN EL MAPA
// Convierte un texto como "Jr. Loreto 250, Puerto Maldonado" en coordenadas
// (latitud y longitud) para marcar el reporte en su zona del mapa.
//
// Usa Geocoder, que ya viene en Android (no hace falta instalar nada).
// Necesita internet: el texto de la dirección se envía al servicio de
// ubicación del teléfono (Google). Solo se envía la dirección del hecho,
// nunca el nombre ni el correo de quien reporta (Ley 29733, art. 7).
object AddressLocator {

    // Resultado: un par (latitud, longitud), o null si no se encontró
    suspend fun find(context: Context, address: String): Pair<Double, Double>? {
        // Algunos teléfonos o emuladores no tienen este servicio
        if (!Geocoder.isPresent()) return null

        // withContext(Dispatchers.IO): la búsqueda va por internet y puede tardar,
        // así que se hace fuera del hilo principal para no congelar la pantalla.
        return withContext(Dispatchers.IO) {
            try {
                val geocoder = Geocoder(context, Locale.forLanguageTag("es-PE"))
                @Suppress("DEPRECATION")
                val results = geocoder.getFromLocationName(address, 1)
                val first = results?.firstOrNull()
                if (first != null) Pair(first.latitude, first.longitude) else null
            } catch (e: Exception) {
                null    // sin internet o error del servicio: no se encontró
            }
        }
    }
}
