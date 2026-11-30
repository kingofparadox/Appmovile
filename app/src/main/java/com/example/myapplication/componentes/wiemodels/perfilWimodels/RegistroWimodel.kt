package com.example.myapplication.componentes.wiemodels.perfilWimodels


import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.apis.RetrofitClient
import com.example.myapplication.dtos.RolResponse
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import android.util.Patterns
import com.example.myapplication.dtos.UsuarioCreateDto
// androidx.compose.foundation.shape.RoundedCornerShape
// androidx.compose.foundation.text.KeyboardOptions
// androidx.compose.material3.*
// androidx.compose.runtime.*
// androidx.compose.ui.Alignment / Modifier
// androidx.compose.ui.graphics.Color
// androidx.compose.ui.text.font.FontWeight
// androidx.compose.ui.text.input.KeyboardType / PasswordVisualTransformation
// androidx.compose.ui.unit.dp / sp
// androidx.lifecycle.ViewModel / viewModelScope
// androidx.lifecycle.viewmodel.compose.viewModel
// androidx.navigation.compose.NavHost / composable / rememberNavController
// kotlinx.coroutines.CancellationException / launch
import retrofit2.HttpException
import java.io.IOException
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue


class RegistroWimodel: ViewModel() {

    var roles by mutableStateOf<List<RolResponse>>(emptyList())
        private set

    var cargandoRoles by mutableStateOf(false)
        private set

    var registrando by mutableStateOf(false)
        private set

    var mensajeError by mutableStateOf<String?>(null)
        private set

    var registroExitoso by mutableStateOf(false)
        private set

    // Un registro público nunca debe poder elegir un rol de administrador
    private val rolesNoPermitidos = setOf("administrador", "admin")

    init {
        cargarRoles()
    }

    fun cargarRoles() {
        viewModelScope.launch {
            cargandoRoles = true
            mensajeError = null
            try {
                roles = RetrofitClient.userRolApi.getRoles()
                    .filterNot { it.nombre.trim().lowercase() in rolesNoPermitidos }
            } catch (e: CancellationException) {
                throw e
            } catch (e: HttpException) {
                mensajeError = "No se pudieron cargar los roles (${e.code()})"
            } catch (e: IOException) {
                mensajeError = "Error de conexión al cargar los roles"
            } catch (e: Exception) {
                mensajeError = "Error inesperado al cargar los roles"
            } finally {
                cargandoRoles = false
            }
        }
    }

    fun registrar(
        nombre: String,
        snombre: String,
        apellido: String,
        sapellido: String,
        rut: String,
        correo: String,
        password: String,
        confirmarPassword: String,
        rolId: Int?
    ) {
        if (registrando) return

        val nombreLimpio = nombre.trim()
        val apellidoLimpio = apellido.trim()
        val rutLimpio = rut.trim()
        val correoLimpio = correo.trim()

        if (nombreLimpio.isBlank() || apellidoLimpio.isBlank()) {
            mensajeError = "Nombre y apellido son obligatorios"
            return
        }
        if (rutLimpio.isBlank()) {
            mensajeError = "El RUT es obligatorio"
            return
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(correoLimpio).matches()) {
            mensajeError = "Ingresa un correo válido"
            return
        }
        if (password.length < 6) {
            mensajeError = "La contraseña debe tener al menos 6 caracteres"
            return
        }
        if (password != confirmarPassword) {
            mensajeError = "Las contraseñas no coinciden"
            return
        }
        if (rolId == null) {
            mensajeError = "Elige tu rol con el botón flotante"
            return
        }

        viewModelScope.launch {
            registrando = true
            mensajeError = null
            try {
                RetrofitClient.userRolApi.postUsuario(
                    UsuarioCreateDto(
                        nombre = nombreLimpio,
                        snombre = snombre.trim().ifBlank { null },
                        apellido = apellidoLimpio,
                        sapellido = sapellido.trim().ifBlank { null },
                        rut = rutLimpio,
                        password = password,
                        rolId = rolId,
                        correo = correoLimpio
                    )
                )
                registroExitoso = true
            } catch (e: CancellationException) {
                throw e
            } catch (e: HttpException) {
                mensajeError = if (e.code() == 409) {
                    "Ya existe un usuario con ese RUT o correo"
                } else {
                    "No se pudo registrar (${e.code()})"
                }
            } catch (e: IOException) {
                mensajeError = "Error de conexión al registrar"
            } catch (e: Exception) {
                mensajeError = "Error inesperado al registrar"
            } finally {
                registrando = false
            }
        }
    }

    fun limpiarError() {
        mensajeError = null
    }

    fun consumirExito() {
        registroExitoso = false
    }
}