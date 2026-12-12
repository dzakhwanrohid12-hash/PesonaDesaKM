package com.example.pesonadesakm.gallery

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.example.pesonadesakm.R
import com.example.pesonadesakm.data.remote.RemotePhotoRepository
import com.example.pesonadesakm.databinding.ActivityPhotoDetailBinding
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
            Snackbar.make(binding.root, "Fitur unduh segera hadir", Snackbar.LENGTH_SHORT).show()
        }
    }

    companion object {
        const val EXTRA_PHOTO_ID = "extra_photo_id"
    }
}