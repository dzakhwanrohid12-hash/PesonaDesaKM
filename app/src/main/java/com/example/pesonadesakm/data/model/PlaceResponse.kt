package com.example.pesonadesakm.data.model

import com.google.gson.annotations.SerializedName

data class PlaceResponse(
    @field:SerializedName("id")
    val id: Long,

    @field:SerializedName("name")
    val name: String,

    @field:SerializedName("category")
    val category: String,

    @field:SerializedName("description")
    val description: String? = null,

    @field:SerializedName("latitude")
    val latitude: Double,

    @field:SerializedName("longitude")
    val longitude: Double,

    @field:SerializedName("photo_url")
    val photoUrl: String? = null
)
