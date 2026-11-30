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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.componentes.PerfilEdit
import com.example.myapplication.componentes.wiemodels.perfilWimodels.PerfilViewModel
import com.example.myapplication.dtos.UserResponse

@Composable
fun PerfilVita(
    user: UserResponse,
    LogOut: () -> Unit,
    Save: (UserResponse) -> Unit,
    perfilViewModel: PerfilViewModel = viewModel()
) {
    var nombreEdit by remember(user) { mutableStateOf(user.nombre) }
    var snombreEdit by remember(user) { mutableStateOf(user.snombre.orEmpty()) }
    var apellidoEdit by remember(user) { mutableStateOf(user.apellido) }
    var sapellidoEdit by remember(user) { mutableStateOf(user.sapellido.orEmpty()) }
    var isEditing by remember(user) { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(red = 242, green = 242, blue = 242)),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(40.dp),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Mi Perfil",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.Black
                    )
                    TextButton(
                        enabled = !perfilViewModel.guardando,
                        onClick = {
                            if (isEditing) {
                                perfilViewModel.actualizarPerfil(
                                    user,
                                    nombre = nombreEdit,
                                    snombre = snombreEdit,
                                    apellido = apellidoEdit,
                                    sapellido = sapellidoEdit
                                ) { usuarioActualizado ->
                                    isEditing = false
                                    Save(usuarioActualizado)
                                }
                            } else {
                                perfilViewModel.limpiarError()
                                isEditing = true
                            }
                        }
                    ) {
                        if (perfilViewModel.guardando) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        } else {
                            Text(text = if (isEditing) "Guardar" else "Editar")
                        }
                    }
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                PerfilEdit (label = "Nombre", value = nombreEdit, edotor = isEditing) {
                    nombreEdit = it
                    perfilViewModel.limpiarError()
                }
                PerfilEdit(label = "Segundo Nombre", value = snombreEdit, edotor = isEditing) {
                    snombreEdit = it
                    perfilViewModel.limpiarError()
                }
                PerfilEdit(label = "Apellido", value = apellidoEdit, edotor = isEditing) {
                    apellidoEdit = it
                    perfilViewModel.limpiarError()
                }
                PerfilEdit(label = "Segundo Apellido", value = sapellidoEdit, edotor = isEditing) {
                    sapellidoEdit = it
                    perfilViewModel.limpiarError()
                }

                PerfilStaticItem(label = "RUT", value = user.rut)
                PerfilStaticItem(label = "Rol", value = user.rolId)

                perfilViewModel.mensajeError?.let { error ->
                    Text(
                        text = error,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = LogOut,
                    enabled = !perfilViewModel.guardando,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text(
                        text = "Cerrar Sesión",
                        color = Color.White,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
        }
    }
}

@Composable
fun PerfilStaticItem(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = Color.Gray
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
            color = Color.DarkGray
        )
    }
}