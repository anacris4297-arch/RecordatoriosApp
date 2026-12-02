
package com.example.recordatoriosapp

import java.io.IOException
import java.net.SocketTimeoutException
import java.util.concurrent.CancellationException
import retrofit2.Response

// Representa el resultado de una operacion remota
sealed class ResultadoRemoto {

    data class Exito(
        val idRemoto: Int?
    ) : ResultadoRemoto()

    data class Error(
        val mensaje: String
    ) : ResultadoRemoto()
}

// Administra la comunicacion con el servidor
class ServicioRemotoRecordatorios(
    private val api: RecordatoriosApi =
        ClienteRetrofit.crearServicio()
) {

    // Interpreta las respuestas y los errores de red
    private suspend fun ejecutar(
        peticion: suspend () -> Response<*>
    ): ResultadoRemoto {

        return try {
            val respuesta = peticion()

            when {
                respuesta.isSuccessful -> {
                    val dto = respuesta.body()
                            as? RecordatorioDto

                    ResultadoRemoto.Exito(dto?.id)
                }

                respuesta.code() in 400..499 -> {
                    ResultadoRemoto.Error(
                        "Solicitud invalida: ${respuesta.code()}"
                    )
                }

                respuesta.code() in 500..599 -> {
                    ResultadoRemoto.Error(
                        "Error del servidor: ${respuesta.code()}"
                    )
                }

                else -> {
                    ResultadoRemoto.Error(
                        "Error HTTP: ${respuesta.code()}"
                    )
                }
            }

        } catch (e: CancellationException) {
            throw e

        } catch (e: SocketTimeoutException) {
            ResultadoRemoto.Error(
                "Se agoto el tiempo de espera"
            )

        } catch (e: IOException) {
            ResultadoRemoto.Error(
                "No se pudo establecer la conexion"
            )

        } catch (e: Exception) {
            ResultadoRemoto.Error(
                "Error inesperado: ${e.message}"
            )
        }
    }

    // Envia un recordatorio nuevo
    suspend fun crear(
        recordatorio: RecordatorioEntity
    ): ResultadoRemoto {

        val dto = RecordatorioDto(
            title = recordatorio.titulo,
            body = recordatorio.descripcion
        )

        return ejecutar {
            api.crear(dto)
        }
    }

    // Solicita actualizar un registro remoto
    suspend fun actualizar(
        recordatorio: RecordatorioEntity
    ): ResultadoRemoto {

        val dto = RecordatorioDto(
            id = recordatorio.id,
            title = recordatorio.titulo,
            body = recordatorio.descripcion
        )

        return ejecutar {
            api.actualizar(recordatorio.id, dto)
        }
    }

    // Solicita eliminar un registro remoto
    suspend fun eliminar(
        id: Int
    ): ResultadoRemoto {

        return ejecutar {
            api.eliminar(id)
        }
    }
}
