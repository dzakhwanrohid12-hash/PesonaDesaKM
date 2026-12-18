package com.example.pesonadesakm.data.api

import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.PUT
import retrofit2.http.Url

/**
 * Supabase Storage API (beda dari PostgREST yang dipakai PlaceApiService/PhotoApiService/
 * UlasanApiService) -- di sini header "Authorization: Bearer <apikey>" MEMANG wajib dipakai
 * (bukan pelanggaran pola modul P13, itu khusus untuk endpoint tabel/pesona.*).
 */
interface StorageApiService {
    @PUT
    suspend fun uploadFile(
        @Url url: String,
        @Header("apikey") apiKey: String,
        @Header("Authorization") authorization: String,
        @Header("Content-Type") contentType: String,
        @Body file: RequestBody
    ): Response<Unit>
}
