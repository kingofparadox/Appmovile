package com.example.myapplication.dtos
import com.google.gson.annotations.SerializedName
enum class TipoContenido {
    PDF,
    LINK,
    OTRO
}

data class ContenidoItemDto(
    val id: String? = null,
    val titulo: String,
    val tipo: String, // ej: "PDF", "LINK", "VIDEO"
    val url: String?,
    val contenidoMultimedia:StoredFileDto? = null
)

data class StoredFileDto(
    val id: String,
    val path: String,
    val filename: String,
    @SerializedName("media_type")
    val mediaType: String,
    @SerializedName("size_bytes")
    val sizeBytes: Long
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