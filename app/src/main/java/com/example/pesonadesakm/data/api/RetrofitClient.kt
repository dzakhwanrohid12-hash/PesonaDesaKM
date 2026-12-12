package com.example.pesonadesakm.data.api

import com.example.pesonadesakm.BuildConfig
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    // Base URL dan publishable key project Supabase, dari local.properties -> BuildConfig.
    // Jangan pernah memakai secret key / service_role di sini.
    val BASE_URL: String = BuildConfig.SUPABASE_URL
    val API_KEY: String = BuildConfig.SUPABASE_KEY

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val placeService: PlaceApiService by lazy {
        retrofit.create(PlaceApiService::class.java)
    }

    val photoService: PhotoApiService by lazy {
        retrofit.create(PhotoApiService::class.java)
    }

    val ulasanService: UlasanApiService by lazy {
        retrofit.create(UlasanApiService::class.java)
    }
}
