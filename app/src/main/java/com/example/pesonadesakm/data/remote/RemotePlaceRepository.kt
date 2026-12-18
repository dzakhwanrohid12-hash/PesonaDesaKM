package com.example.pesonadesakm.data.remote

import android.util.Log
import com.example.pesonadesakm.data.api.RetrofitClient
import com.example.pesonadesakm.data.local.DummyData
import com.example.pesonadesakm.data.model.Place
import com.example.pesonadesakm.data.model.PlaceCategory
import com.example.pesonadesakm.data.model.TourPackage
import com.example.pesonadesakm.data.repo.PlaceRepository

class RemotePlaceRepository : PlaceRepository {

    // Cache disimpan di SharedPlaceData (singleton) agar semua layar (Home, Maps,
    // Kategori, Detail, Tersimpan, Gallery) membaca satu sumber data yang sama.
    private var cachedPlaces: List<Place>?
        get() = SharedPlaceData.places
        set(value) { SharedPlaceData.places = value }

    // Fungsi suspend untuk memanggil API
    suspend fun getPlacesFromApi(): List<Place> {
        return try {
            val response = RetrofitClient.placeService.getPlaces(RetrofitClient.API_KEY)
            val places = response.map { dto ->
                // Parsing kategori string dari Supabase ke Enum
                val categoryEnum = when (dto.category.lowercase()) {
                    "wisata", "destinasi" -> PlaceCategory.DESTINASI
                    "patin center", "kuliner" -> PlaceCategory.KULINER
                    "homestay" -> PlaceCategory.HOMESTAY
                    else -> PlaceCategory.OLEH_OLEH
                }

                Place(
                    id = dto.id.toString(),
                    name = dto.name,
                    category = categoryEnum,
                    tagline = dto.category, // fallback jika null
                    description = dto.description ?: "",
                    priceFrom = null,
                    priceUnit = null,
                    rating = 0.0,
                    reviewCount = 0,
                    address = "Koto Mesjid",
                    latitude = dto.latitude,
                    longitude = dto.longitude,
                    imageUrl = dto.photoUrl ?: "", // "" -> placeholder netral (foto asli belum ada, lihat docs/foto_checklist.md)
                    badges = emptyList(),
                    facilities = emptyList(),
                    openInfo = "Buka hari ini",
                    adminWhatsApp = DummyData.adminWhatsApp,
                    isPopular = false
                )
            }
            cachedPlaces = places
            places
        } catch (e: Exception) {
            Log.e("RemoteRepo", "Gagal mengambil data dari Supabase", e)
            throw e // Lemparkan error agar ditangani oleh Fragment/Activity (try-catch)
        }
    }

    // --- Override antarmuka PlaceRepository ---

    override fun getAll(): List<Place> {
        return cachedPlaces ?: DummyData.places
    }

    override fun getById(id: String): Place? {
        return cachedPlaces?.find { it.id == id } ?: DummyData.places.find { it.id == id }
    }

    override fun getByCategory(c: PlaceCategory): List<Place> {
        return cachedPlaces?.filter { it.category == c } ?: DummyData.places.filter { it.category == c }
    }

    override fun search(query: String): List<Place> {
        val q = query.lowercase()
        val source = cachedPlaces ?: DummyData.places
        if (query.isBlank()) return source
        return source.filter {
            it.name.lowercase().contains(q) || it.tagline.lowercase().contains(q) || it.address.lowercase().contains(q)
        }
    }

    // Dummy (karena belum ada tabel Packages di database Anda) -- foto paket dipinjam
    // dari foto Place tujuannya (lihat docs/foto_checklist.md) selama belum ada foto asli paket.
    override fun getPackages(): List<TourPackage> {
        val places = getAll()
        return DummyData.tourPackages.map { pkg ->
            if (pkg.imageUrl.isBlank()) {
                val place = places.find { it.id == pkg.placeId }
                if (place != null) pkg.copy(imageUrl = place.imageUrl) else pkg
            } else pkg
        }
    }
}
