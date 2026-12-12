package com.example.pesonadesakm.data.model

import com.google.gson.annotations.SerializedName

data class PhotoResponse(
    @field:SerializedName("id")
    val id: Long,

    @field:SerializedName("title")
    val title: String,

    @field:SerializedName("subtitle")
    val subtitle: String,

    @field:SerializedName("category")
    val category: String,

    @field:SerializedName("tag")
    val tag: String,

    @field:SerializedName("image_url")
    val imageUrl: String,

    @field:SerializedName("likes")
    val likes: Int,

    @field:SerializedName("views")
    val views: Int,

    @field:SerializedName("place_id")
    val placeId: Long? = null
)
