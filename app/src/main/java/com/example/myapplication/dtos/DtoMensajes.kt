package com.example.myapplication.dtos



data class RespuestaChatDto(
    val id: String,
    val autorId: Int,
    val texto: String,
    val enviadoEn: String
)

data class MensajeChatDto(
    val id: String,
    val autorId: Int,
    val texto: String,
    val enviadoEn: String,
    val respuestas: List<RespuestaChatDto>? = emptyList()
)

data class CrearMensajeHiloDto(
    val cursoId: Int,
    val remitenteId: Int,
    val profesorId: Int,
    val chats: List<MensajeChatDto>? = emptyList()
)

data class ActualizarMensajeHiloDto(
    val chats: List<MensajeChatDto>? = null
)

data class MensajeHiloResponseDto(
    val id: Int,
    val cursoId: Int,
    val remitenteId: Int,
    val profesorId: Int,
    val chats: List<MensajeChatDto> = emptyList()
)

data class perry(
    val loku : String
)