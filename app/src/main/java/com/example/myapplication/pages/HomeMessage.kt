package com.example.myapplication.pages

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.componentes.ChatCard
import com.example.myapplication.componentes.CursoCardDto
import com.example.myapplication.componentes.wiemodels.perfilWimodels.MensajesViewModel
import com.example.myapplication.dtos.MensajeHiloResponseDto
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import com.example.myapplication.componentes.formatearFechaChat

@Composable
fun mensajes(
    usuarioId: Int,
    rolId: String? = null,
    cursoId: Int? = null,
    hilosIniciales: List<MensajeHiloResponseDto> = emptyList(),
    cursosDisponibles: List<CursoCardDto> = emptyList(),
    puedeIniciarChat: Boolean = true,
    onIniciarChat: (CursoCardDto) -> Unit = {},
    onChatClick: (MensajeHiloResponseDto) -> Unit,
    mensajesViewModel: MensajesViewModel = viewModel()
) {
    var mostrarSelectorCurso by remember { mutableStateOf(false) }

    LaunchedEffect(usuarioId, cursoId) {
        if (hilosIniciales.isEmpty() && cursoId != null) {
            mensajesViewModel.cargarHilosPorCurso(cursoId = cursoId)
        }
    }

    val fuenteHilos = if (hilosIniciales.isNotEmpty()) {
        hilosIniciales
    } else {
        mensajesViewModel.hilosCurso
    }

    val hilosDelUsuario = remember(fuenteHilos, usuarioId, rolId, cursoId) {
        val rolNormalizado = rolId?.trim()?.lowercase()
        fuenteHilos.filter { hilo ->
            val coincideCurso = cursoId == null || hilo.cursoId == cursoId
            val coincideUsuario = when (rolNormalizado) {
                "administrador", "admin" -> true
                else -> hilo.remitenteId == usuarioId || hilo.profesorId == usuarioId
            }
            coincideCurso && coincideUsuario
        }
    }

    // Traer los nombres de remitente y profesor de los hilos que se muestran en la lista
    LaunchedEffect(hilosDelUsuario) {
        mensajesViewModel.cargarNombresDeHilos(hilosDelUsuario)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(red = 242, green = 242, blue = 242)),
        contentAlignment = Alignment.Center
    ) {
        when {
            mensajesViewModel.cargando && fuenteHilos.isEmpty() -> {
                CircularProgressIndicator(color = Color(0xFF1B5E20))
            }

            mensajesViewModel.mensajeError != null && fuenteHilos.isEmpty() -> {
                Text(
                    text = mensajesViewModel.mensajeError ?: "Error al cargar chats",
                    color = Color.Red,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(16.dp)
                )
            }

            hilosDelUsuario.isEmpty() -> {
                Text(
                    text = "No hay chats todavía.\nToca \"Nuevo chat\" para escribirle al profesor de un curso.",
                    color = Color.Gray,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(16.dp)
                )
            }

            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(all = 40.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(hilosDelUsuario, key = { it.id }) { hilo ->
                        val nombreDe = { id: Int ->
                            mensajesViewModel.nombresUsuario[id] ?: "Usuario #$id"
                        }

                        // Soy el profe -> muestro al remitente; soy el alumno -> muestro al profe
                        val titulo = when (usuarioId) {
                            hilo.profesorId -> nombreDe(hilo.remitenteId)
                            hilo.remitenteId -> nombreDe(hilo.profesorId)
                            else -> "${nombreDe(hilo.remitenteId)} → ${nombreDe(hilo.profesorId)}" // admin
                        }

                        // Nombre de la asignatura (los cards ya lo resuelven por idAsignatura)
                        val asignatura = cursosDisponibles
                            .find { it.id == hilo.cursoId }
                            ?.nombreAsignatura
                            ?: "Curso #${hilo.cursoId}"

                        // Último movimiento: la última respuesta si existe, si no el último mensaje
                        val ultimo = hilo.chats.lastOrNull()
                        val ultimaRespuesta = ultimo?.respuestas?.lastOrNull()
                        val preview = ultimaRespuesta?.texto ?: ultimo?.texto ?: "Sin mensajes todavía"
                        val fecha = ultimaRespuesta?.enviadoEn ?: ultimo?.enviadoEn ?: ""

                        ChatCard(
                            titulo = titulo,
                            asignatura = asignatura,
                            ultimoMensaje = preview,
                            fecha = formatearFechaChat(fecha),
                            onClick = { onChatClick(hilo) }
                        )
                    }
                }
            }
        }

        // Botón siempre visible (con o sin mensajes)
        if (puedeIniciarChat) {
            ExtendedFloatingActionButton(
                onClick = { mostrarSelectorCurso = true },
                containerColor = Color(0xFF1B5E20),
                contentColor = Color.White,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(20.dp)
            ) {
                Text("+ Nuevo chat", fontSize = 13.sp)
            }
        }
    }

    if (mostrarSelectorCurso) {
        AlertDialog(
            onDismissRequest = { mostrarSelectorCurso = false },
            title = { Text("Elige un curso", fontWeight = FontWeight.Bold) },
            text = {
                if (cursosDisponibles.isEmpty()) {
                    Text("No hay cursos disponibles.", color = Color.Gray, fontSize = 13.sp)
                } else {
                    LazyColumn {
                        items(cursosDisponibles, key = { it.id }) { curso ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        mostrarSelectorCurso = false
                                        onIniciarChat(curso)
                                    }
                                    .padding(vertical = 12.dp)
                            ) {
                                Text(curso.codigo, color = Color.Gray, fontSize = 12.sp)
                                Text(
                                    curso.nombreAsignatura,
                                    color = Color(0xFF1B5E20),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                            }
                            HorizontalDivider()
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { mostrarSelectorCurso = false }) {
                    Text("Cancelar", color = Color.Gray)
                }
            }
        )
    }
}