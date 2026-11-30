package com.example.myapplication.componentes

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.paint
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.dtos.ContenidoItemDto
import com.example.myapplication.dtos.CursoResponseDto

@Composable
fun cardCurso(
    curso: CursoCardDto,
    onClick: () -> Unit
) {
    Card (
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 10.dp)
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column (
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = curso.codigo,
                textAlign = TextAlign.Center,
                color = Color.Gray,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = curso.nombreAsignatura,
                textAlign = TextAlign.Center,
                color = Color(27, 94, 32),
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            )
        }
    }
}
data class CursoCardDto(
    val id: Int,
    val codigo: String,
    val nombreAsignatura: String,
    val profesorId: Int,
    val contenido: List<ContenidoItemDto> = emptyList()
)

fun CursoResponseDto.toCursoCardDto(nombreAsignatura: String): CursoCardDto {
    return CursoCardDto(
        id = this.id,
        codigo = this.codigo,
        nombreAsignatura = nombreAsignatura,
        profesorId = this.profesorId,
        contenido = this.contenido
    )
}

