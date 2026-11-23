package com.example.pesonadesakm.data.local.room

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val id: String,
    val name: String,
    val categoryName: String,
    val address: String,
    val rating: Double,
    val imageUrl: String
)