package com.example.myapplication.apis

import com.example.myapplication.dtos.RolCreate
import com.example.myapplication.dtos.RolResponse
import com.example.myapplication.dtos.UpdateUser
import com.example.myapplication.dtos.UserResponse
import com.example.myapplication.dtos.UsuarioCreateDto
import com.example.myapplication.dtos.login
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path

interface UserRolApi {
    @GET("roles")
    suspend fun getRoles(): List<RolResponse>
    @GET("roles/{id}")
    suspend fun getRolById(@Path("id")id : Int): RolResponse
    @POST("roles")
    suspend fun postRol(@Body body: RolCreate): RolResponse

    @DELETE("roles/{id}")
    suspend fun deleteRol(@Path("id") id: Int)

    // Usuarios y auth: /api/v1/usuarios/...
    @POST("usuarios/login")
    suspend fun postLogin(@Body body: login): UserResponse

    @GET("usuarios")
    suspend fun getUsuarios(): List<UserResponse>

    @GET("usuarios/{id}")
    suspend fun getUsuarioById(@Path("id") id: Int): UserResponse

    @POST("usuarios")
    suspend fun postUsuario(@Body body: UsuarioCreateDto): UserResponse

    @PATCH("usuarios/{id}")
    suspend fun patchUsuario(
        @Path("id") id: Int,
        @Body body: UpdateUser
    ): UserResponse

    @DELETE("usuarios/{id}")
    suspend fun deleteUsuario(@Path("id") id: Int)
}
