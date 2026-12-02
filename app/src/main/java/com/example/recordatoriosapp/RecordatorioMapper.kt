
package com.example.recordatoriosapp

import java.time.LocalDateTime

// Convierte un recordatorio de la app a una entidad de Room
fun Recordatorio.toEntity(
    operacion: String = "CREAR"
): RecordatorioEntity {
    return RecordatorioEntity(
        id = id,
        titulo = titulo,
        descripcion = descripcion,
        categoria = categoria.etiqueta,
        prioridad = prioridad.etiqueta,
        estado = estado.etiqueta,
        fechaVencimiento = fechaVencimiento.toString(),
        ubicacionLatitud = ubicacion?.latitud,
        ubicacionLongitud = ubicacion?.longitud,
        ubicacionDescripcion = ubicacion?.descripcion,
        aviso = aviso?.toString(),
        sincronizado = sincronizado,
        operacionPendiente = operacion
    )
}

// Convierte una entidad de Room a un recordatorio de la app
fun RecordatorioEntity.toRecordatorio(): Recordatorio {
    return Recordatorio(
        id = id,
        titulo = titulo,
        descripcion = descripcion,

        categoria = when (categoria) {
            "Trabajo" -> Categoria.Trabajo
            "Salud" -> Categoria.Salud
            "Estudio" -> Categoria.Estudio
            else -> Categoria.Personal
        },

        prioridad = when (prioridad) {
            "Alta" -> Prioridad.Alta
            "Media" -> Prioridad.Media
            else -> Prioridad.Baja
        },

        estado = when (estado) {
            "En curso" -> EstadoRecordatorio.EnCurso
            "Completado" -> EstadoRecordatorio.Completado
            else -> EstadoRecordatorio.Pendiente
        },

        fechaVencimiento = LocalDateTime.parse(
            fechaVencimiento
        ),

        ubicacion = if (
            ubicacionLatitud != null &&
            ubicacionLongitud != null
        ) {
            Ubicacion(
                latitud = ubicacionLatitud,
                longitud = ubicacionLongitud,
                descripcion = ubicacionDescripcion
            )
        } else {
            null
        },

        aviso = aviso?.let {
            LocalDateTime.parse(it)
        },

        sincronizado = sincronizado
    )
}


