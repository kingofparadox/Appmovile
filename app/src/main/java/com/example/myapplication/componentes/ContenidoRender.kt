package com.example.myapplication.componentes

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.dtos.ContenidoItemDto

@Composable
fun contenidoRender(item: ContenidoItemDto) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = Color(242, 242, 242)),
        shape = RoundedCornerShape(6.dp)
    ) {
        when (item.tipo.uppercase()) {
            "LINK" -> {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = item.titulo,
                        color = Color(51, 51, 51),
                        fontSize = 13.sp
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
                    text = item.url,
                    color = Color(51, 51, 51),
                    fontSize = 13.sp,
                    modifier = Modifier.padding(12.dp)
                )
            }
            else -> {
                Text(
                    text = item.url,
                    color = Color.DarkGray,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }
    }
}