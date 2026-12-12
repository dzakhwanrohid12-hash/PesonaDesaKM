package com.example.pesonadesakm.data.api

import com.example.pesonadesakm.data.model.Ulasan
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Headers
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Query

interface UlasanApiService {
    @Headers("Accept-Profile: pesona")
    @GET("ulasan")
    suspend fun getUlasan(
        @Header("apikey") apiKey: String,
        @Query("place_id") placeIdFilter: String,
        @Query("select") columns: String = "*",
        @Query("order") order: String = "id.desc"
    ): List<Ulasan>

    @Headers("Content-Profile: pesona")
    @POST("ulasan")
    suspend fun addUlasan(
        @Header("apikey") apiKey: String,
        @Body body: Map<String, String>
    ): Response<Unit>

    @Headers("Content-Profile: pesona")
    @PATCH("ulasan")
    suspend fun editUlasan(
        @Header("apikey") apiKey: String,
        @Query("id") idFilter: String,
        @Body body: Map<String, String>
    ): Response<Unit>

    @Headers("Content-Profile: pesona")
    @DELETE("ulasan")
    suspend fun deleteUlasan(
        @Header("apikey") apiKey: String,
        @Query("id") idFilter: String
    ): Response<Unit>
}
