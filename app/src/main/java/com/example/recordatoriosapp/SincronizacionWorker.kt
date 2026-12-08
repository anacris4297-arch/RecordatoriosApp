package com.example.recordatoriosapp

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeoutOrNull
import java.util.concurrent.TimeoutException
import java.io.IOException
import com.google.firebase.FirebaseNetworkException

// Ejecuta la sincronizacion en segundo plano
class SincronizacionWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {

        val uid = inputData.getString("usuarioUid")
            ?: return Result.failure()

        val auth = AuthRepository()

        // Evita sincronizar datos de otra cuenta
        if (auth.obtenerUid() != uid) {
            return Result.success()
        }

        return try {

            RepositorioRoom.iniciar(applicationContext)

            // Espera que Room prepare los datos del usuario
            val preparado = withTimeoutOrNull(10000L) {
                RepositorioRoom.usuarioActivoRoom.first {
                    it == uid
                }
            }

            if (auth.obtenerUid() != uid) {
                return Result.success()
            }

            if (preparado == null) {
                return Result.retry()
            }

            RepositorioRoom.sincronizarPendientes(uid)

            Result.success()

        } catch (e: CancellationException) {
            throw e

        } catch (e: Exception) {

            if (auth.obtenerUid() != uid) {
                return Result.success()
            }

            val causas = generateSequence<Throwable>(e) {
                it.cause
            }.toList()

            val errorFirebase = causas
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()

            when (errorFirebase?.code) {

                FirebaseFirestoreException.Code.UNAVAILABLE,
                FirebaseFirestoreException.Code.DEADLINE_EXCEEDED,
                FirebaseFirestoreException.Code.ABORTED ->
                    Result.retry()

                else -> {
                    if (causas.any {
                            it is TimeoutException ||
                                    it is IOException ||
                                    it is FirebaseNetworkException
                        }) {
                        Result.retry()
                    } else {
                        Result.failure()
                    }
                }
            }

        }
    }
}