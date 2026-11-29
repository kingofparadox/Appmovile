package com.example.myapplication.pages

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.componentes.CursoCardDto
import com.example.myapplication.componentes.cardCurso
import com.example.myapplication.dtos.UserResponse

@Composable
fun HomeCursos(
    cursosIniciales: List<CursoCardDto>,
    usuarioLogueado: UserResponse,
    onCursoClick: (CursoCardDto) -> Unit,
    onCrearCurso: (codigo: String, nombreAsignatura: String, profesorId: Int) -> Unit = { _, _, _ -> }
) {
    val rolNormalizado = usuarioLogueado.rolId.trim().lowercase()
    val esAdmin = rolNormalizado == "administrador" || rolNormalizado == "admin"
    val esProfesor = rolNormalizado == "profesor"
    val puedeCrear = esAdmin || esProfesor

    val listaCursos = remember {
        mutableStateListOf<CursoCardDto>().apply {
            addAll(cursosIniciales)
        }
    }

    LaunchedEffect(cursosIniciales) {
        listaCursos.clear()
        listaCursos.addAll(cursosIniciales)
    }

    var mostrarDialogo by remember { mutableStateOf(false) }
    var codigoInput by remember { mutableStateOf("") }
    var asignaturaInput by remember { mutableStateOf("") }
    var profesorIdInput by remember {
        mutableStateOf(if (esProfesor) usuarioLogueado.id.toString() else "")
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(242, 242, 242))
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = when {
                        esAdmin -> "Todos los Cursos"
                        esProfesor -> "Mis Cursos (Docente)"
                        else -> "Mis Cursos"
                    },
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1B5E20)
                )

                if (puedeCrear) {
                    Button(
                        onClick = {
                            codigoInput = ""
                            asignaturaInput = ""
                            profesorIdInput = if (esProfesor) usuarioLogueado.id.toString() else ""
                            mostrarDialogo = true
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1B5E20)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("+ Agregar", fontSize = 12.sp, color = Color.White)
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(20.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (listaCursos.isEmpty()) {
                        item {
                            Text(
                                text = "No hay cursos disponibles.",
                                fontSize = 13.sp,
                                color = Color.Gray,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    } else {
                        itemsIndexed(listaCursos, key = { _, item -> item.id }) { _, curso ->
                            cardCurso(
                                curso = curso,
                                onClick = { onCursoClick(curso) }
                            )
                        }
                    }
                }
            }
        }
    }

    if (mostrarDialogo && puedeCrear) {
        AlertDialog(
            onDismissRequest = { mostrarDialogo = false },
            title = { Text(text = "Crear Nuevo Curso", fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = codigoInput,
                        onValueChange = { codigoInput = it },
                        label = { Text("Código (ej: DIEP-101)") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = asignaturaInput,
                        onValueChange = { asignaturaInput = it },
                        label = { Text("Nombre de la Asignatura") },
                        singleLine = true
                    )
                    if (esAdmin) {
                        OutlinedTextField(
                            value = profesorIdInput,
                            onValueChange = { profesorIdInput = it.filter { ch -> ch.isDigit() } },
                            label = { Text("ID Profesor") },
                            singleLine = true
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val profId = if (esProfesor) {
                            usuarioLogueado.id
                        } else {
                            profesorIdInput.toIntOrNull() ?: usuarioLogueado.id
                        }

                        if (codigoInput.isNotBlank() && asignaturaInput.isNotBlank()) {
                            val nuevoId = (listaCursos.maxOfOrNull { it.id } ?: 0) + 1
                            val nuevoCurso = CursoCardDto(
                                id = nuevoId,
                                codigo = codigoInput.trim(),
                                nombreAsignatura = asignaturaInput.trim(),
                                profesorId = profId,
                                contenido = emptyList()
                            )
                            listaCursos.add(nuevoCurso)
                            onCrearCurso(codigoInput.trim(), asignaturaInput.trim(), profId)
                            mostrarDialogo = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1B5E20))
                ) {
                    Text("Guardar", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarDialogo = false }) {
                    Text("Cancelar", color = Color.Gray)
                }
            }
        )
    }
}