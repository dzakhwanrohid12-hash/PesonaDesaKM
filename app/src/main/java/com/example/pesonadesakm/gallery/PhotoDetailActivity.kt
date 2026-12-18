package com.example.pesonadesakm.gallery

import android.content.ContentValues
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.drawable.Drawable
import android.os.Bundle
import android.provider.MediaStore
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.bumptech.glide.request.target.CustomTarget
import com.bumptech.glide.request.transition.Transition
import com.example.pesonadesakm.R
import com.example.pesonadesakm.data.remote.RemotePhotoRepository
import com.example.pesonadesakm.databinding.ActivityPhotoDetailBinding
import com.example.pesonadesakm.util.applyStatusBarMargin
import com.google.android.material.snackbar.Snackbar

class PhotoDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPhotoDetailBinding
    private val repo = RemotePhotoRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPhotoDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val photoId = intent.getStringExtra(EXTRA_PHOTO_ID) ?: return finish()
        val photo = repo.getById(photoId) ?: return finish()

        binding.btnClose.applyStatusBarMargin()
        binding.tvPhotoDetailTitle.applyStatusBarMargin()

        Glide.with(this)
            .load(photo.imageUrl)
            .placeholder(R.drawable.ic_photo_placeholder)
            .error(R.drawable.ic_photo_placeholder)
            .into(binding.ivPhoto)

        binding.tvTitle.text = photo.title
        binding.tvDesc.text = photo.subtitle // Subtitle dipinjam sebagai deskripsi

        binding.btnClose.setOnClickListener {
            finish()
        }

        binding.btnShare.setOnClickListener {
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, "Lihat foto menarik: ${photo.title} dari Desa Wisata Koto Mesjid!")
            }
            startActivity(Intent.createChooser(shareIntent, "Bagikan Foto"))
        }

        binding.btnDownload.setOnClickListener {
            downloadPhoto(photo.imageUrl, photo.title)
        }
    }

    private fun downloadPhoto(url: String, title: String) {
        Snackbar.make(binding.root, "Mengunduh foto...", Snackbar.LENGTH_SHORT).show()
        Glide.with(this)
            .asBitmap()
            .load(url)
            .into(object : CustomTarget<Bitmap>() {
                override fun onResourceReady(resource: Bitmap, transition: Transition<in Bitmap>?) {
                    val saved = saveBitmapToGallery(resource, title)
                    val message = if (saved) "Foto disimpan ke galeri" else "Gagal menyimpan foto"
                    Snackbar.make(binding.root, message, Snackbar.LENGTH_SHORT).show()
                }

                override fun onLoadCleared(placeholder: Drawable?) {}

                override fun onLoadFailed(errorDrawable: Drawable?) {
                    Snackbar.make(binding.root, "Gagal mengunduh foto", Snackbar.LENGTH_SHORT).show()
                }
            })
    }

    // MediaStore (bukan WRITE_EXTERNAL_STORAGE) karena minSdk 29 sudah scoped storage.
    private fun saveBitmapToGallery(bitmap: Bitmap, title: String): Boolean {
        return try {
            val filename = "pesona_${title.replace(" ", "_")}_${System.currentTimeMillis()}.jpg"
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, filename)
                put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
                put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/PesonaKotoMesjid")
            }
            val uri = contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                ?: return false
            contentResolver.openOutputStream(uri)?.use { out ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 95, out)
            } ?: return false
            true
        } catch (e: Exception) {
            false
        }
    }

    companion object {
        const val EXTRA_PHOTO_ID = "extra_photo_id"
    }
}