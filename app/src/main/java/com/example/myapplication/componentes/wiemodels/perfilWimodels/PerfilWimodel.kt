package com.example.myapplication.componentes.wiemodels.perfilWimodels


import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.apis.RetrofitClient
import com.example.myapplication.dtos.UpdateUser
import com.example.myapplication.dtos.UserResponse
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

class PerfilViewModel : ViewModel() {

    var guardando by mutableStateOf(false)
        private set

    var mensajeError by mutableStateOf<String?>(null)
        private set

    fun actualizarPerfil(
        usuarioBase: UserResponse,
        nombre: String,
        snombre: String,
        apellido: String,
        sapellido: String,
        onSuccess: (UserResponse) -> Unit
    ) {
        if (guardando) return

        val nombreLimpio = nombre.trim()
        val apellidoLimpio = apellido.trim()
        if (nombreLimpio.isBlank() || apellidoLimpio.isBlank()) {
            mensajeError = "Nombre y apellido son obligatorios"
            return
        }

        viewModelScope.launch {
            guardando = true
            mensajeError = null
            try {
                val body = UpdateUser(
                    nombre = nombreLimpio,
                    snombre = snombre.trim().ifBlank { null },
                    apellido = apellidoLimpio,
                    sapellido = sapellido.trim().ifBlank { null },
                    rut = null,
                    password = null,
                    rolId = null,
                    correo = null
                )
                val usuarioActualizado = RetrofitClient.userRolApi.patchUsuario(
                    id = usuarioBase.id,
                    body = body
                )
                onSuccess(usuarioActualizado)
            } catch (e: CancellationException) {
                throw e
            } catch (e: HttpException) {
                mensajeError = "No se pudo actualizar (${e.code()})"
            } catch (e: IOException) {
                mensajeError = "Error de conexión al guardar"
            } catch (e: Exception) {
                mensajeError = "Error inesperado al actualizar el perfil"
            } finally {
                guardando = false
            }
        }
    }
    fun limpiarError() {
        mensajeError = null
    }
}