package com.example.myapplication.pages

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import com.example.myapplication.componentes.logicaLogin
import com.example.myapplication.dtos.UserResponse
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

@Composable
fun AuthFlow(
    vistaLogin: logicaLogin,                       // el mismo que ya creas hoy
    onLoginExitoso: (UserResponse) -> Unit
) {
    var mostrandoRegistro by rememberSaveable { mutableStateOf(false) }

    if (mostrandoRegistro) {
        BackHandler { mostrandoRegistro = false }

        RegistroScreen(
            onIrALogin = { mostrandoRegistro = false },
            onRegistrado = { mostrandoRegistro = false }
        )
    } else {
        VistaLog(
            vistaLogin = vistaLogin,
            onLogin = onLoginExitoso,
            onIrARegistro = { mostrandoRegistro = true }
        )
    }
}