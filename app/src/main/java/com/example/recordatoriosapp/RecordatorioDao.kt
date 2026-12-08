package com.example.recordatoriosapp

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Update
import androidx.room.Query
import androidx.room.OnConflictStrategy
import kotlinx.coroutines.flow.Flow

// Operaciones sobre la base de datos local
@Dao
interface RecordatorioDao {

    // Inserta un recordatorio sin reemplazar registros existentes
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertar(recordatorio: RecordatorioEntity)

    // Actualiza una entidad previamente validada por el repositorio
    @Update
    suspend fun actualizar(recordatorio: RecordatorioEntity)

    // Elimina un registro del usuario correspondiente
    @Query("""
        DELETE FROM recordatorios
        WHERE id = :id
        AND usuarioUid = :usuarioUid
    """)
    suspend fun eliminar(id: Int, usuarioUid: String)

    // Observa solamente los recordatorios del usuario activo
    @Query("""
        SELECT * FROM recordatorios
        WHERE usuarioUid = :usuarioUid
        AND eliminado = 0
        ORDER BY fechaVencimiento ASC
    """)
    fun obtenerTodos(
        usuarioUid: String
    ): Flow<List<RecordatorioEntity>>

    // Busca un recordatorio perteneciente al usuario
    @Query("""
        SELECT * FROM recordatorios
        WHERE id = :id
        AND usuarioUid = :usuarioUid
    """)
    suspend fun buscarPorId(
        id: Int,
        usuarioUid: String
    ): RecordatorioEntity?

    // Busca un recordatorio por su identificador remoto
    @Query("""
        SELECT * FROM recordatorios
        WHERE idRemoto = :idRemoto
        AND usuarioUid = :usuarioUid
    """)
    suspend fun buscarPorIdRemoto(
        idRemoto: String,
        usuarioUid: String
    ): RecordatorioEntity?

    // Filtra los recordatorios por estado y usuario
    @Query("""
        SELECT * FROM recordatorios
        WHERE estado = :estado
        AND usuarioUid = :usuarioUid
        AND eliminado = 0
    """)
    fun filtrarPorEstado(
        estado: String,
        usuarioUid: String
    ): Flow<List<RecordatorioEntity>>

    // Recupera las operaciones pendientes del usuario
    @Query("""
        SELECT * FROM recordatorios
        WHERE sincronizado = 0
        AND usuarioUid = :usuarioUid
    """)
    suspend fun obtenerPendientes(
        usuarioUid: String
    ): List<RecordatorioEntity>

    // Marca una eliminacion pendiente de sincronizacion
    @Query("""
        UPDATE recordatorios
        SET eliminado = 1,
            sincronizado = 0,
            operacionPendiente = 'ELIMINAR'
        WHERE id = :id
        AND usuarioUid = :usuarioUid
    """)
    suspend fun marcarEliminado(
        id: Int,
        usuarioUid: String
    )

    // Confirma la sincronizacion de un registro del usuario
    @Query("""
        UPDATE recordatorios
        SET sincronizado = 1,
            operacionPendiente = ''
        WHERE id = :id
        AND usuarioUid = :usuarioUid
        AND operacionPendiente = :operacion
        AND sincronizado = 0
    """)
    suspend fun confirmarSincronizacion(
        id: Int,
        operacion: String,
        usuarioUid: String
    ): Int
}