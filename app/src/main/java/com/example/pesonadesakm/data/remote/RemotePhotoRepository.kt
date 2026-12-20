package com.example.pesonadesakm.data.remote

import android.util.Log
import com.example.pesonadesakm.data.api.RetrofitClient
import com.example.pesonadesakm.data.local.DummyData
import com.example.pesonadesakm.data.model.Photo
import com.example.pesonadesakm.data.model.PhotoInsertRequest
import com.example.pesonadesakm.data.repo.PhotoRepository
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody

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

    // Unggah foto wisatawan: file ke Supabase Storage (bucket "photos"), lalu baris baru
    // di pesona.photos menunjuk ke URL publiknya. Tidak terikat place_id tertentu.
    suspend fun uploadPhoto(fileBytes: ByteArray, title: String, category: String, tag: String): Result<Unit> {
        return try {
            val fileName = "upload_${System.currentTimeMillis()}.jpg"
            val requestBody = fileBytes.toRequestBody("image/jpeg".toMediaType())
            val uploadUrl = "${RetrofitClient.STORAGE_BASE_URL}storage/v1/object/photos/$fileName"
            val uploadResponse = RetrofitClient.storageService.uploadFile(
                url = uploadUrl,
                apiKey = RetrofitClient.API_KEY,
                authorization = "Bearer ${RetrofitClient.API_KEY}",
                contentType = "image/jpeg",
                file = requestBody
            )
            if (!uploadResponse.isSuccessful) {
                return Result.failure(Exception("Gagal mengunggah foto (kode ${uploadResponse.code()})"))
            }

            val publicUrl = "${RetrofitClient.STORAGE_BASE_URL}storage/v1/object/public/photos/$fileName"
            val body = PhotoInsertRequest(
                title = title,
                subtitle = "Diunggah oleh wisatawan",
                category = category,
                tag = tag,
                likes = 0,
                views = 0,
                imageUrl = publicUrl,
                placeId = null
            )
            val insertResponse = RetrofitClient.photoService.addPhoto(RetrofitClient.API_KEY, body)
            if (!insertResponse.isSuccessful) {
                return Result.failure(Exception("Foto terunggah tapi gagal disimpan (kode ${insertResponse.code()})"))
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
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
