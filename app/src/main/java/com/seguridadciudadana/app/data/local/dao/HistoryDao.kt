package com.seguridadciudadana.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.seguridadciudadana.app.data.local.entity.IncidentHistoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface HistoryDao {

    // Guarda un cambio nuevo en el historial
    @Insert
    suspend fun insert(entry: IncidentHistoryEntity)

    // Historial de UN reporte, del más antiguo al más reciente (línea de tiempo)
    @Query("SELECT * FROM incident_history WHERE incidentId = :incidentId ORDER BY date ASC")
    fun getForIncident(incidentId: Int): Flow<List<IncidentHistoryEntity>>

    // Todo el historial, del más reciente al más antiguo (para el administrador)
    @Query("SELECT * FROM incident_history ORDER BY date DESC")
    fun getAll(): Flow<List<IncidentHistoryEntity>>
}
