package com.example.pesonadesakm.data.remote

import android.util.Log
import com.example.pesonadesakm.data.api.RetrofitClient
import com.example.pesonadesakm.data.local.DummyData
import com.example.pesonadesakm.data.model.Photo
import com.example.pesonadesakm.data.repo.PhotoRepository

class RemotePhotoRepository : PhotoRepository {

    // Kita menggunakan Singleton agar cache tetap hidup antar-Activity
    private var cachedPhotos: List<Photo>?
        get() = SharedPhotoData.photos
        set(value) { SharedPhotoData.photos = value }

    // Fungsi suspend untuk memanggil API
    suspend fun getPhotosFromApi(): List<Photo> {
        return try {
            val response = RetrofitClient.photoService.getPhotos(RetrofitClient.API_KEY)
            val photos = response.map { dto ->
                Photo(
                    id = dto.id.toString(),
                    title = dto.title,
                    subtitle = dto.subtitle,
                    category = dto.category,
                    tag = dto.tag,
                    likes = dto.likes,
                    views = dto.views,
                    imageUrl = dto.imageUrl,
                    placeId = dto.placeId?.toString()
                )
            }
            cachedPhotos = photos
            photos
        } catch (e: Exception) {
            Log.e("RemotePhotoRepo", "Gagal mengambil data foto dari Supabase", e)
            throw e // Lemparkan error agar ditangani oleh UI
        }
    }

    // --- Override antarmuka PhotoRepository ---

    override fun getAll(): List<Photo> {
        return cachedPhotos ?: DummyData.photos
    }

    override fun getByCategory(c: String): List<Photo> {
        val source = cachedPhotos ?: DummyData.photos
        if (c == "Semua") return source
        return source.filter { it.category == c }
    }

    override fun getById(id: String): Photo? {
        val source = cachedPhotos ?: DummyData.photos
        return source.find { it.id == id }
    }
}
