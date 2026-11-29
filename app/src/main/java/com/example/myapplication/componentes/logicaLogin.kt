package com.example.myapplication.componentes

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.apis.RetrofitClient
import com.example.myapplication.dtos.UserResponse
import com.example.myapplication.dtos.login
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

class logicaLogin(application: Application) : AndroidViewModel(application) {

    var correoInput by mutableStateOf("")
        private set

    var passwordInput by mutableStateOf("")
        private set

    var mensajeError by mutableStateOf<String?>(null)
        private set

    var cargando by mutableStateOf(false)
        private set

    fun actualizarCorreo(nuevoCorreo: String) {
        correoInput = nuevoCorreo
        mensajeError = null
    }

    fun actualizarPassword(nuevaPassword: String) {
        passwordInput = nuevaPassword
        mensajeError = null
    }

    fun intentarLogin(onSuccess: (UserResponse) -> Unit) {
        if (cargando) return

        val correoLimpio = correoInput.trim()
        if (correoLimpio.isBlank() || passwordInput.isBlank()) {
            mensajeError = "Por favor completa correo y contraseña"
            return
        }

        viewModelScope.launch {
            cargando = true
            mensajeError = null
            try {
                val usuario = RetrofitClient.userRolApi.postLogin(
                    body = login(
                        correo = correoLimpio,
                        password = passwordInput
                    )
                )
                onSuccess(usuario)
            } catch (e: CancellationException) {
                throw e
            } catch (e: HttpException) {
                mensajeError = when (e.code()) {
                    400, 401 -> "Correo o contraseña incorrectos"
                    else -> "Error del servidor (${e.code()})"
                }
            } catch (e: IOException) {
                mensajeError = "Sin conexión o servidor tardando en responder"
            } catch (e: Exception) {
                mensajeError = "Error al intentar iniciar sesión"
            } finally {
                cargando = false
            }
        }
    }
}