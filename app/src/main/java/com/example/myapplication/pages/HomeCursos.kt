package com.example.myapplication.pages

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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

    var mostrarDialogo by remember { mutableStateOf(false) }
    var codigoInput by remember { mutableStateOf("") }
    var asignaturaInput by remember { mutableStateOf("") }
    var profesorIdInput by remember {
        mutableStateOf(if (esProfesor) usuarioLogueado.id.toString() else "")
    }
    var errorFormulario by remember { mutableStateOf<String?>(null) }

    fun abrirDialogo() {
        codigoInput = ""
        asignaturaInput = ""
        profesorIdInput = if (esProfesor) usuarioLogueado.id.toString() else ""
        errorFormulario = null
        mostrarDialogo = true
    }

    fun cerrarDialogo() {
        errorFormulario = null
        mostrarDialogo = false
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
                        onClick = { abrirDialogo() },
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
                    if (cursosIniciales.isEmpty()) {
                        item {
                            Text(
                                text = "No hay cursos disponibles.",
                                fontSize = 13.sp,
                                color = Color.Gray,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    } else {
                        items(cursosIniciales, key = { it.id }) { curso ->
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
            onDismissRequest = { cerrarDialogo() },
            title = { Text(text = "Crear Nuevo Curso", fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = codigoInput,
                        onValueChange = {
                            codigoInput = it
                            errorFormulario = null
                        },
                        label = { Text("Código (ej: DIEP-101)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = asignaturaInput,
                        onValueChange = {
                            asignaturaInput = it
                            errorFormulario = null
                        },
                        label = { Text("Nombre de la Asignatura") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (esAdmin) {
                        OutlinedTextField(
                            value = profesorIdInput,
                            onValueChange = { raw ->
                                profesorIdInput = raw.filter { ch -> ch.isDigit() }
                                errorFormulario = null
                            },
                            label = { Text("ID Profesor") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    errorFormulario?.let { msg ->
                        Text(
                            text = msg,
                            fontSize = 12.sp,
                            color = Color.Red
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val codigoLimpio = codigoInput.trim()
                        val nombreAsigLimpio = asignaturaInput.trim()

                        if (codigoLimpio.isBlank() || nombreAsigLimpio.isBlank()) {
                            errorFormulario = "Completa el código y el nombre de la asignatura"
                            return@Button
                        }

                        val profId = if (esProfesor) {
                            usuarioLogueado.id
                        } else {
                            profesorIdInput.toIntOrNull()
                        }

                        if (profId == null) {
                            errorFormulario = "Ingresa un ID de profesor válido"
                            return@Button
                        }

                        // La lista visible depende solo de cursosIniciales:
                        // quien llama debe crear el curso en el backend y refrescar la lista.
                        onCrearCurso(codigoLimpio, nombreAsigLimpio, profId)
                        cerrarDialogo()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1B5E20))
                ) {
                    Text("Guardar", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { cerrarDialogo() }) {
                    Text("Cancelar", color = Color.Gray)
                }
            }
        )
    }
}