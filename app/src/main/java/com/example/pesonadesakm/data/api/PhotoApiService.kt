package com.example.pesonadesakm.data.api

import com.example.pesonadesakm.data.model.PhotoInsertRequest
import com.example.pesonadesakm.data.model.PhotoResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Headers
import retrofit2.http.POST
import retrofit2.http.Query

interface PhotoApiService {
    @Headers("Accept-Profile: pesona")
    @GET("photos")
    suspend fun getPhotos(
        @Header("apikey") apiKey: String,
        @Query("select") columns: String = "*",
        @Query("order") order: String = "id.desc"
    ): List<PhotoResponse>

    @Headers("Content-Profile: pesona")
    @POST("photos")
    suspend fun addPhoto(
        @Header("apikey") apiKey: String,
        @Body body: PhotoInsertRequest
    ): Response<Unit>
}
