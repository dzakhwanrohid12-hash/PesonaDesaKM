package com.example.pesonadesakm.data.model

enum class PlaceCategory {
    DESTINASI, KULINER, HOMESTAY, OLEH_OLEH
}

data class Place(
    val id: String, 
    val name: String, 
    val category: PlaceCategory,
    val tagline: String, 
    val description: String,
    val priceFrom: Long?, 
    val priceUnit: String?,
    val rating: Double, 
    val reviewCount: Int,
    val address: String, 
    val latitude: Double, 
    val longitude: Double,
    val imageUrl: String, 
    val badges: List<String>, 
    val facilities: List<String>,
    val openInfo: String, 
    val adminWhatsApp: String, 
    val isPopular: Boolean
)

data class TourPackage(
    val id: String, 
    val title: String, 
    val subtitle: String,
    val priceFrom: Long, 
    val rating: Double, 
    val reviewCount: Int, 
    val imageUrl: String, 
    val placeId: String
)

data class Photo(
    val id: String, 
    val title: String, 
    val subtitle: String, 
    val category: String, 
    val tag: String, 
    val likes: Int, 
    val views: Int, 
    val imageUrl: String, 
    val placeId: String?
)

data class Review(
    val id: String, 
    val placeId: String, 
    val author: String, 
    val avatarUrl: String,
    val rating: Int, 
    val comment: String, 
    val date: String
)

data class UserProfile(
    val username: String, 
    val displayName: String, 
    val email: String, 
    val phone: String, 
    val avatarUrl: String?
)