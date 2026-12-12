package com.example.pesonadesakm.data.model

import com.google.gson.annotations.SerializedName

data class Ulasan(
    val id: Long,
    @SerializedName("place_id")
    val placeId: String,
    val nama: String,
    val komentar: String,
    @SerializedName("created_at")
    val createdAt: String? = null
)
