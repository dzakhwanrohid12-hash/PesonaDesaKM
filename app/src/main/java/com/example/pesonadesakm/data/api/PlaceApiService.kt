package com.example.pesonadesakm.data.api

import com.example.pesonadesakm.data.model.PlaceResponse
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Headers
import retrofit2.http.Query

interface PlaceApiService {
    @Headers("Accept-Profile: pesona")
    @GET("places")
    suspend fun getPlaces(
        @Header("apikey") apiKey: String,
        @Query("select") columns: String = "*",
        @Query("order") order: String = "id.desc"
    ): List<PlaceResponse>
}
