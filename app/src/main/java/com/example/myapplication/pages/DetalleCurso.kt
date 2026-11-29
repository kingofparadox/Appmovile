package com.example.myapplication.pages

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.componentes.CursoCardDto
import com.example.myapplication.componentes.contenidoRender
import com.example.myapplication.dtos.ContenidoItemDto
import com.example.myapplication.dtos.UserResponse
import java.util.UUID

@Composable
fun DetalleCursoScreen(
    curso: CursoCardDto,
    usuarioLogueado: UserResponse,
    onVolver: () -> Unit,
    onActualizarContenido: (List<ContenidoItemDto>) -> Unit = {}
) {
    val rolNormalizado = usuarioLogueado.rolId.trim().lowercase()
    val esAdmin = rolNormalizado == "administrador" || rolNormalizado == "admin"
    val esProfesorDelCurso = rolNormalizado == "profesor" && curso.profesorId == usuarioLogueado.id
    val puedeGestionarContenido = esAdmin || esProfesorDelCurso

    // Lista de contenidos reactiva en memoria volátil para este curso
    val listaContenidos = remember(curso.id) {
        mutableStateListOf<ContenidoItemDto>().apply {
            addAll(curso.contenido)
        }
    }

    // Conjunto reactivo para registrar qué enlaces (LINK) han sido marcados como revisados
    val elementosRevisados = remember(curso.id) {
        mutableStateSetOf<Int>()
    }

    // Cálculo del porcentaje de progreso (solo se evalúan elementos tipo LINK)
    val totalLinks = listaContenidos.count { it.tipo.equals("LINK", ignoreCase = true) }
    val linksRevisados = elementosRevisados.count { index ->
        index < listaContenidos.size && listaContenidos[index].tipo.equals("LINK", ignoreCase = true)
    }
    val progreso = if (totalLinks > 0) linksRevisados.toFloat() / totalLinks else 0f

    // Estados para modal de agregar/editar
    var mostrarDialogo by remember { mutableStateOf(false) }
    var indiceEnEdicion by remember { mutableStateOf<Int?>(null) }

    fun notificarCambios() {
        onActualizarContenido(listaContenidos.toList())
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(242, 242, 242))
            .padding(16.dp)
    ) {
        Button(
            onClick = onVolver,
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1B5E20)),
            shape = RoundedCornerShape(8.dp)
        ) {
            Text(text = "← Volver a Cursos", color = Color.White)
        }

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = "Código: ${curso.codigo}",
                    fontSize = 13.sp,
                    color = Color.Gray,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = curso.nombreAsignatura,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )

                Spacer(modifier = Modifier.height(16.dp))

                // BARRA DE PROGRESO DE AUTOAPRENDIZAJE
                if (totalLinks > 0) {
                    Text(
                        text = "Progreso de lectura/revisión: ${(progreso * 100).toInt()}%",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1B5E20)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { progreso },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp),
                        color = Color(0xFF1B5E20),
                        trackColor = Color(0xFFE0E0E0),
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                }

                HorizontalDivider(modifier = Modifier.padding(bottom = 16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Contenido del Curso:",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = Color(0xFF1B5E20)
                    )

                    if (puedeGestionarContenido) {
                        Button(
                            onClick = {
                                indiceEnEdicion = null
                                mostrarDialogo = true
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1B5E20)),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text("+ Agregar", fontSize = 12.sp, color = Color.White)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (listaContenidos.isEmpty()) {
                    Text(
                        text = "No hay contenido disponible para este curso.",
                        fontSize = 13.sp,
                        color = Color.Gray
                    )
                } else {
                    listaContenidos.forEachIndexed { index, item ->
                        val esLink = item.tipo.equals("LINK", ignoreCase = true)
                        val estaRevisado = elementosRevisados.contains(index)

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .then(
                                    if (esLink) {
                                        Modifier.clickable {
                                            if (estaRevisado) {
                                                elementosRevisados.remove(index)
                                            } else {
                                                elementosRevisados.add(index)
                                            }
                                        }
                                    } else {
                                        Modifier
                                    }
                                ),
                            colors = CardDefaults.cardColors(
                                containerColor = if (esLink && estaRevisado) Color(0xFFE8F5E9) else Color(242, 242, 242)
                            ),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Column(modifier = Modifier.padding(4.dp)) {
                                contenidoRender(item = item)

                                if (esLink) {
                                    Text(
                                        text = if (estaRevisado) "✔ Material revisado" else "○ Toca para marcar como revisado",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = if (estaRevisado) Color(0xFF2E7D32) else Color.Gray,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
                                    )
                                }

                                if (puedeGestionarContenido) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(end = 8.dp),
                                        horizontalArrangement = Arrangement.End
                                    ) {
                                        TextButton(onClick = {
                                            indiceEnEdicion = index
                                            mostrarDialogo = true
                                        }) {
                                            Text("Editar", fontSize = 11.sp, color = Color(0xFF1B5E20))
                                        }
                                        TextButton(onClick = {
                                            listaContenidos.removeAt(index)
                                            elementosRevisados.remove(index)
                                            notificarCambios()
                                        }) {
                                            Text("Eliminar", fontSize = 11.sp, color = Color.Red)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (mostrarDialogo && puedeGestionarContenido) {
        val itemActual = indiceEnEdicion?.let { idx -> listaContenidos.getOrNull(idx) }

        DialogoFormularioContenidoItem(
            contenidoInicial = itemActual,
            onDismiss = {
                mostrarDialogo = false
                indiceEnEdicion = null
            },
            onGuardar = { titulo, tipo, url ->
                val nuevoItem = ContenidoItemDto(
                    id = itemActual?.id ?: UUID.randomUUID().toString(),
                    titulo = titulo,
                    tipo = tipo,
                    url = url
                )
                val idx = indiceEnEdicion
                if (idx == null) {
                    listaContenidos.add(nuevoItem)
                } else if (idx in listaContenidos.indices) {
                    listaContenidos[idx] = nuevoItem
                }
                notificarCambios()
                mostrarDialogo = false
                indiceEnEdicion = null
            }
        )
    }
}

@Composable
private fun DialogoFormularioContenidoItem(
    contenidoInicial: ContenidoItemDto?,
    onDismiss: () -> Unit,
    onGuardar: (titulo: String, tipo: String, url: String) -> Unit
) {
    var tituloInput by remember(contenidoInicial) { mutableStateOf(contenidoInicial?.titulo ?: "") }
    var tipoInput by remember(contenidoInicial) { mutableStateOf(contenidoInicial?.tipo ?: "LINK") }
    var urlInput by remember(contenidoInicial) { mutableStateOf(contenidoInicial?.url ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (contenidoInicial == null) "Agregar Contenido" else "Editar Contenido",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = tituloInput,
                    onValueChange = { tituloInput = it },
                    label = { Text("Título") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = tipoInput,
                    onValueChange = { tipoInput = it.uppercase() },
                    label = { Text("Tipo (LINK, PDF, VIDEO, OTRO)") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = urlInput,
                    onValueChange = { urlInput = it },
                    label = { Text("URL o referencia") },
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (tituloInput.isNotBlank() && tipoInput.isNotBlank() && urlInput.isNotBlank()) {
                        onGuardar(tituloInput.trim(), tipoInput.trim(), urlInput.trim())
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1B5E20))
            ) {
                Text("Guardar", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = Color.Gray)
            }
        }
    )
}