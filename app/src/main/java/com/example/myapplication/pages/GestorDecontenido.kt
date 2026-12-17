package com.example.myapplication.pages

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.componentes.contenidoRender
import com.example.myapplication.componentes.wiemodels.perfilWimodels.ArchivosViewModel
import com.example.myapplication.dtos.ContenidoItemDto
import com.example.myapplication.dtos.StoredFileDto
import com.example.myapplication.dtos.UserResponse
import java.util.UUID

private val VerdePrincipal = Color(0xFF1B5E20)
private val GrisTarjeta = Color(242, 242, 242)

private fun esTipoTextoOLink(tipo: String): Boolean {
    return tipo.trim().uppercase() in setOf("TEXTO", "TEXT", "LINK", "ENLACE", "URL")
}

private fun resolverNombreArchivo(context: Context, uri: Uri): String {
    var nombre: String? = null
    context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
        val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
        if (idx >= 0 && cursor.moveToFirst()) {
            nombre = cursor.getString(idx)
        }
    }
    return nombre?.takeIf { it.isNotBlank() } ?: "archivo_${System.currentTimeMillis()}"
}

@Composable
fun ItemContenidoConAcciones(
    item: ContenidoItemDto,
    puedeEditar: Boolean,
    archivosViewModel: ArchivosViewModel? = null,
    onEditar: (ContenidoItemDto) -> Unit,
    onEliminar: () -> Unit
) {
    val context = LocalContext.current
    val descargandoId = archivosViewModel?.archivoDescargandoId

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = GrisTarjeta),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(modifier = Modifier.padding(8.dp)) {
            contenidoRender(
                item = item,
                descargandoArchivoId = descargandoId,
                onDescargarArchivo = { archivo ->
                    archivosViewModel?.bajarArchivo(
                        archivo = archivo,
                        resolver = context.contentResolver
                    )
                }
            )

            if (puedeEditar) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = { onEditar(item) }) {
                        Text("Editar", fontSize = 12.sp, color = VerdePrincipal)
                    }
                    TextButton(onClick = onEliminar) {
                        Text("Eliminar", fontSize = 12.sp, color = Color.Red)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DialogoFormularioContenido(
    contenidoInicial: ContenidoItemDto? = null,
    usuario: UserResponse,
    archivosViewModel: ArchivosViewModel,
    onDismiss: () -> Unit,
    onGuardar: (ContenidoItemDto) -> Unit
) {
    val context = LocalContext.current

    var titulo by remember(contenidoInicial) {
        mutableStateOf(contenidoInicial?.titulo ?: "")
    }
    var tipo by remember(contenidoInicial) {
        mutableStateOf(contenidoInicial?.tipo?.uppercase() ?: "TEXTO")
    }
    var textoContenido by remember(contenidoInicial) {
        mutableStateOf(contenidoInicial?.url.orEmpty())
    }
    var archivoSubido by remember(contenidoInicial) {
        mutableStateOf<StoredFileDto?>(
            if (contenidoInicial != null && !esTipoTextoOLink(contenidoInicial.tipo)) {
                contenidoInicial.contenidoMultimedia
            } else {
                null
            }
        )
    }

    val esMultimedia = !esTipoTextoOLink(tipo)
    val subiendo = archivosViewModel?.subiendo == true
    val errorArchivo = archivosViewModel?.mensajeError

    val lanzarSubida: (Uri) -> Unit = { uri ->
        if (usuario != null && archivosViewModel != null) {
            val nombre = resolverNombreArchivo(context, uri)
            if (titulo.isBlank()) {
                titulo = nombre.substringBeforeLast(".")
            }
            archivosViewModel.subirArchivo(
                uri = uri,
                nombreArchivo = nombre,
                usuario = usuario,
                resolver = context.contentResolver
            ) { dto ->
                archivoSubido = dto
                textoContenido = dto.id
            }
        }
    }

    val launcherArchivo = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        uri?.let(lanzarSubida)
    }

    val launcherFotoVideo = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        uri?.let(lanzarSubida)
    }

    val puedeGuardar = !subiendo && if (esMultimedia) {
        archivoSubido != null || textoContenido.isNotBlank()
    } else {
        textoContenido.isNotBlank()
    }

    AlertDialog(
        onDismissRequest = {
            if (!subiendo) onDismiss()
        },
        title = {
            Text(
                text = if (contenidoInicial == null) "Agregar Contenido" else "Editar Contenido",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = titulo,
                    onValueChange = { titulo = it },
                    label = { Text("Título") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Tipo de Contenido:", fontSize = 12.sp, color = Color.Gray)

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf("TEXTO", "LINK", "ARCHIVO").forEach { opcion ->
                        FilterChip(
                            selected = tipo == opcion,
                            onClick = {
                                tipo = opcion
                                if (esTipoTextoOLink(opcion)) {
                                    archivoSubido = null
                                }
                            },
                            label = { Text(opcion) }
                        )
                    }
                }

                if (!esMultimedia) {
                    OutlinedTextField(
                        value = textoContenido,
                        onValueChange = { textoContenido = it },
                        label = {
                            Text(if (tipo == "LINK") "Enlace (URL)" else "Contenido de texto")
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { launcherArchivo.launch(arrayOf("*/*")) },
                            enabled = !subiendo && usuario != null && archivosViewModel != null,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Archivo", fontSize = 12.sp)
                        }

                        OutlinedButton(
                            onClick = { launcherFotoVideo.launch(arrayOf("image/*", "video/*")) },
                            enabled = !subiendo && usuario != null && archivosViewModel != null,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Foto / Video", fontSize = 12.sp)
                        }
                    }

                    if (subiendo) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = VerdePrincipal
                            )
                            Text("Subiendo archivo...", fontSize = 12.sp, color = Color.DarkGray)
                        }
                    }

                    archivoSubido?.let { file ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = GrisTarjeta),
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(8.dp)) {
                                Text(
                                    text = file.filename,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(51, 51, 51)
                                )
                                if (file.mediaType.isNotBlank()) {
                                    Text(
                                        text = file.mediaType,
                                        fontSize = 11.sp,
                                        color = Color.Gray
                                    )
                                }
                            }
                        }
                    }

                    if (!errorArchivo.isNullOrBlank()) {
                        Text(
                            text = errorArchivo,
                            fontSize = 12.sp,
                            color = Color.Red
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val tituloFinal = titulo.trim().ifBlank {
                        when {
                            tipo == "LINK" -> "Enlace"
                            esMultimedia -> archivoSubido?.filename ?: "Archivo"
                            else -> "Nota"
                        }
                    }
                    val multimediaFinal = if (esMultimedia) archivoSubido else null
                    val urlFinal = if (esMultimedia) {
                        (multimediaFinal?.id ?: textoContenido).trim()
                    } else {
                        textoContenido.trim()
                    }

                    if (urlFinal.isNotBlank() || multimediaFinal != null) {
                        onGuardar(
                            ContenidoItemDto(
                                id = contenidoInicial?.id ?: UUID.randomUUID().toString(),
                                titulo = tituloFinal,
                                tipo = tipo,
                                url = urlFinal,
                                contenidoMultimedia = multimediaFinal
                            )
                        )
                    }
                },
                enabled = puedeGuardar,
                colors = ButtonDefaults.buttonColors(containerColor = VerdePrincipal)
            ) {
                Text("Guardar", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !subiendo
            ) {
                Text("Cancelar")
            }
        }
    )
}