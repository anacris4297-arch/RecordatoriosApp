package com.example.recordatoriosapp

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import java.util.concurrent.TimeUnit

// Programa la sincronizacion automatica
object SincronizacionScheduler {

    fun programar(context: Context, uid: String) {

        // Requiere conexion a internet
        val restricciones = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        // Configura la tarea de sincronizacion
        val solicitud =
            OneTimeWorkRequestBuilder<SincronizacionWorker>()
                .setConstraints(restricciones)
                .setInputData(
                    workDataOf("usuarioUid" to uid)
                )
                .setBackoffCriteria(
                    BackoffPolicy.EXPONENTIAL,
                    30,
                    TimeUnit.SECONDS
                )
                .addTag("sincronizacion_$uid")
                .build()

        // Organiza las tareas por usuario
        WorkManager.getInstance(context)
            .enqueueUniqueWork(
                "sincronizacion_$uid",
                ExistingWorkPolicy.APPEND_OR_REPLACE,
                solicitud
            )
    }

    // Cancela las tareas pendientes de una cuenta
    fun cancelar(context: Context, uid: String) {

        WorkManager.getInstance(context)
            .cancelUniqueWork("sincronizacion_$uid")
    }
}