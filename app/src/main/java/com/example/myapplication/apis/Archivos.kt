package com.example.myapplication.apis

import com.example.myapplication.dtos.StoredFileDto
import okhttp3.MultipartBody
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Streaming

interface Archivos {
    @Multipart
    @POST("files")
    suspend fun uploadFile(
        @Part file: MultipartBody.Part
    ): Response<StoredFileDto>

    @Streaming
    @GET("files/{fileId}")
    suspend fun downloadFile(
        @Path("fileId") fileId: String
    ): Response<ResponseBody>
}