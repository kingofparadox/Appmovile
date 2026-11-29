package com.example.myapplication.dtos

enum class TipoContenido {
    PDF,
    LINK,
    VIDEO,
    OTRO
}

data class ContenidoItemDto(
    val id: String? = null,
    val titulo: String,
    val tipo: String, // ej: "PDF", "LINK", "VIDEO"
    val url: String
)

data class CursoCreateDto(
    val codigo: String,
    val idAsignatura: Int,
    val profesorId: Int,
    val contenido: List<ContenidoItemDto> = emptyList(),
    val estudiantes: List<Int> = emptyList()
)

data class ActualizarCursoDto(
    val codigo: String? = null,
    val idAsignatura: Int? = null,
    val profesorId: Int? = null,
    val contenido: List<ContenidoItemDto>? = null,
    val estudiantes: List<Int>? = null
)

data class CursoResponseDto(
    val id: Int,
    val codigo: String,
    val idAsignatura: Int,
    val profesorId: Int,
    val contenido: List<ContenidoItemDto> = emptyList(),
    val estudiantes: List<Int> = emptyList()
)