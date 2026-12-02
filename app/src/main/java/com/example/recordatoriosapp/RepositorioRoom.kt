
package com.example.recordatoriosapp

import android.content.Context
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

// Repositorio: Room es la fuente principal de datos
object RepositorioRoom {

    private lateinit var dao: RecordatorioDao

    private val scope = CoroutineScope(
        SupervisorJob() + Dispatchers.IO
    )

    private val _recordatorios =
        MutableStateFlow<List<Recordatorio>>(emptyList())

    val recordatorios: StateFlow<List<Recordatorio>> =
        _recordatorios.asStateFlow()

    // Evita sincronizaciones simultaneas
    private val mutexSincronizacion = Mutex()

    private val servicioRemoto =
        ServicioRemotoRecordatorios()

    // Inicializa Room y observa los datos locales
    fun iniciar(context: Context) {
        if (::dao.isInitialized) return

        dao = RecordatoriosDatabase
            .obtenerInstancia(context)
            .recordatorioDao()

        scope.launch {
            dao.obtenerTodos().collect { entidades ->
                _recordatorios.value =
                    entidades.map { it.toRecordatorio() }
            }
        }
    }

    // Guarda primero en la base local
    suspend fun agregar(recordatorio: Recordatorio) {
        val entidad = recordatorio.toEntity().copy(
            id = 0,
            sincronizado = false,
            operacionPendiente = "CREAR"
        )

        dao.insertar(entidad)
    }

    // Busca un recordatorio local
    fun buscarPorId(id: Int): Recordatorio? {
        return _recordatorios.value.firstOrNull {
            it.id == id
        }
    }

    // Actualiza y registra la operacion pendiente
    suspend fun actualizar(recordatorio: Recordatorio) {

        val anterior = dao.buscarPorId(recordatorio.id)
            ?: throw IllegalArgumentException(
                "Recordatorio inexistente"
            )

        // Si aun no se creo remotamente,
        // conserva la operacion CREAR
        val operacion = if (
            !anterior.sincronizado &&
            anterior.operacionPendiente == "CREAR"
        ) {
            "CREAR"
        } else {
            "ACTUALIZAR"
        }

        val entidad = recordatorio.toEntity(
            operacion = operacion
        ).copy(
            sincronizado = false,
            eliminado = anterior.eliminado
        )

        dao.actualizar(entidad)
    }

    // Elimina localmente o deja pendiente el DELETE
    suspend fun eliminar(id: Int) {

        val anterior = dao.buscarPorId(id) ?: return

        if (
            !anterior.sincronizado &&
            anterior.operacionPendiente == "CREAR"
        ) {
            // Nunca se envio: no necesita DELETE remoto
            dao.eliminar(anterior)
        } else {
            // Conserva una marca para sincronizar
            dao.marcarEliminado(id)
        }
    }

    // Sincroniza creaciones, actualizaciones y eliminaciones
    suspend fun sincronizarPendientes(): Int =
        mutexSincronizacion.withLock {

            val pendientes = dao.obtenerPendientes()
            var enviados = 0

            for (recordatorio in pendientes) {

                val operacion =
                    recordatorio.operacionPendiente

                // Selecciona la operacion HTTP
                val resultado = when (operacion) {

                    "CREAR" ->
                        servicioRemoto.crear(recordatorio)

                    "ACTUALIZAR" ->
                        servicioRemoto.actualizar(recordatorio)

                    "ELIMINAR" ->
                        servicioRemoto.eliminar(recordatorio.id)

                    else -> continue
                }

                when (resultado) {

                    is ResultadoRemoto.Exito -> {

                        if (operacion == "ELIMINAR") {

                            // Elimina la marca tras la respuesta
                            val actual = dao.buscarPorId(
                                recordatorio.id
                            )

                            if (
                                actual != null &&
                                actual.eliminado &&
                                !actual.sincronizado &&
                                actual.operacionPendiente == "ELIMINAR"
                            ) {
                                dao.eliminar(actual)
                                enviados++
                            }

                        } else {

                            // Marca como confirmada la operacion
                            enviados +=
                                dao.confirmarSincronizacion(
                                    recordatorio.id,
                                    operacion
                                )
                        }
                    }

                    is ResultadoRemoto.Error -> {
                        // Conserva la operacion pendiente
                        // para un proximo intento
                    }
                }
            }

            enviados
        }
}
