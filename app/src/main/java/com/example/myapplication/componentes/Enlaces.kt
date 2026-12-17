package com.example.myapplication.componentes

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast


fun normalizarUrl(raw: String): String? {
    val limpia = raw.trim()
    if (limpia.isBlank()) return null

    val tieneEsquema = Regex("^[a-zA-Z][a-zA-Z0-9+.-]*:").containsMatchIn(limpia)
    val conEsquema = if (tieneEsquema) limpia else "https://$limpia"

    val esquema = Uri.parse(conEsquema).scheme?.lowercase()
    // Solo web: evita esquemas raros como javascript: o intent:
    return if (esquema == "http" || esquema == "https") conEsquema else null
}

/** Abre el enlace en el navegador (o la app que lo maneje, como YouTube). */
fun abrirEnlace(context: Context, raw: String) {
    val url = normalizarUrl(raw)
    if (url == null) {
        Toast.makeText(context, "El enlace no es válido", Toast.LENGTH_SHORT).show()
        return
    }

    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    try {
        context.startActivity(intent)
    } catch (e: ActivityNotFoundException) {
        Toast.makeText(context, "No hay un navegador para abrir el enlace", Toast.LENGTH_LONG).show()
    }
}
