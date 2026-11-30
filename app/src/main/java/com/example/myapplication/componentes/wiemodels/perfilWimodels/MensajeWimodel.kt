package com.example.myapplication.componentes.wiemodels.perfilWimodels

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.apis.RetrofitClient
import com.example.myapplication.dtos.ActualizarMensajeHiloDto
import com.example.myapplication.dtos.CrearMensajeHiloDto
import com.example.myapplication.dtos.MensajeChatDto
import com.example.myapplication.dtos.MensajeHiloResponseDto
import com.example.myapplication.dtos.RespuestaChatDto
import com.example.myapplication.dtos.UserResponse
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class MensajesViewModel : ViewModel() {

    var hilosCurso by mutableStateOf<List<MensajeHiloResponseDto>>(emptyList())
        private set

    var hilosVisibles by mutableStateOf<List<MensajeHiloResponseDto>>(emptyList())
        private set

    var hiloSeleccionado by mutableStateOf<MensajeHiloResponseDto?>(null)
        private set

    var cargando by mutableStateOf(false)
        private set

    var enviando by mutableStateOf(false)
        private set

    var mensajeError by mutableStateOf<String?>(null)
        private set

    fun cargarHilosPorCurso(
        cursoId: Int,
        usuario: UserResponse? = null
    ) {
        viewModelScope.launch {
            cargando = true
            mensajeError = null
            try {
                val hilos = RetrofitClient.mensajesApi.getMensajesPorCurso(cursoId)
                hilosCurso = hilos
                hilosVisibles = if (usuario != null) filtrarHilosPorUsuario(hilos, usuario) else hilos
                hiloSeleccionado = hiloSeleccionado?.let { sel -> hilos.find { it.id == sel.id } }
            } catch (e: CancellationException) {
                throw e
            } catch (e: HttpException) {
                mensajeError = "Error al cargar mensajes (${e.code()})"
            } catch (e: IOException) {
                mensajeError = "Error de conexión al cargar mensajes"
            } catch (e: Exception) {
                mensajeError = "Error inesperado al cargar mensajes"
            } finally {
                cargando = false
            }
        }
    }

    fun seleccionarHilo(hiloId: Int) {
        hiloSeleccionado = hilosVisibles.find { it.id == hiloId } ?: hilosCurso.find { it.id == hiloId }
    }

    fun crearHilo(
        cursoId: Int,
        remitenteId: Int,
        profesorId: Int,
        primerTexto: String? = null,
        usuarioFiltro: UserResponse? = null,
        onSuccess: (MensajeHiloResponseDto) -> Unit = {}
    ) {
        viewModelScope.launch {
            enviando = true
            mensajeError = null
            try {
                val chatsIniciales = if (!primerTexto.isNullOrBlank()) {
                    listOf(
                        MensajeChatDto(
                            id = UUID.randomUUID().toString(),
                            autorId = remitenteId,
                            texto = primerTexto.trim(),
                            enviadoEn = horaActualIso(),
                            respuestas = emptyList()
                        )
                    )
                } else {
                    emptyList()
                }

                val creado = RetrofitClient.mensajesApi.postMensajeHilo(
                    CrearMensajeHiloDto(
                        cursoId = cursoId,
                        remitenteId = remitenteId,
                        profesorId = profesorId,
                        chats = chatsIniciales
                    )
                )

                hilosCurso = hilosCurso + creado
                hilosVisibles = if (usuarioFiltro != null) {
                    filtrarHilosPorUsuario(hilosCurso, usuarioFiltro)
                } else {
                    hilosCurso
                }
                hiloSeleccionado = creado
                onSuccess(creado)
            } catch (e: CancellationException) {
                throw e
            } catch (e: HttpException) {
                mensajeError = "No se pudo crear el chat (${e.code()})"
            } catch (e: IOException) {
                mensajeError = "Error de conexión al crear el chat"
            } catch (e: Exception) {
                mensajeError = "Error inesperado al crear el chat"
            } finally {
                enviando = false
            }
        }
    }

    fun enviarMensajeAChat(
        hiloId: Int,
        autorId: Int,
        texto: String,
        usuarioFiltro: UserResponse? = null,
        onSuccess: (MensajeHiloResponseDto) -> Unit = {}
    ) {
        if (texto.isBlank()) return

        viewModelScope.launch {
            enviando = true
            mensajeError = null
            try {
                val nuevoMensaje = MensajeChatDto(
                    id = UUID.randomUUID().toString(),
                    autorId = autorId,
                    texto = texto.trim(),
                    enviadoEn = horaActualIso(),
                    respuestas = emptyList()
                )

                val actualizado = RetrofitClient.mensajesApi.postMensajeAChat(
                    id = hiloId,
                    body = nuevoMensaje
                )

                reemplazarHilo(actualizado, usuarioFiltro)
                onSuccess(actualizado)
            } catch (e: CancellationException) {
                throw e
            } catch (e: HttpException) {
                mensajeError = "No se pudo enviar el mensaje (${e.code()})"
            } catch (e: IOException) {
                mensajeError = "Error de conexión al enviar el mensaje"
            } catch (e: Exception) {
                mensajeError = "Error inesperado al enviar el mensaje"
            } finally {
                enviando = false
            }
        }
    }

    fun agregarRespuestaEnHilo(
        hiloId: Int,
        mensajeId: String,
        autorId: Int,
        textoRespuesta: String,
        usuarioFiltro: UserResponse? = null,
        onSuccess: (MensajeHiloResponseDto) -> Unit = {}
    ) {
        if (textoRespuesta.isBlank()) return
        val hiloBase = hilosCurso.find { it.id == hiloId } ?: return

        viewModelScope.launch {
            enviando = true
            mensajeError = null
            try {
                val nuevaRespuesta = RespuestaChatDto(
                    id = UUID.randomUUID().toString(),
                    autorId = autorId,
                    texto = textoRespuesta.trim(),
                    enviadoEn = horaActualIso()
                )

                val chatsActualizados = hiloBase.chats.map { mensaje ->
                    if (mensaje.id == mensajeId) {
                        val respuestasPrevias = mensaje.respuestas ?: emptyList()
                        mensaje.copy(respuestas = respuestasPrevias + nuevaRespuesta)
                    } else {
                        mensaje
                    }
                }

                val actualizado = RetrofitClient.mensajesApi.patchMensajeHilo(
                    id = hiloId,
                    body = ActualizarMensajeHiloDto(chats = chatsActualizados)
                )

                reemplazarHilo(actualizado, usuarioFiltro)
                onSuccess(actualizado)
            } catch (e: CancellationException) {
                throw e
            } catch (e: HttpException) {
                mensajeError = "No se pudo responder el mensaje (${e.code()})"
            } catch (e: IOException) {
                mensajeError = "Error de conexión al responder"
            } catch (e: Exception) {
                mensajeError = "Error inesperado al responder"
            } finally {
                enviando = false
            }
        }
    }

    fun eliminarHilo(
        hiloId: Int,
        usuarioFiltro: UserResponse? = null,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            enviando = true
            mensajeError = null
            try {
                RetrofitClient.mensajesApi.deleteMensajeHilo(hiloId)
                hilosCurso = hilosCurso.filterNot { it.id == hiloId }
                hilosVisibles = if (usuarioFiltro != null) {
                    filtrarHilosPorUsuario(hilosCurso, usuarioFiltro)
                } else {
                    hilosCurso
                }
                if (hiloSeleccionado?.id == hiloId) {
                    hiloSeleccionado = null
                }
                onSuccess()
            } catch (e: CancellationException) {
                throw e
            } catch (e: HttpException) {
                mensajeError = "No se pudo eliminar el chat (${e.code()})"
            } catch (e: IOException) {
                mensajeError = "Error de conexión al eliminar el chat"
            } catch (e: Exception) {
                mensajeError = "Error inesperado al eliminar el chat"
            } finally {
                enviando = false
            }
        }
    }

    private fun reemplazarHilo(
        actualizado: MensajeHiloResponseDto,
        usuarioFiltro: UserResponse?
    ) {
        hilosCurso = hilosCurso.map { if (it.id == actualizado.id) actualizado else it }
        hilosVisibles = if (usuarioFiltro != null) {
            filtrarHilosPorUsuario(hilosCurso, usuarioFiltro)
        } else {
            hilosCurso
        }
        if (hiloSeleccionado?.id == actualizado.id) {
            hiloSeleccionado = actualizado
        }
    }

    private fun filtrarHilosPorUsuario(
        hilos: List<MensajeHiloResponseDto>,
        usuario: UserResponse
    ): List<MensajeHiloResponseDto> {
        return when (usuario.rolId.trim().lowercase()) {
            "administrador", "admin" -> hilos
            "profesor" -> hilos.filter { it.profesorId == usuario.id }
            "alumno", "estudiante" -> hilos.filter { it.remitenteId == usuario.id }
            else -> emptyList()
        }
    }

    private fun horaActualIso(): String {
        return SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault()).format(Date())
    }
}