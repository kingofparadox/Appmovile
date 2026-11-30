package com.example.myapplication.pages

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.myapplication.apis.RetrofitClient
import com.example.myapplication.componentes.CursoCardDto
import com.example.myapplication.componentes.Rutas
import com.example.myapplication.componentes.logicaLogin
import com.example.myapplication.componentes.nanbar
import com.example.myapplication.componentes.wiemodels.perfilWimodels.CursoViewModel
import com.example.myapplication.componentes.wiemodels.perfilWimodels.MensajesViewModel
import com.example.myapplication.componentes.toCursoCardDto
import com.example.myapplication.dtos.ActualizarCursoDto
import com.example.myapplication.dtos.CursoCreateDto
import com.example.myapplication.dtos.CursoResponseDto
import com.example.myapplication.dtos.MensajeHiloResponseDto
import com.example.myapplication.dtos.UserResponse
import com.example.myapplication.pages.DetalleCursoScreen
import com.example.myapplication.pages.DetalleMensaje
import com.example.myapplication.pages.HomeCursos
import com.example.myapplication.pages.PerfilVita
import com.example.myapplication.pages.VistaLog
import com.example.myapplication.pages.mensajes
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class SessionViewModel : ViewModel() {
    var usuarioLogeado by mutableStateOf<UserResponse?>(null)
        private set

    fun iniciarSesion(usuario: UserResponse) {
        usuarioLogeado = usuario
    }

    fun cerrarSesion() {
        usuarioLogeado = null
    }
}

@Composable
fun Main(sessionViewModel: SessionViewModel = viewModel()) {
    val logVista: logicaLogin = viewModel()
    val usuario: UserResponse? = sessionViewModel.usuarioLogeado

    if (usuario == null) {
        // Login y registro unidos, separados de las rutas principales
        AuthFlow(
            vistaLogin = logVista,
            onLoginExitoso = { usuarioAutenticado: UserResponse ->
                sessionViewModel.iniciarSesion(usuarioAutenticado)
            }
        )
    } else {
        inicio(
            usuario = usuario,
            onLogut = { sessionViewModel.cerrarSesion() }
        )
    }
}

@Composable
fun inicio(
    usuario: UserResponse,
    onLogut: () -> Unit = {}
) {
    val navController = rememberNavController()
    val cursoViewModel: CursoViewModel = viewModel()
    val mensajesViewModel: MensajesViewModel = viewModel()
    var usuarioActual by remember(usuario) { mutableStateOf(usuario) }

    Scaffold(
        bottomBar = { nanbar(navController = navController) }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Rutas.Asignaturas.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Rutas.Asignaturas.route) {
                CursosRu(
                    usuario = usuarioActual,
                    cursoViewModel = cursoViewModel
                )
            }
            composable(Rutas.Perfil.route) {
                PerfilVita(
                    user = usuarioActual,
                    LogOut = onLogut,
                    Save = { usuarioActualizado ->
                        usuarioActual = usuarioActualizado
                    }
                )
            }
            composable(Rutas.Mensajes.route) {
                MensajesRu(
                    usuario = usuarioActual,
                    mensajesViewModel = mensajesViewModel
                )
            }
        }
    }
}


@Composable
fun CursosRu(
    usuario: UserResponse,
    cursosIniciales: List<CursoResponseDto> = emptyList(),
    cursoViewModel: CursoViewModel = viewModel()
) {
    val scope = rememberCoroutineScope()
    var cursoSeleccionadoId by remember { mutableStateOf<Int?>(null) }

    // El ViewModel trae los cursos y construye los cards dentro de su corrutina
    LaunchedEffect(usuario.id, usuario.rolId, cursosIniciales) {
        cursoViewModel.resolverCursos(
            cursosParametro = cursosIniciales,
            usuario = usuario
        )
    }

    // Una sola declaración de cards: se lee del estado del ViewModel
    val cards = cursoViewModel.cursosCards

    val cursoSeleccionadoCard = cursoSeleccionadoId?.let { id ->
        cards.find { it.id == id }
    }

    if (cursoSeleccionadoCard == null) {
        HomeCursos(
            cursosIniciales = cards,
            usuarioLogueado = usuario,
            onCursoClick = { card ->
                cursoSeleccionadoId = card.id
            },
            onCrearCurso = { codigo, nombreAsignatura, profesorId ->
                scope.launch {
                    try {
                        // Buscar el idAsignatura comparando el NOMBRE escrito con los nombres de los cards
                        val idAsignatura = cursoViewModel.cursosPersistidos
                            .firstOrNull { curso ->
                                cards.find { it.id == curso.id }
                                    ?.nombreAsignatura
                                    .equals(nombreAsignatura, ignoreCase = true)
                            }
                            ?.idAsignatura

                        if (idAsignatura == null) {
                            android.util.Log.e(
                                "CREAR_CURSO",
                                "No se encontró la asignatura '$nombreAsignatura'"
                            )
                            return@launch
                        }

                        RetrofitClient.cursosApi.postCurso(
                            CursoCreateDto(
                                codigo = codigo,
                                idAsignatura = idAsignatura,
                                profesorId = profesorId,
                                contenido = emptyList(),
                                estudiantes = emptyList()
                            )
                        )

                        // Refrescar la lista desde el backend
                        cursoViewModel.resolverCursos(
                            cursosParametro = emptyList(),
                            usuario = usuario
                        )
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        android.util.Log.e("CREAR_CURSO", "Error al crear curso", e)
                    }
                }
            }
        )
    } else {
        DetalleCursoScreen(
            curso = cursoSeleccionadoCard,
            usuarioLogueado = usuario,
            onVolver = {
                cursoSeleccionadoId = null
            },
            onActualizarContenido = { nuevoContenido ->
                cursoViewModel.actualizarCurso(
                    cursoId = cursoSeleccionadoCard.id,
                    body = ActualizarCursoDto(contenido = nuevoContenido),
                    usuario = usuario
                )
            }
        )
    }
}
@Composable
fun MensajesRu(
    usuario: UserResponse,
    cursoId: Int? = null,
    mensajesViewModel: MensajesViewModel = viewModel(),
    cursoViewModel: CursoViewModel = viewModel()
) {
    var hiloSeleccionadoId by remember { mutableStateOf<Int?>(null) }

    val hiloActual: MensajeHiloResponseDto? = hiloSeleccionadoId?.let { id ->
        mensajesViewModel.hilosCurso.find { it.id == id }
    }

    // 1) Cargar los cursos si todavía no están
    LaunchedEffect(usuario.id, usuario.rolId) {
        if (cursoViewModel.cursosCards.isEmpty()) {
            cursoViewModel.resolverCursos(
                cursosParametro = emptyList(),
                usuario = usuario
            )
        }
    }

    // 2) Cargar los hilos del usuario (alumno: remitenteId, profesor: profesorId)
    LaunchedEffect(cursoViewModel.cursosCards, cursoId) {
        if (cursoId == null) {
            mensajesViewModel.cargarHilosDelUsuario(
                usuario = usuario,
                cursoIds = cursoViewModel.cursosCards.map { it.id }
            )
        }
    }

    // 3) Cargar los nombres de los usuarios que aparecen en el hilo abierto
    LaunchedEffect(hiloActual) {
        hiloActual?.let { mensajesViewModel.cargarNombresUsuarios(it) }
    }

    if (hiloActual == null) {
        mensajes(
            usuarioId = usuario.id,
            rolId = usuario.rolId,
            cursoId = cursoId,
            cursosDisponibles = cursoViewModel.cursosCards,
            onIniciarChat = { curso ->
                mensajesViewModel.iniciarConversacion(
                    cursoId = curso.id,
                    profesorId = curso.profesorId,
                    remitenteId = usuario.id,
                    onListo = { hilo -> hiloSeleccionadoId = hilo.id }
                )
            },
            onChatClick = { hilo ->
                hiloSeleccionadoId = hilo.id
            },
            mensajesViewModel = mensajesViewModel
        )
    } else {
        DetalleMensaje(
            hilo = hiloActual,
            usuarioLogueado = usuario,
            cursoLabel = cursoViewModel.cursosCards
                .find { it.id == hiloActual.cursoId }
                ?.let { "${it.codigo} - ${it.nombreAsignatura}" }
                ?: "Curso #${hiloActual.cursoId}",
            nombreDe = { id -> mensajesViewModel.nombresUsuario[id] ?: "Usuario #$id" },
            onVolver = {
                hiloSeleccionadoId = null
            },
            onEnviarMensaje = { texto ->
                mensajesViewModel.enviarMensajeAChat(
                    hiloId = hiloActual.id,
                    autorId = usuario.id,
                    texto = texto,
                    usuarioFiltro = usuario
                )
            },
            onResponderMensaje = { mensajeId, textoRespuesta ->
                mensajesViewModel.agregarRespuestaEnHilo(
                    hiloId = hiloActual.id,
                    mensajeId = mensajeId,
                    autorId = usuario.id,
                    textoRespuesta = textoRespuesta,
                    usuarioFiltro = usuario
                )
            }
        )
    }
}