package com.example.pesonadesakm.data.local

import com.example.pesonadesakm.data.model.Place
import com.example.pesonadesakm.data.model.PlaceCategory
import com.example.pesonadesakm.data.model.Review
import com.example.pesonadesakm.data.model.TourPackage
import com.example.pesonadesakm.data.repo.PlaceRepository

class LocalPlaceRepository : PlaceRepository {
    override fun getAll(): List<Place> {
        return DummyData.places
    }

    override fun getById(id: String): Place? {
        return DummyData.places.find { it.id == id }
    }

    override fun getByCategory(c: PlaceCategory): List<Place> {
        return DummyData.places.filter { it.category == c }
    }

    override fun search(query: String): List<Place> {
        if (query.isBlank()) return getAll()
        val q = query.lowercase()
        return DummyData.places.filter {
            it.name.lowercase().contains(q) || it.tagline.lowercase().contains(q) || it.address.lowercase().contains(q)
        }
    }

    override fun getPackages(): List<TourPackage> {
        return DummyData.tourPackages
    }

    override fun getReviews(placeId: String): List<Review> {
        return DummyData.reviews.filter { it.placeId == placeId }
    }
}