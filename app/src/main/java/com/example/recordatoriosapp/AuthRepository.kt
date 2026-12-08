package com.example.recordatoriosapp

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.android.gms.tasks.Tasks
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.ExecutionException
import java.util.concurrent.TimeUnit

class AuthRepository {

    private val auth = FirebaseAuth.getInstance()

    // Obtiene el identificador del usuario actual
    fun obtenerUid(): String? {
        return auth.currentUser?.uid
    }

    // Registra un nuevo usuario
    fun registrar(
        correo: String,
        contrasena: String,
        resultado: (Boolean, String?) -> Unit
    ) {
        auth.createUserWithEmailAndPassword(correo, contrasena)
            .addOnCompleteListener { tarea ->
                if (tarea.isSuccessful) {
                    resultado(true, null)
                } else {
                    resultado(false, "No se pudo registrar el usuario")
                }
            }
    }

    // Inicia sesion con una cuenta existente
    fun iniciarSesion(
        correo: String,
        contrasena: String,
        resultado: (Boolean, String?) -> Unit
    ) {
        auth.signInWithEmailAndPassword(correo, contrasena)
            .addOnCompleteListener { tarea ->
                if (tarea.isSuccessful) {
                    resultado(true, null)
                } else {
                    resultado(false, "No se pudo iniciar sesion")
                }
            }
    }

    // Observa los cambios de autenticacion
    fun observarSesion(
        alCambiar: (String?) -> Unit
    ): () -> Unit {
        val listener = FirebaseAuth.AuthStateListener {
            alCambiar(it.currentUser?.uid)
        }

        auth.addAuthStateListener(listener)

        return {
            auth.removeAuthStateListener(listener)
        }
    }

    // Verifica si la cuenta sigue siendo valida en Firebase
    suspend fun validarSesionRemota(uid: String) {
        withContext(Dispatchers.IO) {

            val usuario = auth.currentUser
                ?: throw IllegalStateException("Sesion inexistente")

            check(usuario.uid == uid) {
                "La sesion ha cambiado"
            }

            try {
                Tasks.await(
                    usuario.reload(),
                    15,
                    TimeUnit.SECONDS
                )

            } catch (e: ExecutionException) {

                if (e.cause is FirebaseAuthInvalidUserException) {
                    if (auth.currentUser?.uid == uid) {
                        auth.signOut()
                    }
                }

                throw e
            }
        }
    }



    // Cierra la sesion del usuario
    fun cerrarSesion() {
        auth.signOut()
    }
}