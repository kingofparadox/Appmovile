package com.example.myapplication.apis

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {
    private const val BASE_URL = "https://bakendappmovile.onrender.com/api/v1/"

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(33, TimeUnit.SECONDS)
        .readTimeout(33, TimeUnit.SECONDS)
        .build()

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val userRolApi: UserRolApi by lazy {
        retrofit.create(UserRolApi::class.java)
    }

    val asignaturasApi: AsignaturasApi by lazy {
        retrofit.create(AsignaturasApi::class.java)
    }

    val cursosApi: CursoApi by lazy {
        retrofit.create(CursoApi::class.java)
    }

    val mensajesApi: MensajesApi by lazy {
        retrofit.create(MensajesApi::class.java)
    }

    val archivosApi: Archivos by lazy {
        Retrofit.Builder()
            .baseUrl("https://savepdf-k20s.onrender.com/")   // sin /api/v1
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(Archivos::class.java)
    }
}