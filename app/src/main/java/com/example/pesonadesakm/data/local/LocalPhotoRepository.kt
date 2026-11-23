package com.example.pesonadesakm.data.local

import com.example.pesonadesakm.data.model.Photo
import com.example.pesonadesakm.data.repo.PhotoRepository

class LocalPhotoRepository : PhotoRepository {
    override fun getAll(): List<Photo> {
        return DummyData.photos
    }

    override fun getByCategory(c: String): List<Photo> {
        return DummyData.photos.filter { it.category == c }
    }

    override fun getById(id: String): Photo? {
        return DummyData.photos.find { it.id == id }
    }
}