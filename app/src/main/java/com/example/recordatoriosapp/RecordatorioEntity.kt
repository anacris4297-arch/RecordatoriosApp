package com.example.recordatoriosapp

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Index

// Representa la tabla de recordatorios en Room
@Entity(
    tableName = "recordatorios",
    indices = [
        Index(
            value = ["usuarioUid", "idRemoto"],
            unique = true
        )
    ]
)
data class RecordatorioEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Int,
    val titulo: String,
    val descripcion: String,
    val categoria: String,
    val prioridad: String,
    val estado: String,
    val fechaVencimiento: String,

    // Datos opcionales
    val ubicacionLatitud: Double? = null,
    val ubicacionLongitud: Double? = null,
    val ubicacionDescripcion: String? = null,
    val aviso: String? = null,

    // Control de sincronizacion
    val sincronizado: Boolean = false,
    val operacionPendiente: String = "CREAR",
    val eliminado: Boolean = false,

    // Identificacion del usuario y del registro en Firebase
    val usuarioUid: String? = null,
    val idRemoto: String? = null
)