package com.example.myapplication.pages

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.componentes.BarraTexto
import com.example.myapplication.componentes.formatearFechaChat
import com.example.myapplication.dtos.MensajeChatDto
import com.example.myapplication.dtos.MensajeHiloResponseDto
import com.example.myapplication.dtos.UserResponse


@Composable
fun DetalleMensaje(
    hilo: MensajeHiloResponseDto,
    usuarioLogueado: UserResponse,
    onVolver: () -> Unit,
    onEnviarMensaje: (texto: String) -> Unit = {},
    onResponderMensaje: (mensajeId: String, textoRespuesta: String) -> Unit = { _, _ -> },
    cursoLabel: String = "Curso #${hilo.cursoId}",
    nombreDe: (Int) -> String = { "Usuario #$it" }
) {
    var textoRespuesta by remember { mutableStateOf("") }
    var mensajeObjetivoId by remember { mutableStateOf<String?>(null) }

    val ultimoMensaje = hilo.chats.lastOrNull()
    val mensajeRespondiendo = mensajeObjetivoId?.let { id -> hilo.chats.find { it.id == id } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(242, 242, 242))
            .padding(16.dp)
            .imePadding()
    ) {
        Button(
            onClick = onVolver,
            colors = ButtonDefaults.buttonColors(containerColor = Color(50, 114, 54, 255)),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text(text = "<- volver", color = Color.White)
        }

        Spacer(Modifier.height(16.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                // Encabezado: la asignatura ocupa el espacio sobrante y la fecha nunca se parte
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = cursoLabel,
                        color = Color(27, 94, 32),
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = formatearFechaChat(ultimoMensaje?.enviadoEn.orEmpty()),
                        color = Color.Gray,
                        fontSize = 12.sp,
                        maxLines = 1
                    )
                }

                Spacer(Modifier.height(8.dp))

                Text(
                    text = "De: ${nombreDe(hilo.remitenteId)}  →  Para: Prof. ${nombreDe(hilo.profesorId)}",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    color = Color.DarkGray
                )

                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 12.dp),
                    thickness = 1.dp,
                    color = Color(224, 224, 224)
                )

                if (hilo.chats.isEmpty()) {
                    Text(
                        text = "No hay mensajes en este hilo todavía.",
                        fontSize = 13.sp,
                        color = Color.Gray
                    )
                } else {
                    hilo.chats.forEach { msg: MensajeChatDto ->
                        val autorEtiqueta = when (msg.autorId) {
                            usuarioLogueado.id -> "Tú"
                            hilo.profesorId -> "Prof. ${nombreDe(msg.autorId)}"
                            else -> nombreDe(msg.autorId)
                        }

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFFAF9F6)),
                            shape = RoundedCornerShape(8.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = autorEtiqueta,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(27, 94, 32),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = formatearFechaChat(msg.enviadoEn),
                                        fontSize = 11.sp,
                                        color = Color.Gray,
                                        maxLines = 1
                                    )
                                }

                                Spacer(Modifier.height(6.dp))

                                Text(
                                    text = msg.texto,
                                    fontSize = 14.sp,
                                    color = Color(51, 51, 51),
                                    lineHeight = 22.sp
                                )

                                val respuestas = msg.respuestas.orEmpty()
                                if (respuestas.isNotEmpty()) {
                                    Spacer(Modifier.height(10.dp))
                                    HorizontalDivider(color = Color(230, 230, 230))
                                    Spacer(Modifier.height(8.dp))

                                    respuestas.forEach { resp ->
                                        val respEtiqueta = when (resp.autorId) {
                                            usuarioLogueado.id -> "Resp. Tú"
                                            hilo.profesorId -> "Resp. Prof. ${nombreDe(resp.autorId)}"
                                            else -> "Resp. ${nombreDe(resp.autorId)}"
                                        }

                                        Card(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 3.dp),
                                            colors = CardDefaults.cardColors(containerColor = Color(0xFFF0F4F0)),
                                            shape = RoundedCornerShape(6.dp)
                                        ) {
                                            Column(modifier = Modifier.padding(10.dp)) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(
                                                        text = respEtiqueta,
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = Color(27, 94, 32),
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                    Spacer(Modifier.width(8.dp))
                                                    Text(
                                                        text = formatearFechaChat(resp.enviadoEn),
                                                        fontSize = 10.sp,
                                                        color = Color.Gray,
                                                        maxLines = 1
                                                    )
                                                }
                                                Spacer(Modifier.height(3.dp))
                                                Text(
                                                    text = resp.texto,
                                                    fontSize = 13.sp,
                                                    color = Color(51, 51, 51)
                                                )
                                            }
                                        }
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    TextButton(
                                        onClick = { mensajeObjetivoId = msg.id }
                                    ) {
                                        Text(
                                            text = "Responder",
                                            fontSize = 12.sp,
                                            color = Color(27, 94, 32)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (mensajeRespondiendo != null) {
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFE8F5E9), RoundedCornerShape(8.dp))
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Respondiendo a ${nombreDe(mensajeRespondiendo.autorId)}",
                    fontSize = 12.sp,
                    color = Color(27, 94, 32),
                    fontWeight = FontWeight.Medium
                )
                TextButton(onClick = { mensajeObjetivoId = null }) {
                    Text("Cancelar", fontSize = 11.sp, color = Color.Gray)
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.weight(1f)) {
                BarraTexto(
                    textoRespuesta,
                    { nuevoTexto ->
                        textoRespuesta = nuevoTexto
                    },
                    if (mensajeRespondiendo != null) "Escribe tu respuesta..." else "Escribe un mensaje..."
                )
            }

            Button(
                onClick = {
                    val limpio = textoRespuesta.trim()
                    if (limpio.isNotEmpty()) {
                        val objId = mensajeObjetivoId
                        if (objId != null) {
                            onResponderMensaje(objId, limpio)
                            mensajeObjetivoId = null
                        } else {
                            onEnviarMensaje(limpio)
                        }
                        textoRespuesta = ""
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(27, 94, 32)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("enviar", color = Color.White)
            }
        }
    }
}