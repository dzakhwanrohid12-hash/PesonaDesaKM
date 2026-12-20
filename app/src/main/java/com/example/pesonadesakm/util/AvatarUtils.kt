package com.example.pesonadesakm.util

import android.widget.ImageView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CircleCrop
import com.bumptech.glide.signature.ObjectKey
import java.io.File

// Dipanggil hanya kalau path tidak kosong -- state default (ic_person + tint + padding)
// dari XML dibiarkan apa adanya selama foto belum pernah diunggah.
fun ImageView.loadAvatar(path: String?) {
    if (path.isNullOrBlank()) return
    val file = File(path)
    if (!file.exists()) return
    imageTintList = null
    setPadding(0, 0, 0, 0)
    scaleType = ImageView.ScaleType.CENTER_CROP
    Glide.with(this)
        // Nama file avatar selalu sama (ditimpa tiap ganti foto) -- signature berdasarkan
        // waktu modifikasi supaya Glide tidak menampilkan cache foto lama.
        .load(file)
        .signature(ObjectKey(file.lastModified()))
        .transform(CircleCrop())
        .into(this)
}
