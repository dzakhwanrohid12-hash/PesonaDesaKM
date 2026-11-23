package com.example.pesonadesakm.data.repo

import com.example.pesonadesakm.data.model.Photo
import com.example.pesonadesakm.data.model.Place
import com.example.pesonadesakm.data.model.PlaceCategory
import com.example.pesonadesakm.data.model.Review
import com.example.pesonadesakm.data.model.TourPackage
import com.example.pesonadesakm.data.model.UserProfile

interface PlaceRepository {
    fun getAll(): List<Place>
    fun getById(id: String): Place?
    fun getByCategory(c: PlaceCategory): List<Place>
    fun search(query: String): List<Place>
    fun getPackages(): List<TourPackage>
    fun getReviews(placeId: String): List<Review>
}

interface PhotoRepository {
    fun getAll(): List<Photo>
    fun getByCategory(c: String): List<Photo>
    fun getById(id: String): Photo?
}

interface AuthRepository {
    fun login(id: String, pw: String): Result<UserProfile>
    fun register(name: String, email: String, phone: String, pw: String): Result<UserProfile>
    fun logout()
}

interface ProfileRepository {
    fun get(): UserProfile
    fun update(p: UserProfile)
}