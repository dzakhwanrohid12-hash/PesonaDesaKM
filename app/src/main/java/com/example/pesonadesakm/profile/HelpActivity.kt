package com.example.pesonadesakm.profile

import android.R
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.pesonadesakm.data.local.DummyData
import com.example.pesonadesakm.databinding.ActivityHelpBinding
import com.example.pesonadesakm.util.applyStatusBarPadding
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class HelpActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHelpBinding

    private val faqs = listOf(
        "Bagaimana cara memesan paket wisata?" to "Saat ini pemesanan paket wisata dapat dilakukan dengan menghubungi admin Pokdarwis melalui WhatsApp pada tombol 'Hubungi Admin' yang tersedia di setiap halaman detail paket.",
        "Di mana lokasi Desa Wisata Koto Mesjid?" to "Desa Wisata Koto Mesjid terletak di Kecamatan XIII Koto Kampar, Kabupaten Kampar, Provinsi Riau.",
        "Apakah ada biaya masuk desa?" to "Untuk informasi biaya masuk tiap destinasi, silakan hubungi admin Pokdarwis melalui tombol 'Hubungi Admin'.",
        "Apakah aman membawa anak-anak?" to "Beberapa destinasi seperti Wisata Edukasi Patin Graha Pratama Fish cocok untuk edukasi anak-anak mengenai budidaya ikan patin."
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHelpBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        binding.toolbar.applyStatusBarPadding()
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }

        val questions = faqs.map { it.first }
        val adapter = ArrayAdapter(this, R.layout.simple_list_item_1, questions)
        binding.lvFaq.adapter = adapter

        binding.lvFaq.setOnItemClickListener { _, _, position, _ ->
            val qa = faqs[position]
            MaterialAlertDialogBuilder(this)
                .setTitle(qa.first)
                .setMessage(qa.second)
                .setPositiveButton("Tutup", null)
                .show()
        }

        binding.btnCall.setOnClickListener {
            val intent = Intent(Intent.ACTION_DIAL).apply {
                data = Uri.parse("tel:${DummyData.adminWhatsApp}")
            }
            try {
                startActivity(intent)
            } catch (e: ActivityNotFoundException) {
                Toast.makeText(this, "Aplikasi Telepon tidak ditemukan", Toast.LENGTH_SHORT).show()
            }
        }
    }
}