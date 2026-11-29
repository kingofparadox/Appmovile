package com.example.myapplication.apis
import com.example.myapplication.dtos.CreateAsignatura
import com.example.myapplication.dtos.ResponseAsignatura
import com.example.myapplication.dtos.UpdateAsignatura
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path

interface AsignaturasApi {

    @GET("asignaturas")
    suspend fun getAsignaturas(): List<ResponseAsignatura>

    @GET("asignaturas/{id}")
    suspend fun getAsignaturaById(@Path("id") id: Int): ResponseAsignatura

    @POST("asignaturas")
    suspend fun postAsignatura(@Body body: CreateAsignatura): ResponseAsignatura

    @PATCH("asignaturas/{id}")
    suspend fun patchAsignatura(
        @Path("id") id: Int,
        @Body body: UpdateAsignatura
    ): ResponseAsignatura

    @DELETE("asignaturas/{id}")
    suspend fun deleteAsignatura(@Path("id") id: Int)
}
