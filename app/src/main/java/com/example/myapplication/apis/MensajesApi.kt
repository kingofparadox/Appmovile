package com.example.myapplication.apis
import com.example.myapplication.dtos.ActualizarMensajeHiloDto
import com.example.myapplication.dtos.CrearMensajeHiloDto
import com.example.myapplication.dtos.MensajeChatDto
import com.example.myapplication.dtos.MensajeHiloResponseDto
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
interface MensajesApi {
    @GET("mensajes/curso/{cursoId}")
    suspend fun getMensajesPorCurso(
        @Path("cursoId") cursoId: Int
    ): List<MensajeHiloResponseDto>

    @GET("mensajes/hilo/{id}")
    suspend fun getMensajeHiloById(
        @Path("id") id: Int
    ): MensajeHiloResponseDto

    @POST("mensajes")
    suspend fun postMensajeHilo(
        @Body body: CrearMensajeHiloDto
    ): MensajeHiloResponseDto

    @PATCH("mensajes/hilo/{id}")
    suspend fun patchMensajeHilo(
        @Path("id") id: Int,
        @Body body: ActualizarMensajeHiloDto
    ): MensajeHiloResponseDto

    @POST("mensajes/hilo/{id}/chat")
    suspend fun postMensajeAChat(
        @Path("id") id: Int,
        @Body body: MensajeChatDto
    ): MensajeHiloResponseDto

    @DELETE("mensajes/hilo/{id}")
    suspend fun deleteMensajeHilo(
        @Path("id") id: Int
    )
}