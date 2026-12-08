package com.example.recordatoriosapp

import android.content.Context
import java.util.UUID
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

// Room es la fuente principal de datos de la aplicacion
object RepositorioRoom {

    private lateinit var dao: RecordatorioDao

    private lateinit var contextoApp: Context

    private val auth = AuthRepository()

    private val firestoreRepository by lazy {
        FirestoreRepository()
    }

    private val scope = CoroutineScope(
        SupervisorJob() + Dispatchers.IO
    )

    private val _recordatorios =
        MutableStateFlow<List<Recordatorio>>(emptyList())

    val recordatorios: StateFlow<List<Recordatorio>> =
        _recordatorios.asStateFlow()

    // Controla los cambios de usuario
    private val bloqueoSesion = Any()

    private class Sesion(val uid: String)

    private var sesionActual: Sesion? = null

    // Identifica al usuario preparado para acceder a Room
    private val _usuarioActivoRoom =
        MutableStateFlow<String?>(null)

    val usuarioActivoRoom: StateFlow<String?> =
        _usuarioActivoRoom.asStateFlow()

    private var observacionRoom: Job? = null

    private var dejarDeObservar: (() -> Unit)? = null

    private val mutexOperaciones = Mutex()

    // Inicializa Room y observa la autenticacion
    fun iniciar(context: Context) {
        synchronized(bloqueoSesion) {

            if (::dao.isInitialized) return

            contextoApp = context.applicationContext

            dao = RecordatoriosDatabase
                .obtenerInstancia(context)
                .recordatorioDao()

            dejarDeObservar = auth.observarSesion { uid ->
                cambiarUsuario(uid)
            }
        }
    }

    // Limpia la informacion visible al cambiar de cuenta
    private fun cambiarUsuario(uid: String?) {
        synchronized(bloqueoSesion) {

            if (sesionActual?.uid == uid) return

            // Cancela las tareas del usuario anterior
            sesionActual?.uid?.let { uidAnterior ->
                SincronizacionScheduler.cancelar(
                    contextoApp,
                    uidAnterior
                )
            }

            _usuarioActivoRoom.value = null

            observacionRoom?.cancel()

            _recordatorios.value = emptyList()

            sesionActual = uid?.let { Sesion(it) }

            val sesion = sesionActual ?: return

            observacionRoom = scope.launch {

                dao.obtenerTodos(sesion.uid)
                    .collect { entidades ->

                        synchronized(bloqueoSesion) {

                            if (
                                sesionActual === sesion &&
                                auth.obtenerUid() == sesion.uid
                            ) {
                                _recordatorios.value =
                                    entidades.map {
                                        it.toRecordatorio()
                                    }

                                _usuarioActivoRoom.value = sesion.uid
                            }
                        }
                    }
            }
        }
    }


    // Comprueba que exista una sesion activa
    private fun sesionRequerida(): Sesion {
        return synchronized(bloqueoSesion) {

            val sesion = sesionActual
                ?: throw IllegalStateException(
                    "No existe una sesion activa"
                )

            check(auth.obtenerUid() == sesion.uid) {
                "La sesion ha cambiado"
            }

            sesion
        }
    }

    // Verifica que la cuenta no haya cambiado
    private fun verificarSesion(sesion: Sesion) {
        synchronized(bloqueoSesion) {
            check(
                sesionActual === sesion &&
                        auth.obtenerUid() == sesion.uid
            ) {
                "La sesion ha cambiado"
            }
        }
    }

    // Guarda un nuevo recordatorio del usuario
    suspend fun agregar(recordatorio: Recordatorio) {

        val sesion = sesionRequerida()

        mutexOperaciones.withLock {

            verificarSesion(sesion)

            val entidad = recordatorio.toEntity().copy(
                id = 0,
                usuarioUid = sesion.uid,
                idRemoto = UUID.randomUUID().toString(),
                sincronizado = false,
                operacionPendiente = "CREAR"
            )

            dao.insertar(entidad)

            SincronizacionScheduler.programar(contextoApp, sesion.uid)     }
    }

    // Busca solamente entre los recordatorios visibles
    fun buscarPorId(id: Int): Recordatorio? {

        return synchronized(bloqueoSesion) {

            val sesion = sesionActual

            if (
                sesion == null ||
                auth.obtenerUid() != sesion.uid
            ) {
                null
            } else {
                _recordatorios.value.firstOrNull {
                    it.id == id
                }
            }
        }
    }

    // Actualiza un recordatorio conservando su propietario
    suspend fun actualizar(recordatorio: Recordatorio) {

        val sesion = sesionRequerida()

        mutexOperaciones.withLock {

            verificarSesion(sesion)

            val anterior = dao.buscarPorId(
                recordatorio.id,
                sesion.uid
            ) ?: throw IllegalArgumentException(
                "Recordatorio inexistente"
            )

            check(!anterior.eliminado) {
                "El recordatorio fue eliminado"
            }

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
                usuarioUid = sesion.uid,
                idRemoto = anterior.idRemoto,
                sincronizado = false,
                eliminado = false
            )

            verificarSesion(sesion)

            dao.actualizar(entidad)
            SincronizacionScheduler.programar(contextoApp, sesion.uid)
        }
    }

    // Marca una eliminacion del usuario correspondiente
    suspend fun eliminar(id: Int) {

        val sesion = sesionRequerida()

        mutexOperaciones.withLock {

            verificarSesion(sesion)

            dao.marcarEliminado(
                id,
                sesion.uid
            )

            SincronizacionScheduler.programar(contextoApp, sesion.uid)
        }
    }

    // Sincroniza los datos locales con Cloud Firestore
    suspend fun sincronizarPendientes(
        uidEsperado: String? = null
    ): Int {

        val sesion = sesionRequerida()

        // Comprueba que la tarea pertenece al usuario activo
        check(uidEsperado == null || sesion.uid == uidEsperado) {
            "La sesion del usuario ha cambiado"
        }

        // Verifica que la cuenta siga habilitada en Firebase
        auth.validarSesionRemota(sesion.uid)

        return mutexOperaciones.withLock {

            verificarSesion(sesion)

            val pendientes = dao.obtenerPendientes(sesion.uid)

            var enviados = 0

            // Envia las operaciones pendientes a Firebase
            for (recordatorio in pendientes) {

                verificarSesion(sesion)

                val operacion = recordatorio.operacionPendiente

                when (operacion) {

                    "CREAR", "ACTUALIZAR" -> {
                        firestoreRepository.guardar(
                            sesion.uid,
                            recordatorio
                        )
                    }

                    "ELIMINAR" -> {
                        firestoreRepository.eliminar(
                            sesion.uid,
                            recordatorio
                        )
                    }

                    else -> continue
                }

                verificarSesion(sesion)

                // Confirma el envio en Room
                enviados += dao.confirmarSincronizacion(
                    recordatorio.id,
                    operacion,
                    sesion.uid
                )
            }

            // Recupera los recordatorios almacenados en Firebase
            verificarSesion(sesion)

            val remotos = firestoreRepository.descargar(
                sesion.uid
            )

            for (remoto in remotos) {

                verificarSesion(sesion)

                val idRemoto = requireNotNull(remoto.idRemoto)

                val local = dao.buscarPorIdRemoto(
                    idRemoto,
                    sesion.uid
                )

                if (local == null) {

                    // Incorpora un registro nuevo desde la nube
                    dao.insertar(remoto.copy(id = 0))

                } else if (local.sincronizado) {

                    // Actualiza sin duplicar el registro local
                    dao.actualizar(
                        remoto.copy(id = local.id)
                    )
                }
            }

            enviados
        }
    }
}