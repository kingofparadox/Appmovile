package com.example.myapplication.componentes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.dtos.ContenidoItemDto
import com.example.myapplication.dtos.StoredFileDto

@Composable
fun contenidoRender(
    item: ContenidoItemDto,
    descargandoArchivoId: String? = null,
    onDescargarArchivo: (StoredFileDto) -> Unit = {}
) {
    val archivo = item.contenidoMultimedia
    val estaDescargando = archivo != null && descargandoArchivoId == archivo.id

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = Color(242, 242, 242)),
        shape = RoundedCornerShape(6.dp)
    ) {
        when (item.tipo.trim().uppercase()) {
            "LINK" -> {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = item.titulo,
                        color = Color(51, 51, 51),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "enlace: ${item.url}",
                        color = Color(0, 0, 242),
                        fontSize = 13.sp
                    )
                }
            }

            "TEXTO" -> {
                Text(
                    text = item.url.orEmpty(),
                    color = Color(51, 51, 51),
                    fontSize = 13.sp,
                    modifier = Modifier.padding(12.dp)
                )
            }

            else -> {
                if (archivo != null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 8.dp)
                        ) {
                            Text(
                                text = item.titulo.ifBlank { archivo.filename },
                                color = Color(51, 51, 51),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = archivo.filename,
                                color = Color.DarkGray,
                                fontSize = 12.sp
                            )
                            if (archivo.mediaType.isNotBlank()) {
                                Text(
                                    text = archivo.mediaType,
                                    color = Color.Gray,
                                    fontSize = 11.sp
                                )
                            }
                        }

                        Button(
                            onClick = { onDescargarArchivo(archivo) },
                            enabled = !estaDescargando,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1B5E20))
                        ) {
                            Text(
                                text = if (estaDescargando) "Bajando..." else "Ver",
                                color = Color.White,
                                fontSize = 12.sp
                            )
                        }
                    }
                }else {
                    Text(
                        text = item.url.orEmpty().ifBlank { item.titulo },
                        color = Color.DarkGray,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }
    }
}