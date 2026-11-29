package com.example.myapplication.dtos

data class  CreateAsignatura(
    val nombre: String,
)
data class UpdateAsignatura(
    val nombre: String?,
)
data class ResponseAsignatura(
    val id: Int,
    val nombre: String,
)