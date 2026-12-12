package com.example.pesonadesakm.data.api

import com.example.pesonadesakm.data.model.PhotoResponse
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Headers
import retrofit2.http.Query

interface PhotoApiService {
    @Headers("Accept-Profile: pesona")
    @GET("photos")
    suspend fun getPhotos(
        @Header("apikey") apiKey: String,
        @Query("select") columns: String = "*",
        @Query("order") order: String = "id.desc"
    ): List<PhotoResponse>
}
