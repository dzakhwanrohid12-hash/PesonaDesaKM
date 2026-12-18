package com.example.pesonadesakm.data.api

import com.example.pesonadesakm.BuildConfig
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    // Base URL dan publishable key project Supabase, dari local.properties -> BuildConfig.
    // Jangan pernah memakai secret key / service_role di sini.
    val BASE_URL: String = BuildConfig.SUPABASE_URL
    val API_KEY: String = BuildConfig.SUPABASE_KEY

    // SUPABASE_URL berakhiran ".../rest/v1/" (dipakai PostgREST); Storage API ada di path
    // saudara ".../storage/v1/...", bukan di bawah "/rest/v1/" -- jadi base URL-nya dihitung
    // ulang dari root project, dipakai lewat @Url penuh di StorageApiService.
    val STORAGE_BASE_URL: String = BASE_URL.removeSuffix("rest/v1/")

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

    val storageService: StorageApiService by lazy {
        retrofit.create(StorageApiService::class.java)
    }
}
