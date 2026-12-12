package com.example.pesonadesakm.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val id: String,
    val name: String,
    val categoryName: String,
    val address: String,
    val rating: Double,
    val imageUrl: String,
    val type: String = TYPE_PLACE,
    val refPlaceId: String? = null
) {
    companion object {
        const val TYPE_PLACE = "PLACE"
        const val TYPE_PAKET = "PAKET"
    }
}
