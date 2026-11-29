package com.example.myapplication.dtos

data class RolCreate (
        val nombre: String,
    )
data class RolResponse(
    val id: Int,
    val nombre: String,
)
//USUARIOS
data class UsuarioCreateDto(
    val nombre: String,
    val snombre: String?=null,
    val apellido: String,
    val sapellido: String?= null,
    val rut: String,
    val password: String,
    val rolId: Int,
    val correo: String,
)
data class EstudianteIdRequest(
    val estudianteId: Int
)
data class  UpdateUser(
    val nombre: String?,
    val snombre: String?,
    val apellido: String?,
    val sapellido: String?,
    val rut: String?,
    val password: String?,
    val rolId: Int?,
    val correo: String?,
)

data class  UserResponse(
    val id: Int,
    val nombre: String,
    val snombre: String?=null,
    val apellido: String,
    val sapellido: String?=null,
    val rut: String,
    val rolId: String
)

data class login(
    val correo: String,
    val password: String,
)