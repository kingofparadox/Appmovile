package com.example.myapplication.pages

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.componentes.contenidoRender
import com.example.myapplication.dtos.ContenidoItemDto
import java.util.UUID

@Composable
fun ItemContenidoConAcciones(
    item: ContenidoItemDto,
    puedeEditar: Boolean,
    onEditar: (ContenidoItemDto) -> Unit,
    onEliminar: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = Color(242, 242, 242)),
        shape = RoundedCornerShape(6.dp)
    ) {
        Column(modifier = Modifier.padding(8.dp)) {
            contenidoRender(item = item)

            if (puedeEditar) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = { onEditar(item) }) {
                        Text("Editar", fontSize = 12.sp, color = Color(0xFF1B5E20))
                    }
                    TextButton(onClick = onEliminar) {
                        Text("Eliminar", fontSize = 12.sp, color = Color.Red)
                    }
                }
            }
        }
    }
}

@Composable
fun DialogoFormularioContenido(
    contenidoInicial: ContenidoItemDto? = null,
    onDismiss: () -> Unit,
    onGuardar: (ContenidoItemDto) -> Unit
) {
    var titulo by remember(contenidoInicial) {
        mutableStateOf(contenidoInicial?.titulo ?: "")
    }
    var tipo by remember(contenidoInicial) {
        mutableStateOf(contenidoInicial?.tipo?.uppercase() ?: "TEXTO")
    }
    var textoContenido by remember(contenidoInicial) {
        mutableStateOf(contenidoInicial?.url ?: "")
    }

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
                    value = titulo,
                    onValueChange = { titulo = it },
                    label = { Text("Título") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Tipo de Contenido:", fontSize = 12.sp, color = Color.Gray)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = tipo == "TEXTO",
                        onClick = { tipo = "TEXTO" },
                        label = { Text("TEXTO") }
                    )
                    FilterChip(
                        selected = tipo == "LINK",
                        onClick = { tipo = "LINK" },
                        label = { Text("LINK") }
                    )
                }
                OutlinedTextField(
                    value = textoContenido,
                    onValueChange = { textoContenido = it },
                    label = { Text("Contenido / Enlace") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val tituloFinal = titulo.trim().ifBlank {
                        if (tipo == "LINK") "Enlace" else "Nota"
                    }
                    if (textoContenido.isNotBlank()) {
                        onGuardar(
                            ContenidoItemDto(
                                id = contenidoInicial?.id ?: UUID.randomUUID().toString(),
                                titulo = tituloFinal,
                                tipo = tipo,
                                url = textoContenido.trim()
                            )
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1B5E20))
            ) {
                Text("Guardar", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}