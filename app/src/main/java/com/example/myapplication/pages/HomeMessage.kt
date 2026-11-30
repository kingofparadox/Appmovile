package com.example.myapplication.pages

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.componentes.ChatCard
import com.example.myapplication.componentes.wiemodels.perfilWimodels.MensajesViewModel
import com.example.myapplication.dtos.MensajeHiloResponseDto

@Composable
fun mensajes(
    usuarioId: Int,
    rolId: String? = null,
    cursoId: Int? = null,
    hilosIniciales: List<MensajeHiloResponseDto> = emptyList(),
    onChatClick: (MensajeHiloResponseDto) -> Unit,
    mensajesViewModel: MensajesViewModel = viewModel()
) {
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
                    text = "No hay chats para este usuario.",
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
                        ChatCard(
                            hilo = hilo,
                            onClick = { onChatClick(hilo) }
                        )
                    }
                }
            }
        }
    }
}