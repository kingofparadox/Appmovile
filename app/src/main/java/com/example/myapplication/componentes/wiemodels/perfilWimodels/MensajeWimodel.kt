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
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class MensajesViewModel() : ViewModel() {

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


    var nombresUsuario by mutableStateOf<Map<Int, String>>(emptyMap())
        private set

    fun cargarNombresUsuarios(hilo: MensajeHiloResponseDto) {
        // Todos los ids que aparecen en el hilo: remitente, profesor, autores y autores de respuestas
        val idsFaltantes = buildSet {
            add(hilo.remitenteId)
            add(hilo.profesorId)
            hilo.chats.forEach { chat ->
                add(chat.autorId)
                chat.respuestas.orEmpty().forEach { add(it.autorId) }
            }
        }.filter { it !in nombresUsuario }

        if (idsFaltantes.isEmpty()) return

        viewModelScope.launch {
            val nuevos = idsFaltantes.map { id ->
                async {

                    try {
                        val u = RetrofitClient.userRolApi.getUsuarioById(id)
                        id to "${u.nombre} ${u.apellido}".trim()
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        android.util.Log.e("USUARIO_DEBUG", "Falló usuario id=$id", e)
                        null // se reintentará la próxima vez
                    }
                }
            }.awaitAll().filterNotNull().toMap()

            nombresUsuario = nombresUsuario + nuevos
        }
    }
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

    fun iniciarConversacion(
        cursoId: Int,
        profesorId: Int,
        remitenteId: Int,
        onListo: (MensajeHiloResponseDto) -> Unit = {}
    ) {
        viewModelScope.launch {
            cargando = true
            mensajeError = null
            try {
                // Si ya existe un hilo de este usuario con este profesor en este curso, se reutiliza
                val existentes = RetrofitClient.mensajesApi.getMensajesPorCurso(cursoId)
                val hilo = existentes.firstOrNull {
                    it.remitenteId == remitenteId && it.profesorId == profesorId
                } ?: RetrofitClient.mensajesApi.postMensajeHilo(
                    CrearMensajeHiloDto(
                        cursoId = cursoId,
                        remitenteId = remitenteId,
                        profesorId = profesorId,
                        chats = emptyList()
                    )
                )

                // Dejarlo en la lista para que DetalleMensaje y la lista de chats lo encuentren
                hilosCurso = hilosCurso.filterNot { it.id == hilo.id } + hilo
                onListo(hilo)
            } catch (e: CancellationException) {
                throw e
            } catch (e: HttpException) {
                mensajeError = "Error al iniciar conversación (${e.code()})"
            } catch (e: IOException) {
                mensajeError = "Error de conexión al iniciar conversación"
            } catch (e: Exception) {
                mensajeError = "Error inesperado al iniciar conversación"
            } finally {
                cargando = false
            }
        }
    }
    fun cargarHilosDelUsuario(
        usuario: UserResponse,
        cursoIds: List<Int>
    ) {
        if (cursoIds.isEmpty()) return

        viewModelScope.launch {
            cargando = true
            mensajeError = null
            try {
                // Pide los hilos de cada curso del usuario, en paralelo
                val traidos = cursoIds.distinct().map { id ->
                    async {
                        try {
                            RetrofitClient.mensajesApi.getMensajesPorCurso(id)
                        } catch (e: CancellationException) {
                            throw e
                        } catch (e: Exception) {
                            android.util.Log.e("HILOS_DEBUG", "Falló cursoId=$id", e)
                            emptyList<MensajeHiloResponseDto>()
                        }
                    }
                }.awaitAll().flatten()

                // Quedarse solo con los hilos que le corresponden a este usuario
                val propios = filtrarHilosPorUsuario(traidos, usuario)
                val idsPropios = propios.map { it.id }.toSet()

                // Mezclar con lo que ya hay, sin duplicar
                hilosCurso = hilosCurso.filterNot { it.id in idsPropios } + propios
                hilosVisibles = filtrarHilosPorUsuario(hilosCurso, usuario)
            } finally {
                cargando = false
            }
        }
    }

    fun cargarNombresDeHilos(hilos: List<MensajeHiloResponseDto>) {
        val idsFaltantes = hilos
            .flatMap { listOf(it.remitenteId, it.profesorId) }
            .distinct()
            .filter { it !in nombresUsuario }

        if (idsFaltantes.isEmpty()) return

        viewModelScope.launch {
            val nuevos = idsFaltantes.map { id ->
                async {
                    try {
                        val u = RetrofitClient.userRolApi.getUsuarioById(id)
                        id to "${u.nombre} ${u.apellido}".trim()
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        android.util.Log.e("USUARIO_DEBUG", "Falló usuario id=$id", e)
                        null
                    }
                }
            }.awaitAll().filterNotNull().toMap()

            nombresUsuario = nombresUsuario + nuevos
        }
    }

}