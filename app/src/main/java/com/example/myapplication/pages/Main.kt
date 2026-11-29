package com.example.myapplication.pages



import androidx.compose.foundation.layout.padding

import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember

import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.myapplication.componentes.Rutas
import com.example.myapplication.componentes.nanbar
import androidx.navigation.compose.NavHost
import com.example.myapplication.componentes.VistaLog
import com.example.myapplication.componentes.logicaLogin
import com.example.myapplication.dtos.Asignatura
import com.example.myapplication.dtos.Chats
import  com.example.myapplication.data.JsonData
import com.example.myapplication.dtos.User
import com.example.myapplication.dtos.UserResponse

class SessionViewModel : ViewModel() {
    var usuarioLogeado by mutableStateOf<UserResponse?>(null)
        private set

    fun iniciarSesion(usuario: UserResponse) {
        usuarioLogeado = usuario
    }

    fun cerrarSesion() {
        usuarioLogeado = null
    }
}
@Composable
fun Main(sessionViewModel: SessionViewModel = viewModel()) {
    val logVista: logicaLogin = viewModel()
    val usuario: UserResponse? = sessionViewModel.usuarioLogeado

    if (usuario == null) {
        VistaLog (vistaLogin = logVista) { usuarioAutenticado: UserResponse ->
            sessionViewModel.iniciarSesion(usuarioAutenticado)
        }
    } else {
        inicio(
            usuario = usuario,
            onCerrarSesion = { sessionViewModel.cerrarSesion() }
        )
    }
}
@Composable
fun inicio(usuario: User,onLogut:()-> Unit){
    val navController= rememberNavController()
    Scaffold(
        bottomBar = { nanbar(navController=navController) }
    ) { innerPading->
        NavHost(
            navController=navController,
            startDestination = Rutas.Asignaturas.route,
            modifier= Modifier.padding(innerPading)
        ){
            composable(Rutas.Asignaturas.route){
                AsignaturasRu(JsonData.listaAsignaturasEjemplo,usuario)

            }
            composable(Rutas.Perfil.route){
               PerfilVita(
                   usuario,
                   onLogut,
                   {upadaTeUser->}
               )
            }
            composable(Rutas.Mensajes.route){
                MensajesRu(JsonData.listaChats)
            }
        }
    }
}


@Composable
fun MensajesRu(listtaChat:List<Chats>){
    var chatsSeleccionado by remember  { mutableStateOf<Chats?>(null) }
    if (chatsSeleccionado==null ){mensajes(
        listtaChat,
        {chatPulsado-> chatsSeleccionado = chatPulsado}

    ) } else {
        DetalleMensaje(chatsSeleccionado!!,
            {chatsSeleccionado= null})
    }

}
@Composable
fun AsignaturasRu(
    listaAsignaturas: List<Asignatura>,
    usuarioLogueado: User // <-- Recibimos el usuario autenticado
) {
    // Estado para saber qué asignatura está seleccionada (nulo al inicio)
    var asignaturaSeleccionada by remember { mutableStateOf<Asignatura?>(null) }

    if (asignaturaSeleccionada == null) {
        // Muestra la lista general de asignaturas
        HoemAsigntura(
            asignaturasIniciales = listaAsignaturas,
            onAsignatura = { asignaturaPulsada ->
                asignaturaSeleccionada = asignaturaPulsada
            },
            usuarioLogueado = usuarioLogueado

        )
    } else {
        // Muestra el detalle de la asignatura seleccionada
        DetalleAsignaturaScreen(
            asignatura = asignaturaSeleccionada!!,
            contenidoAsignatura = asignaturaSeleccionada!!.contendio,
            usuarioLogueado = usuarioLogueado, // <-- Se lo pasamos aquí
            onVolver = {
                asignaturaSeleccionada = null // Limpia el estado y regresa a la lista
            }
        )
    }
}
