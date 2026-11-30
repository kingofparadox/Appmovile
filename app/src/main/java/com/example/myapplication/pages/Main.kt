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
        VistaLog(vistaLogin = logVista) { usuarioAutenticado: UserResponse ->
            sessionViewModel.iniciarSesion(usuarioAutenticado)
        }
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
                    usuario = usuario,
                    cursoViewModel = cursoViewModel
                )
            }
            composable(Rutas.Perfil.route) {
                PerfilVita(
                    user = usuario,
                    LogOut = onLogut,
                    Save = { _ -> }
                )
            }
            composable(Rutas.Mensajes.route) {
                MensajesRu(
                    usuario = usuario,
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
    nombresAsignaturaPorId: Map<Int, String> = emptyMap(),
    cursoViewModel: CursoViewModel = viewModel()
) {
    val scope = rememberCoroutineScope()
    var cursoSeleccionadoId by remember { mutableStateOf<Int?>(null) }

    LaunchedEffect(usuario.id, usuario.rolId, cursosIniciales) {
        cursoViewModel.resolverCursos(
            cursosParametro = cursosIniciales,
            usuario = usuario
        )
    }

    val cards = remember(cursoViewModel.cursosPersistidos, nombresAsignaturaPorId) {
        cursoViewModel.cursosPersistidos.map { curso ->
            val nombreAsig = nombresAsignaturaPorId[curso.idAsignatura]
                ?: "Asignatura #${curso.idAsignatura}"
            curso.toCursoCardDto(nombreAsig)
        }
    }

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
            onCrearCurso = { codigo, _, profesorId ->
                scope.launch {
                    try {
                        val idAsignaturaInferido = (nombresAsignaturaPorId.entries
                            .firstOrNull { (_, nombre) -> nombre.equals(codigo, ignoreCase = true) }
                            ?.key) ?: 1
                        RetrofitClient.cursosApi.postCurso(
                            CursoCreateDto(
                                codigo = codigo,
                                idAsignatura = idAsignaturaInferido,
                                profesorId = profesorId,
                                contenido = emptyList(),
                                estudiantes = emptyList()
                            )
                        )
                        cursoViewModel.resolverCursos(
                            cursosParametro = emptyList(),
                            usuario = usuario
                        )
                    } catch (_: Exception) {
                        // El ViewModel o pantalla puede mostrar estado si se requiere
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
    mensajesViewModel: MensajesViewModel = viewModel()
) {
    var hiloSeleccionadoId by remember { mutableStateOf<Int?>(null) }

    val hiloActual: MensajeHiloResponseDto? = hiloSeleccionadoId?.let { id ->
        mensajesViewModel.hilosCurso.find { it.id == id }
    }

    if (hiloActual == null) {
        mensajes(
            usuarioId = usuario.id,
            rolId = usuario.rolId,
            cursoId = cursoId,
            onChatClick = { hilo ->
                hiloSeleccionadoId = hilo.id
            },
            mensajesViewModel = mensajesViewModel
        )
    } else {
        DetalleMensaje(
            hilo = hiloActual,
            usuarioLogueado = usuario,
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