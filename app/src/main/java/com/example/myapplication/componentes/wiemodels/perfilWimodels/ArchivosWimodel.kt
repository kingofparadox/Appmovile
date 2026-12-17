package com.example.myapplication.componentes.wiemodels.perfilWimodels

import android.content.ActivityNotFoundException
import android.content.ContentResolver
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import android.widget.Toast
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.apis.RetrofitClient
import com.example.myapplication.dtos.StoredFileDto
import com.example.myapplication.dtos.UserResponse
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.HttpException
import java.io.File
import java.io.IOException
import java.io.InputStream

private const val TAG_SUBIDA = "SUBIDA"
private const val TAG_BAJADA = "BAJADA"

class ArchivosViewModel : ViewModel() {

    var subiendo by mutableStateOf(false)
        private set

    var archivoDescargandoId by mutableStateOf<String?>(null)
        private set

    var ultimoArchivoSubido by mutableStateOf<StoredFileDto?>(null)
        private set

    var ultimoUriDescargado by mutableStateOf<Uri?>(null)
        private set

    var mensajeError by mutableStateOf<String?>(null)
        private set

    fun limpiarMensaje() {
        mensajeError = null
    }

    fun subirArchivo(
        uri: Uri,
        nombreArchivo: String,
        usuario: UserResponse,
        resolver: ContentResolver,
        onSuccess: (StoredFileDto) -> Unit = {}
    ) {
        val rol = usuario.rolId.trim().lowercase()
        if (rol != "profesor" && rol != "administrador" && rol != "admin") {
            Log.d(TAG_SUBIDA, "Rol rechazado: '${usuario.rolId}'")
            mensajeError = "Solo los profesores pueden subir archivos"
            return
        }

        viewModelScope.launch {
            subiendo = true
            mensajeError = null
            try {
                Log.d(TAG_SUBIDA, "Iniciando subida de '$nombreArchivo' uri=$uri")
                val part = construirMultipartPart(resolver, uri, nombreArchivo)
                val response = RetrofitClient.archivosApi.uploadFile(part)

                // --- DEBUG: borrar luego ---
                Log.d(TAG_SUBIDA, "URL = ${response.raw().request.url}")
                Log.d(TAG_SUBIDA, "code = ${response.code()}")
                if (!response.isSuccessful) {
                    Log.d(TAG_SUBIDA, "error = ${response.errorBody()?.string()}")
                }
                // ---------------------------

                if (!response.isSuccessful) {
                    mensajeError = "Error al subir archivo (${response.code()})"
                    return@launch
                }

                val dto = response.body() ?: error("Respuesta vacía al subir archivo")
                Log.d(TAG_SUBIDA, "Subida OK: id=${dto.id} nombre=${dto.filename}")
                ultimoArchivoSubido = dto
                onSuccess(dto)
            } catch (e: CancellationException) {
                throw e
            } catch (e: HttpException) {
                Log.e(TAG_SUBIDA, "HttpException ${e.code()}", e)
                mensajeError = "Error HTTP al subir archivo (${e.code()})"
            } catch (e: IOException) {
                Log.e(TAG_SUBIDA, "IOException", e)
                mensajeError = "Error de conexión al subir archivo"
            } catch (e: Exception) {
                Log.e(TAG_SUBIDA, "Excepción inesperada", e)
                mensajeError = e.message ?: "Error inesperado al subir archivo"
            } finally {
                subiendo = false
            }
        }
    }

    fun bajarArchivo(
        archivo: StoredFileDto,
        resolver: ContentResolver,
        onSuccess: (Uri) -> Unit = {}
    ) {
        viewModelScope.launch {
            archivoDescargandoId = archivo.id
            mensajeError = null
            try {
                val response = RetrofitClient.archivosApi.downloadFile(archivo.id)

                // --- DEBUG: borrar luego ---
                Log.d(TAG_BAJADA, "URL = ${response.raw().request.url}")
                Log.d(TAG_BAJADA, "code = ${response.code()}")
                if (!response.isSuccessful) {
                    Log.d(TAG_BAJADA, "error = ${response.errorBody()?.string()}")
                }
                // ---------------------------

                if (!response.isSuccessful) {
                    mensajeError = "Error al descargar archivo (${response.code()})"
                    return@launch
                }

                val body = response.body() ?: error("El cuerpo de respuesta vino vacío")
                val uriGuardado = guardarStreamEnDescargas(
                    resolver = resolver,
                    inputStream = body.byteStream(),
                    displayName = archivo.filename,
                    mimeType = archivo.mediaType
                )

                ultimoUriDescargado = uriGuardado
                onSuccess(uriGuardado)
            } catch (e: CancellationException) {
                throw e
            } catch (e: HttpException) {
                Log.e(TAG_BAJADA, "HttpException ${e.code()}", e)
                mensajeError = "Error HTTP al descargar (${e.code()})"
            } catch (e: IOException) {
                Log.e(TAG_BAJADA, "IOException", e)
                mensajeError = "Error de conexión o escritura al guardar archivo"
            } catch (e: Exception) {
                Log.e(TAG_BAJADA, "Excepción inesperada", e)
                mensajeError = e.message ?: "Error inesperado al descargar archivo"
            } finally {
                archivoDescargandoId = null
            }
        }
    }
}

suspend fun construirMultipartPart(
    resolver: ContentResolver,
    uri: Uri,
    nombreArchivo: String,
    partName: String = "file"
): MultipartBody.Part = withContext(Dispatchers.IO) {
    val mimeType = resolver.getType(uri) ?: "application/octet-stream"
    val bytes = resolver.openInputStream(uri)?.use { it.readBytes() }
        ?: throw IOException("No se pudo leer el archivo seleccionado")

    val requestBody = bytes.toRequestBody(mimeType.toMediaTypeOrNull())
    MultipartBody.Part.createFormData(partName, nombreArchivo, requestBody)
}

suspend fun guardarStreamEnDescargas(
    resolver: ContentResolver,
    inputStream: InputStream,
    displayName: String,
    mimeType: String
): Uri = withContext(Dispatchers.IO) {
    val safeMime = mimeType.ifBlank { "application/octet-stream" }

    val collectionUri = when {
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q -> MediaStore.Downloads.EXTERNAL_CONTENT_URI
        else -> MediaStore.Files.getContentUri("external")
    }

    val values = ContentValues().apply {
        put(MediaStore.MediaColumns.DISPLAY_NAME, displayName)
        put(MediaStore.MediaColumns.MIME_TYPE, safeMime)

        when {
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q -> {
                put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                put(MediaStore.Downloads.IS_PENDING, 1)
            }
            else -> {
                val downloadsDir = Environment.getExternalStoragePublicDirectory(
                    Environment.DIRECTORY_DOWNLOADS
                )
                val destino = File(downloadsDir, displayName)
                @Suppress("DEPRECATION")
                put(MediaStore.MediaColumns.DATA, destino.absolutePath)
            }
        }
    }

    val uri = resolver.insert(collectionUri, values)
        ?: throw IOException("No se pudo crear el registro en Descargas")

    try {
        resolver.openOutputStream(uri)?.use { output ->
            inputStream.use { input ->
                input.copyTo(output, bufferSize = 8 * 1024)
            }
        } ?: throw IOException("No se pudo abrir el stream de escritura")

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val done = ContentValues().apply {
                put(MediaStore.Downloads.IS_PENDING, 0)
            }
            resolver.update(uri, done, null, null)
        }

        uri
    } catch (e: Exception) {
        resolver.delete(uri, null, null)
        throw e
    }
}
fun abrirArchivo(context: Context, uri: Uri, mimeType: String) {
    val intent = Intent(Intent.ACTION_VIEW).apply {
        setDataAndType(uri, mimeType.ifBlank { "*/*" })
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    try {
        context.startActivity(intent)
    } catch (e: ActivityNotFoundException) {
        Toast.makeText(
            context,
            "No hay una app instalada para abrir este archivo",
            Toast.LENGTH_LONG
        ).show()
    }
}