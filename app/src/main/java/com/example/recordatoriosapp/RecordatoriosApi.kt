
package com.example.recordatoriosapp

import okhttp3.OkHttpClient
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.*
import java.util.concurrent.TimeUnit

// DTO: representa los datos enviados y recibidos
// desde el servicio remoto
data class RecordatorioDto(
    val id: Int? = null,
    val userId: Int = 1,
    val title: String,
    val body: String
)

// Define las operaciones disponibles en el servidor
interface RecordatoriosApi {

    // Consulta los registros remotos
    @GET("posts")
    suspend fun obtenerTodos():
            Response<List<RecordatorioDto>>

    // Envia un nuevo registro
    @POST("posts")
    suspend fun crear(
        @Body recordatorio: RecordatorioDto
    ): Response<RecordatorioDto>

    // Envia la modificacion de un registro
    @PUT("posts/{id}")
    suspend fun actualizar(
        @Path("id") id: Int,
        @Body recordatorio: RecordatorioDto
    ): Response<RecordatorioDto>

    // Solicita eliminar un registro del servicio remoto
    @DELETE("posts/{id}")
    suspend fun eliminar(
        @Path("id") id: Int
    ): Response<Void>

}

// Configura la conexion mediante Retrofit y OkHttp
object ClienteRetrofit {

    // URL configurable para utilizar otro servicio
    private const val BASE_URL =
        "https://jsonplaceholder.typicode.com/"

    fun crearServicio(
        urlBase: String = BASE_URL
    ): RecordatoriosApi {

        // Establece limites de espera para la conexion
        val cliente = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()

        return Retrofit.Builder()
            .baseUrl(urlBase)
            .client(cliente)
            .addConverterFactory(
                GsonConverterFactory.create()
            )
            .build()
            .create(RecordatoriosApi::class.java)
    }
}


