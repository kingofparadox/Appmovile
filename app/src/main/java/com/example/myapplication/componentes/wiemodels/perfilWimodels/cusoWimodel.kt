package com.example.myapplication.componentes.wiemodels.perfilWimodels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.apis.RetrofitClient
import com.example.myapplication.componentes.CursoCardDto
import com.example.myapplication.dtos.ActualizarCursoDto
import com.example.myapplication.dtos.ContenidoItemDto
import com.example.myapplication.dtos.CursoResponseDto
import com.example.myapplication.dtos.StoredFileDto
import com.example.myapplication.dtos.UserResponse
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

class CursoViewModel : ViewModel() {

    var cursosPersistidos by mutableStateOf<List<CursoResponseDto>>(emptyList())
        private set

    var cursosCards by mutableStateOf<List<CursoCardDto>>(emptyList())
        private set

    var cargando by mutableStateOf(false)
        private set

    var mensajeError by mutableStateOf<String?>(null)
        private set

    fun esTipoTextoOLink(tipo: String?): Boolean {
        return when (tipo?.trim()?.lowercase()) {
            "texto", "text", "link", "enlace", "url" -> true
            else -> false
        }
    }

    fun esContenidoMultimediaDescargable(item: ContenidoItemDto): Boolean {
        // Ajusta `item.tipo` al nombre real del campo en tu ContenidoItemDto si se llama distinto
        if (esTipoTextoOLink(item.tipo)) return false
        return item.contenidoMultimedia != null
    }

    fun normalizarContenidoParaGuardar(
        contenidos: List<ContenidoItemDto>
    ): List<ContenidoItemDto> {
        return contenidos.map { item ->
            if (esTipoTextoOLink(item.tipo)) {
                item.copy(contenidoMultimedia = null)
            } else {
                item
            }
        }
    }

    fun construirItemConArchivo(
        baseItem: ContenidoItemDto,
        archivoSubido: StoredFileDto?
    ): ContenidoItemDto {
        return if (esTipoTextoOLink(baseItem.tipo)) {
            baseItem.copy(contenidoMultimedia = null)
        } else {
            baseItem.copy(contenidoMultimedia = archivoSubido)
        }
    }

    suspend fun construirCardsCursos(
        cursos: List<CursoResponseDto>
    ): List<CursoCardDto> {
        return cursos.map { curso ->
            val nombreAsignatura = try {
                RetrofitClient.asignaturasApi
                    .getAsignaturaById(curso.idAsignatura)
                    .nombre
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                android.util.Log.e("ASIG_DEBUG", "Falló idAsignatura=${curso.idAsignatura}", e)
                "Asignatura #${curso.idAsignatura}"
            }

            android.util.Log.d("ASIG_DEBUG", "nombreAsignatura = $nombreAsignatura")

            val card = CursoCardDto(
                id = curso.id,
                codigo = curso.codigo,
                nombreAsignatura = nombreAsignatura,
                profesorId = curso.profesorId,
                contenido = curso.contenido
            )

            android.util.Log.d("CARD_DEBUG", "CursoCard = $card")
            card
        }
    }

    fun resolverCursos(
        cursosParametro: List<CursoResponseDto>,
        usuario: UserResponse,
        onResultado: (List<CursoResponseDto>) -> Unit = {}
    ) {
        viewModelScope.launch {
            cargando = true
            mensajeError = null
            try {
                val baseCursos = if (cursosParametro.isNotEmpty()) {
                    cursosParametro.toList()
                } else {
                    filtrarPorRol(
                        cursos = RetrofitClient.cursosApi.getCursos(),
                        usuario = usuario
                    )
                }

                cursosPersistidos = baseCursos
                cursosCards = construirCardsCursos(baseCursos)
                onResultado(cursosPersistidos)
            } catch (e: CancellationException) {
                throw e
            } catch (e: HttpException) {
                mensajeError = "Error al obtener cursos (${e.code()})"
            } catch (e: IOException) {
                mensajeError = "Error de conexión"
            } catch (e: Exception) {
                mensajeError = "Error inesperado al cargar cursos"
            } finally {
                cargando = false
            }
        }
    }

    private fun filtrarPorRol(
        cursos: List<CursoResponseDto>,
        usuario: UserResponse
    ): List<CursoResponseDto> {
        return when (usuario.rolId.trim().lowercase()) {
            "administrador", "admin" -> cursos
            "profesor" -> cursos.filter { it.profesorId == usuario.id }
            "alumno", "estudiante" -> cursos.filter { usuario.id in it.estudiantes }
            else -> emptyList()
        }
    }

    fun actualizarCurso(
        cursoId: Int,
        body: ActualizarCursoDto,
        usuario: UserResponse,
        cursoActual: CursoResponseDto? = null,
        onSuccess: (CursoResponseDto) -> Unit = {}
    ) {
        val rol = usuario.rolId.trim().lowercase()

        if (rol == "alumno" || rol == "estudiante") {
            mensajeError = "Los alumnos no tienen permiso para actualizar cursos"
            return
        }

        val cursoObjetivo = cursoActual ?: cursosPersistidos.find { it.id == cursoId }
        val contenidoNormalizado = body.contenido?.let { normalizarContenidoParaGuardar(it) }

        val bodyFinal: ActualizarCursoDto = when (rol) {
            "administrador", "admin" -> body.copy(contenido = contenidoNormalizado)
            "profesor" -> {
                if (cursoObjetivo != null && cursoObjetivo.profesorId != usuario.id) {
                    mensajeError = "Solo puedes actualizar el contenido de tus propios cursos"
                    return
                }
                if (contenidoNormalizado == null) {
                    mensajeError = "Como profesor solo puedes actualizar el contenido del curso"
                    return
                }
                ActualizarCursoDto(
                    codigo = null,
                    idAsignatura = null,
                    profesorId = null,
                    contenido = contenidoNormalizado,
                    estudiantes = null
                )
            }
            else -> {
                mensajeError = "Rol no autorizado para actualizar cursos"
                return
            }
        }

        viewModelScope.launch {
            cargando = true
            mensajeError = null
            try {
                val actualizado = RetrofitClient.cursosApi.patchCurso(
                    id = cursoId,
                    body = bodyFinal
                )
                cursosPersistidos = cursosPersistidos.map {
                    if (it.id == cursoId) actualizado else it
                }
                cursosCards = construirCardsCursos(cursosPersistidos)
                onSuccess(actualizado)
            } catch (e: CancellationException) {
                throw e
            } catch (e: HttpException) {
                mensajeError = "Error al actualizar curso (${e.code()})"
            } catch (e: IOException) {
                mensajeError = "Error de conexión al actualizar curso"
            } catch (e: Exception) {
                mensajeError = "Error inesperado al actualizar curso"
            } finally {
                cargando = false
            }
        }
    }

    fun eliminarCurso(
        cursoId: Int,
        usuario: UserResponse,
        onSuccess: () -> Unit = {}
    ) {
        val rol = usuario.rolId.trim().lowercase()
        if (rol != "administrador" && rol != "admin") {
            mensajeError = "Solo los administradores pueden eliminar cursos"
            return
        }

        viewModelScope.launch {
            cargando = true
            mensajeError = null
            try {
                RetrofitClient.cursosApi.deleteCurso(cursoId)
                cursosPersistidos = cursosPersistidos.filterNot { it.id == cursoId }
                cursosCards = cursosCards.filterNot { it.id == cursoId }
                onSuccess()
            } catch (e: CancellationException) {
                throw e
            } catch (e: HttpException) {
                mensajeError = "Error al eliminar curso (${e.code()})"
            } catch (e: IOException) {
                mensajeError = "Error de conexión al eliminar curso"
            } catch (e: Exception) {
                mensajeError = "Error inesperado al eliminar curso"
            } finally {
                cargando = false
            }
        }
    }
}