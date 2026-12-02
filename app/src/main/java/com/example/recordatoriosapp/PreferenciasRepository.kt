
package com.example.recordatoriosapp

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

// Crea una unica instancia de DataStore
private val Context.dataStore by preferencesDataStore(
    name = "preferencias_app"
)

// Modelo que contiene las tres preferencias
data class PreferenciasApp(
    val temaOscuro: Boolean = false,
    val mostrarCompletados: Boolean = true,
    val ordenamiento: String = "FECHA"
)

// Administra las preferencias persistentes
class PreferenciasRepository(
    private val context: Context
) {

    // Claves utilizadas para guardar cada preferencia
    private object Claves {
        val TEMA_OSCURO = booleanPreferencesKey("tema_oscuro")
        val MOSTRAR_COMPLETADOS =
            booleanPreferencesKey("mostrar_completados")
        val ORDENAMIENTO = stringPreferencesKey("ordenamiento")
    }

    // Permite observar los cambios desde la aplicacion
    val preferencias: Flow<PreferenciasApp> =
        context.dataStore.data
            .catch { error ->
                if (error is IOException) {
                    emit(emptyPreferences())
                } else {
                    throw error
                }
            }
            .map { datos ->
                val orden = datos[Claves.ORDENAMIENTO]

                PreferenciasApp(
                    temaOscuro =
                        datos[Claves.TEMA_OSCURO] ?: false,

                    mostrarCompletados =
                        datos[Claves.MOSTRAR_COMPLETADOS] ?: true,

                    ordenamiento = if (
                        orden in listOf(
                            "FECHA", "PRIORIDAD", "TITULO"
                        )
                    ) orden!! else "FECHA"
                )
            }

    // Guarda la preferencia del tema visual
    suspend fun cambiarTemaOscuro(activado: Boolean) {
        context.dataStore.edit { datos ->
            datos[Claves.TEMA_OSCURO] = activado
        }
    }

    // Guarda si se muestran los recordatorios completados
    suspend fun cambiarMostrarCompletados(mostrar: Boolean) {
        context.dataStore.edit { datos ->
            datos[Claves.MOSTRAR_COMPLETADOS] = mostrar
        }
    }

    // Guarda el criterio de ordenamiento
    suspend fun cambiarOrdenamiento(orden: String) {
        val ordenValido = if (
            orden in listOf("FECHA", "PRIORIDAD", "TITULO")
        ) orden else "FECHA"

        context.dataStore.edit { datos ->
            datos[Claves.ORDENAMIENTO] = ordenValido
        }
    }
}


