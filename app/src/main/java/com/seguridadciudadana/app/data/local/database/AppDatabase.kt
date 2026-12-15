package com.seguridadciudadana.app.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.seguridadciudadana.app.data.local.dao.HistoryDao
import com.seguridadciudadana.app.data.local.dao.IncidentDao
import com.seguridadciudadana.app.data.local.entity.IncidentEntity
import com.seguridadciudadana.app.data.local.entity.IncidentHistoryEntity

@Database(
    entities = [IncidentEntity::class, IncidentHistoryEntity::class],
    // Versión 3: se agregaron reporterEmail, district, assignedEntity y authorityNote
    // Versión 4: se agregó la tabla incident_history (historial de cada reporte)
    version = 4,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun incidentDao(): IncidentDao
    abstract fun historyDao(): HistoryDao

    companion object {
        // Los datos de ejemplo se cargan solo desde HomeViewModel (Puerto Maldonado).
        // Antes también se cargaban aquí datos de Cusco y podían duplicarse.
        fun getPrepopulateCallback(databaseProvider: () -> AppDatabase): RoomDatabase.Callback {
            return object : RoomDatabase.Callback() {}
        }
    }
}
