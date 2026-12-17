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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.componentes.CursoCardDto
import com.example.myapplication.componentes.ProgresoRevisadoCache
import com.example.myapplication.componentes.abrirEnlace
import com.example.myapplication.componentes.contenidoRender
import com.example.myapplication.componentes.wiemodels.perfilWimodels.ArchivosViewModel
import com.example.myapplication.componentes.wiemodels.perfilWimodels.abrirArchivo
import com.example.myapplication.dtos.ContenidoItemDto
import com.example.myapplication.dtos.UserResponse
import java.util.UUID

@Composable
fun DetalleCursoScreen(
    curso: CursoCardDto,
    usuarioLogueado: UserResponse,
    archivosViewModel: ArchivosViewModel,
    onVolver: () -> Unit,
    onActualizarContenido: (List<ContenidoItemDto>) -> Unit = {}
) {
    val context = LocalContext.current
    val rolNormalizado = usuarioLogueado.rolId.trim().lowercase()
    val esAdmin = rolNormalizado == "administrador" || rolNormalizado == "admin"
    val esProfesorDelCurso = rolNormalizado == "profesor" && curso.profesorId == usuarioLogueado.id
    val puedeGestionarContenido = esAdmin || esProfesorDelCurso

    val cacheProgreso = remember(context) {
        ProgresoRevisadoCache(context.applicationContext)
    }
    val claveProgreso = remember(curso.id, usuarioLogueado.id) {
        "u_${usuarioLogueado.id}_c_${curso.id}"
    }

    val listaContenidos = remember(curso.id) {
        mutableStateListOf<ContenidoItemDto>().apply {
            addAll(curso.contenido)
        }
    }

    val idsRevisados = remember(curso.id, usuarioLogueado.id) {
        mutableStateSetOf<String>()
    }

    LaunchedEffect(claveProgreso) {
        idsRevisados.clear()
        idsRevisados.addAll(cacheProgreso.cargarIds(claveProgreso))
    }

    // Excluye elementos tipo TEXTO/TEXT: solo cuentan enlaces y archivos/multimedia
    val clavesEvaluables = listaContenidos.mapIndexedNotNull { idx, item ->
        val tipoUpper = item.tipo.trim().uppercase()
        if (tipoUpper in setOf("TEXTO", "TEXT")) {
            null
        } else {
            item.id ?: "item_$idx"
        }
    }
    val totalContenidos = clavesEvaluables.size
    val contenidosRevisados = clavesEvaluables.count { it in idsRevisados }
    val progreso = if (totalContenidos > 0) contenidosRevisados.toFloat() / totalContenidos else 0f

    var mostrarDialogo by remember { mutableStateOf(false) }
    var indiceEnEdicion by remember { mutableStateOf<Int?>(null) }

    val errorDescarga = archivosViewModel.mensajeError

    fun notificarCambios() {
        onActualizarContenido(listaContenidos.toList())
    }

    fun persistirRevisados() {
        cacheProgreso.guardarIds(claveProgreso, idsRevisados.toSet())
    }

    fun marcarComoRevisado(clave: String) {
        if (idsRevisados.add(clave)) {
            persistirRevisados()
        }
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

                if (totalContenidos > 0) {
                    Text(
                        text = "Progreso del curso: ${(progreso * 100).toInt()}% ($contenidosRevisados/$totalContenidos)",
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

                if (!errorDescarga.isNullOrBlank()) {
                    Text(
                        text = errorDescarga,
                        fontSize = 12.sp,
                        color = Color.Red,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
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
                        val tipoUpper = item.tipo.trim().uppercase()
                        val esTexto = tipoUpper in setOf("TEXTO", "TEXT")
                        val esLink = tipoUpper in setOf("LINK", "ENLACE", "URL")
                        val claveItem = item.id ?: "item_$index"
                        val estaRevisado = !esTexto && claveItem in idsRevisados

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .then(
                                    if (esLink) {
                                        Modifier.clickable {
                                            // Abre el enlace y lo cuenta como revisado
                                            abrirEnlace(context, item.url.orEmpty())
                                            marcarComoRevisado(claveItem)
                                        }
                                    } else {
                                        Modifier
                                    }
                                ),
                            colors = CardDefaults.cardColors(
                                containerColor = if (estaRevisado) Color(0xFFE8F5E9) else Color(242, 242, 242)
                            ),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Column(modifier = Modifier.padding(4.dp)) {
                                contenidoRender(
                                    item = item,
                                    descargandoArchivoId = archivosViewModel.archivoDescargandoId,
                                    onDescargarArchivo = { archivo ->
                                        marcarComoRevisado(claveItem)
                                        archivosViewModel.bajarArchivo(
                                            archivo = archivo,
                                            resolver = context.contentResolver,
                                            onSuccess = { uri ->
                                                abrirArchivo(context, uri, archivo.mediaType)
                                            }
                                        )
                                    }
                                )

                                if (!esTexto) {
                                    if (estaRevisado) {
                                        Text(
                                            text = "✔ Revisado",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = Color(0xFF2E7D32),
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
                                        )
                                    } else if (esLink) {
                                        Text(
                                            text = "○ Toca para abrir el enlace",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = Color.Gray,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
                                        )
                                    }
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
                                            idsRevisados.remove(claveItem)
                                            persistirRevisados()
                                            listaContenidos.removeAt(index)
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

        DialogoFormularioContenido(
            contenidoInicial = itemActual,
            usuario = usuarioLogueado,
            archivosViewModel = archivosViewModel,
            onDismiss = {
                mostrarDialogo = false
                indiceEnEdicion = null
            },
            onGuardar = { itemGuardado: ContenidoItemDto ->
                val esTextoOLink = itemGuardado.tipo.trim().uppercase() in setOf(
                    "TEXTO", "TEXT", "LINK", "ENLACE", "URL"
                )
                val idFinal = itemActual?.id
                    ?: itemGuardado.id?.takeIf { it.isNotBlank() }
                    ?: UUID.randomUUID().toString()

                val itemLimpio = ContenidoItemDto(
                    id = idFinal,
                    titulo = itemGuardado.titulo,
                    tipo = itemGuardado.tipo,
                    url = itemGuardado.url,
                    contenidoMultimedia = if (esTextoOLink) null else itemGuardado.contenidoMultimedia
                )

                val idx = indiceEnEdicion
                if (idx == null) {
                    listaContenidos.add(itemLimpio)
                } else if (idx in listaContenidos.indices) {
                    listaContenidos[idx] = itemLimpio
                }
                notificarCambios()
                mostrarDialogo = false
                indiceEnEdicion = null
            }
        )
    }
}