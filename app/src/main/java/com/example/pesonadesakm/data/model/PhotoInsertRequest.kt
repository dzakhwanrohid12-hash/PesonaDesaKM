package com.example.pesonadesakm.data.model

import com.google.gson.annotations.SerializedName

// Body POST ke pesona.photos (fitur Unggah Foto di Gallery). Data class konkret, bukan
// Map<String, Any?> -- Map dengan tipe nilai campuran diterjemahkan jadi wildcard
// (Map<String, ?>) di level reflection, dan Retrofit/Gson tidak bisa membuat konverter
// untuk tipe wildcard (dulu melempar IllegalArgumentException saat runtime).
data class PhotoInsertRequest(
    @SerializedName("title")
    val title: String,

    @SerializedName("subtitle")
    val subtitle: String,

    @SerializedName("category")
    val category: String,

    @SerializedName("tag")
    val tag: String,

    @SerializedName("likes")
    val likes: Int,

    @SerializedName("views")
    val views: Int,

    @SerializedName("image_url")
    val imageUrl: String,

    @SerializedName("place_id")
    val placeId: Long? = null
)
