package com.example.recordatoriosapp

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Update
import androidx.room.Delete
import androidx.room.Query
import androidx.room.OnConflictStrategy
import kotlinx.coroutines.flow.Flow

// Define las operaciones sobre la tabla de recordatorios
@Dao
interface RecordatorioDao {

    // Guarda un recordatorio o reemplaza uno con el mismo ID
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(recordatorio: RecordatorioEntity)

    // Modifica un recordatorio existente
    @Update
    suspend fun actualizar(recordatorio: RecordatorioEntity)

    // Elimina fisicamente un registro
    @Delete
    suspend fun eliminar(recordatorio: RecordatorioEntity)

    // Observa los recordatorios visibles
    @Query("SELECT * FROM recordatorios WHERE eliminado = 0 ORDER BY fechaVencimiento ASC")
    fun obtenerTodos(): Flow<List<RecordatorioEntity>>

    // Busca un recordatorio por su identificador
    @Query("SELECT * FROM recordatorios WHERE id = :id")
    suspend fun buscarPorId(id: Int): RecordatorioEntity?

    // Permite filtrar por estado
    @Query("SELECT * FROM recordatorios WHERE estado = :estado AND eliminado = 0")
    fun filtrarPorEstado(estado: String): Flow<List<RecordatorioEntity>>

    // Recupera las operaciones pendientes de sincronizacion
    @Query("SELECT * FROM recordatorios WHERE sincronizado = 0")
    suspend fun obtenerPendientes(): List<RecordatorioEntity>

    // Marca una eliminacion para sincronizarla despues
    @Query("UPDATE recordatorios SET eliminado = 1, sincronizado = 0, operacionPendiente = 'ELIMINAR' WHERE id = :id")
    suspend fun marcarEliminado(id: Int)

    // Confirma que un recordatorio fue enviado
    @Query("""
        UPDATE recordatorios
        SET sincronizado = 1,
            operacionPendiente = ''
        WHERE id = :id
          AND operacionPendiente = :operacion
          AND sincronizado = 0
    """)
    suspend fun confirmarSincronizacion(
        id: Int,
        operacion: String
    ): Int

}

