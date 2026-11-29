package com.example.myapplication.apis
import com.example.myapplication.dtos.ActualizarCursoDto
import com.example.myapplication.dtos.CursoCreateDto
import com.example.myapplication.dtos.CursoResponseDto
import com.example.myapplication.dtos.EstudianteIdRequest
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
interface CursoApi {
    @GET("curso")
    suspend fun getCursos(): List<CursoResponseDto>

    @GET("curso/{id}")
    suspend fun getCursoById(@Path("id") id: Int): CursoResponseDto

    @POST("curso")
    suspend fun postCurso(@Body body: CursoCreateDto): CursoResponseDto

    @PATCH("curso/{id}")
    suspend fun patchCurso(
        @Path("id") id: Int,
        @Body body: ActualizarCursoDto
    ): CursoResponseDto

    @POST("curso/{id}/estudiantes")
    suspend fun postMatricularEstudiante(
        @Path("id") cursoId: Int,
        @Body body: EstudianteIdRequest
    ): CursoResponseDto
    @DELETE("curso/{id}")
    suspend fun deleteCurso(@Path("id") id: Int)
}
