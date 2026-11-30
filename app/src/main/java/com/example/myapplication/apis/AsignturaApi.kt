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

    @GET("asignatura")
    suspend fun getAsignaturas(): List<ResponseAsignatura>

    @GET("asignatura/{id}")
    suspend fun getAsignaturaById(@Path("id") id: Int): ResponseAsignatura

    @POST("asignatura")
    suspend fun postAsignatura(@Body body: CreateAsignatura): ResponseAsignatura

    @PATCH("asignatura/{id}")
    suspend fun patchAsignatura(
        @Path("id") id: Int,
        @Body body: UpdateAsignatura
    ): ResponseAsignatura

    @DELETE("asignatura/{id}")
    suspend fun deleteAsignatura(@Path("id") id: Int)
}
