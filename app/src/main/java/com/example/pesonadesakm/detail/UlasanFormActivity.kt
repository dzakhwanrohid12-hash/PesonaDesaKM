package com.example.pesonadesakm.detail

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.pesonadesakm.data.api.RetrofitClient
import com.example.pesonadesakm.databinding.ActivityUlasanFormBinding
import com.example.pesonadesakm.util.applyStatusBarPadding
import kotlinx.coroutines.launch

class UlasanFormActivity : AppCompatActivity() {

    private lateinit var binding: ActivityUlasanFormBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityUlasanFormBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val placeId = intent.getStringExtra(EXTRA_PLACE_ID)
        if (placeId == null) {
            Toast.makeText(this, "ID Tempat tidak valid", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        val isEdit = intent.hasExtra(EXTRA_ID)
        val ulasanId = intent.getLongExtra(EXTRA_ID, 0)

        binding.toolbar.title = if (isEdit) "Edit Ulasan" else "Tambah Ulasan"
        binding.toolbar.setNavigationOnClickListener { finish() }
        binding.toolbar.applyStatusBarPadding()

        binding.btnSaveUlasan.text = if (isEdit) "Update" else "Simpan"
        if (isEdit) {
            binding.etNama.setText(intent.getStringExtra(EXTRA_NAMA))
            binding.etKomentar.setText(intent.getStringExtra(EXTRA_KOMENTAR))
        }

        binding.btnSaveUlasan.setOnClickListener {
            val nama = binding.etNama.text.toString().trim()
            val komentar = binding.etKomentar.text.toString().trim()
            if (nama.isBlank() || komentar.isBlank()) {
                Toast.makeText(this, "Isi nama dan komentar", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val data = if (isEdit) {
                mapOf("nama" to nama, "komentar" to komentar)
            } else {
                mapOf("place_id" to placeId, "nama" to nama, "komentar" to komentar)
            }

            binding.btnSaveUlasan.isEnabled = false
            lifecycleScope.launch {
                try {
                    val api = RetrofitClient.ulasanService
                    val response = if (isEdit) {
                        api.editUlasan(RetrofitClient.API_KEY, "eq.$ulasanId", data)
                    } else {
                        api.addUlasan(RetrofitClient.API_KEY, data)
                    }
                    if (response.isSuccessful) {
                        finish()
                    } else {
                        Toast.makeText(this@UlasanFormActivity, "Gagal: ${response.code()}", Toast.LENGTH_SHORT).show()
                        binding.btnSaveUlasan.isEnabled = true
                    }
                } catch (e: Exception) {
                    Toast.makeText(this@UlasanFormActivity, "Koneksi gagal", Toast.LENGTH_SHORT).show()
                    binding.btnSaveUlasan.isEnabled = true
                }
            }
        }
    }

    companion object {
        const val EXTRA_PLACE_ID = "extra_place_id"
        const val EXTRA_ID = "extra_id"
        const val EXTRA_NAMA = "extra_nama"
        const val EXTRA_KOMENTAR = "extra_komentar"
    }
}
