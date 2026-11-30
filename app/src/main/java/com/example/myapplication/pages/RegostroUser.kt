package com.example.myapplication.pages

import androidx.compose.runtime.Composable
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import  androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.componentes.wiemodels.perfilWimodels.RegistroWimodel
import com.example.myapplication.dtos.RolResponse
import androidx.compose.foundation.lazy.items



@Composable
fun RegistroScreen(
    onIrALogin: () -> Unit,
    onRegistrado: () -> Unit,
    registroViewModel: RegistroWimodel = viewModel()
) {
    var nombre by remember { mutableStateOf("") }
    var snombre by remember { mutableStateOf("") }
    var apellido by remember { mutableStateOf("") }
    var sapellido by remember { mutableStateOf("") }
    var rut by remember { mutableStateOf("") }
    var correo by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmar by remember { mutableStateOf("") }

    var mostrarRoles by remember { mutableStateOf(false) }
    var rolSeleccionado by remember { mutableStateOf<RolResponse?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(242, 242, 242))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Crear cuenta",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1B5E20)
            )

            CampoRegistro("Nombre", nombre) { nombre = it; registroViewModel.limpiarError() }
            CampoRegistro("Segundo nombre (opcional)", snombre) { snombre = it }
            CampoRegistro("Apellido", apellido) { apellido = it; registroViewModel.limpiarError() }
            CampoRegistro("Segundo apellido (opcional)", sapellido) { sapellido = it }
            CampoRegistro("RUT", rut) { rut = it; registroViewModel.limpiarError() }
            CampoRegistro(
                label = "Correo",
                valor = correo,
                teclado = KeyboardType.Email
            ) { correo = it; registroViewModel.limpiarError() }
            CampoRegistro(
                label = "Contraseña",
                valor = password,
                teclado = KeyboardType.Password,
                oculto = true
            ) { password = it; registroViewModel.limpiarError() }
            CampoRegistro(
                label = "Confirmar contraseña",
                valor = confirmar,
                teclado = KeyboardType.Password,
                oculto = true
            ) { confirmar = it; registroViewModel.limpiarError() }

            // Selector de rol: dentro del formulario, justo antes de crear la cuenta
            OutlinedButton(
                onClick = { mostrarRoles = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(4.dp),
                colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.Transparent)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = rolSeleccionado?.let { "Rol: ${it.nombre}" } ?: "Elegir mi rol",
                        fontSize = 15.sp,
                        color = if (rolSeleccionado == null) Color.DarkGray else Color(0xFF1B5E20),
                        fontWeight = if (rolSeleccionado == null) FontWeight.Normal else FontWeight.SemiBold
                    )
                    Text("▼", fontSize = 12.sp, color = Color.Gray)
                }
            }

            registroViewModel.mensajeError?.let { error ->
                Text(text = error, color = Color.Red, fontSize = 13.sp)
            }

            Button(
                onClick = {
                    registroViewModel.registrar(
                        nombre = nombre,
                        snombre = snombre,
                        apellido = apellido,
                        sapellido = sapellido,
                        rut = rut,
                        correo = correo,
                        password = password,
                        confirmarPassword = confirmar,
                        rolId = rolSeleccionado?.id
                    )
                },
                enabled = !registroViewModel.registrando,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1B5E20)),
                shape = RoundedCornerShape(12.dp)
            ) {
                if (registroViewModel.registrando) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("Crear cuenta", color = Color.White)
                }
            }

            // Unión con el login
            TextButton(
                onClick = onIrALogin,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text("¿Ya tienes cuenta? Inicia sesión", color = Color(0xFF1B5E20))
            }
        }
    }

    // Selector de rol
    if (mostrarRoles) {
        AlertDialog(
            onDismissRequest = { mostrarRoles = false },
            title = { Text("Elige tu rol", fontWeight = FontWeight.Bold) },
            text = {
                when {
                    registroViewModel.cargandoRoles -> {
                        CircularProgressIndicator(color = Color(0xFF1B5E20))
                    }

                    registroViewModel.roles.isEmpty() -> {
                        Column {
                            Text("No se pudieron cargar los roles.", color = Color.Gray, fontSize = 13.sp)
                            TextButton(onClick = { registroViewModel.cargarRoles() }) {
                                Text("Reintentar", color = Color(0xFF1B5E20))
                            }
                        }
                    }

                    else -> {
                        LazyColumn {
                            items(registroViewModel.roles, key = { it.id }) { rol ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            rolSeleccionado = rol
                                            registroViewModel.limpiarError()
                                            mostrarRoles = false
                                        }
                                        .padding(vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = rolSeleccionado?.id == rol.id,
                                        onClick = null
                                    )
                                    Spacer(Modifier.width(12.dp))
                                    Text(rol.nombre, fontSize = 15.sp)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { mostrarRoles = false }) {
                    Text("Cancelar", color = Color.Gray)
                }
            }
        )
    }

    // Registro exitoso
    if (registroViewModel.registroExitoso) {
        AlertDialog(
            onDismissRequest = {
                registroViewModel.consumirExito()
                onRegistrado()
            },
            title = { Text("Cuenta creada", fontWeight = FontWeight.Bold) },
            text = { Text("Ya puedes iniciar sesión con tu correo y contraseña.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        registroViewModel.consumirExito()
                        onRegistrado()
                    }
                ) {
                    Text("Ir a iniciar sesión", color = Color(0xFF1B5E20))
                }
            }
        )
    }
}

@Composable
private fun CampoRegistro(
    label: String,
    valor: String,
    teclado: KeyboardType = KeyboardType.Text,
    oculto: Boolean = false,
    onCambio: (String) -> Unit
) {
    OutlinedTextField(
        value = valor,
        onValueChange = onCambio,
        label = { Text(label) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
        keyboardOptions = KeyboardOptions(keyboardType = teclado),
        visualTransformation = if (oculto) PasswordVisualTransformation() else VisualTransformation.None
    )
}
