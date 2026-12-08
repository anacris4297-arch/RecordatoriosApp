package com.example.recordatoriosapp

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.firestore.MemoryCacheSettings
import com.google.firebase.firestore.Source
import com.google.android.gms.tasks.Tasks
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit

// Gestiona los recordatorios almacenados en Firebase
class FirestoreRepository {

    private val auth = AuthRepository()

    private val firestore = FirebaseFirestore.getInstance().apply {

        firestoreSettings = FirebaseFirestoreSettings.Builder()
            .setLocalCacheSettings(
                MemoryCacheSettings.newBuilder().build()
            )
            .build()
    }

    // Verifica la identidad del usuario
    private fun verificarUsuario(uid: String) {
        check(auth.obtenerUid() == uid) {
            "La sesion no es valida"
        }
    }

    // Obtiene la coleccion privada del usuario
    private fun coleccion(uid: String) =
        firestore.collection("users")
            .document(uid)
            .collection("reminders")

    // Crea o actualiza un recordatorio en Firestore
    suspend fun guardar(
        uid: String,
        recordatorio: RecordatorioEntity
    ) = withContext(Dispatchers.IO) {

        verificarUsuario(uid)

        check(recordatorio.usuarioUid == uid) {
            "El recordatorio pertenece a otro usuario"
        }

        val idRemoto = requireNotNull(recordatorio.idRemoto)

        val datos = mapOf(
            "usuarioUid" to uid,
            "idRemoto" to idRemoto,
            "titulo" to recordatorio.titulo,
            "descripcion" to recordatorio.descripcion,
            "categoria" to recordatorio.categoria,
            "prioridad" to recordatorio.prioridad,
            "estado" to recordatorio.estado,
            "fechaVencimiento" to recordatorio.fechaVencimiento,
            "ubicacionLatitud" to recordatorio.ubicacionLatitud,
            "ubicacionLongitud" to recordatorio.ubicacionLongitud,
            "ubicacionDescripcion" to recordatorio.ubicacionDescripcion,
            "aviso" to recordatorio.aviso,
            "eliminado" to recordatorio.eliminado
        )

        val documento = coleccion(uid).document(idRemoto)

        Tasks.await(
            firestore.runTransaction { transaccion ->

                verificarUsuario(uid)

                transaccion.get(documento)
                transaccion.set(documento, datos)

                Unit
            },
            20,
            TimeUnit.SECONDS
        )

        verificarUsuario(uid)
    }

    // Registra una eliminacion en la nube
    suspend fun eliminar(
        uid: String,
        recordatorio: RecordatorioEntity
    ) {
        guardar(
            uid,
            recordatorio.copy(eliminado = true)
        )
    }

    // Recupera los recordatorios desde el servidor
    suspend fun descargar(
        uid: String
    ): List<RecordatorioEntity> =
        withContext(Dispatchers.IO) {

            verificarUsuario(uid)

            val resultado = Tasks.await(
                coleccion(uid).get(Source.SERVER),
                20,
                TimeUnit.SECONDS
            )

            verificarUsuario(uid)

            resultado.documents.map { documento ->

                RecordatorioEntity(
                    id = 0,
                    titulo = requireNotNull(
                        documento.getString("titulo")
                    ),
                    descripcion =
                        documento.getString("descripcion") ?: "",
                    categoria =
                        documento.getString("categoria") ?: "Personal",
                    prioridad =
                        documento.getString("prioridad") ?: "Baja",
                    estado =
                        documento.getString("estado") ?: "Pendiente",
                    fechaVencimiento = requireNotNull(
                        documento.getString("fechaVencimiento")
                    ),
                    ubicacionLatitud =
                        documento.getDouble("ubicacionLatitud"),
                    ubicacionLongitud =
                        documento.getDouble("ubicacionLongitud"),
                    ubicacionDescripcion =
                        documento.getString("ubicacionDescripcion"),
                    aviso =
                        documento.getString("aviso"),
                    sincronizado = true,
                    operacionPendiente = "",
                    eliminado =
                        documento.getBoolean("eliminado") ?: false,
                    usuarioUid = uid,
                    idRemoto = documento.id
                )
            }
        }
}