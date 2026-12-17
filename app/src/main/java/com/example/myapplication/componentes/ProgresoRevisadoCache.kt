package com.example.myapplication.componentes

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import org.json.JSONArray
import java.nio.charset.StandardCharsets
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

class ProgresoRevisadoCache(context: Context) {

    private val prefs = context.getSharedPreferences("progreso_revisado_cifrado", Context.MODE_PRIVATE)
    private val alias = "progreso_curso_aes_gcm_key"

    private fun obtenerOCrearClave(): SecretKey {
        val keyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        val existente = keyStore.getEntry(alias, null) as? KeyStore.SecretKeyEntry
        if (existente != null) return existente.secretKey

        val keyGenerator = KeyGenerator.getInstance(
            KeyProperties.KEY_ALGORITHM_AES,
            "AndroidKeyStore"
        )
        val spec = KeyGenParameterSpec.Builder(
            alias,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .build()

        keyGenerator.init(spec)
        return keyGenerator.generateKey()
    }

    fun guardarIds(claveCursoUsuario: String, ids: Set<String>) {
        try {
            val jsonArray = JSONArray().apply {
                ids.forEach { put(it) }
            }
            val plainBytes = jsonArray.toString().toByteArray(StandardCharsets.UTF_8)

            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.ENCRYPT_MODE, obtenerOCrearClave())

            val iv = cipher.iv
            val cifrado = cipher.doFinal(plainBytes)

            val ivB64 = Base64.encodeToString(iv, Base64.NO_WRAP)
            val dataB64 = Base64.encodeToString(cifrado, Base64.NO_WRAP)

            prefs.edit().putString(claveCursoUsuario, "$ivB64:$dataB64").apply()
        } catch (_: Exception) {
            // Si falla la escritura/cifrado, no interrumpir la UI
        }
    }

    fun cargarIds(claveCursoUsuario: String): Set<String> {
        val raw = prefs.getString(claveCursoUsuario, null) ?: return emptySet()
        val partes = raw.split(":")
        if (partes.size != 2) return emptySet()

        return try {
            val iv = Base64.decode(partes[0], Base64.NO_WRAP)
            val cifrado = Base64.decode(partes[1], Base64.NO_WRAP)

            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            val spec = GCMParameterSpec(128, iv)
            cipher.init(Cipher.DECRYPT_MODE, obtenerOCrearClave(), spec)

            val plainText = String(cipher.doFinal(cifrado), StandardCharsets.UTF_8)
            val jsonArray = JSONArray(plainText)

            buildSet {
                for (i in 0 until jsonArray.length()) {
                    val valor = jsonArray.optString(i, "")
                    if (valor.isNotBlank()) add(valor)
                }
            }
        } catch (_: Exception) {
            // Si fue alterado o corrompido, se descarta y se retorna vacío
            emptySet()
        }
    }
}