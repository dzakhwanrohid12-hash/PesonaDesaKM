package com.example.pesonadesakm.profile

import android.net.Uri
import android.os.Bundle
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.example.pesonadesakm.databinding.ActivityEditProfileBinding
import com.example.pesonadesakm.util.Prefs
import com.example.pesonadesakm.util.applyStatusBarPadding
import com.example.pesonadesakm.util.loadAvatar
import com.google.android.material.snackbar.Snackbar
import java.io.File

class EditProfileActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEditProfileBinding
    private lateinit var prefs: Prefs

    private val pickPhoto = registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) saveAvatar(uri)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        prefs = Prefs(this)

        setSupportActionBar(binding.toolbar)
        binding.toolbar.applyStatusBarPadding()
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }

        // Load current
        binding.etName.setText(prefs.displayName)
        binding.etEmail.setText(prefs.email)
        binding.etPhone.setText(prefs.phone)
        binding.ivAvatar.loadAvatar(prefs.avatarUrl)

        binding.fabChangePhoto.setOnClickListener {
            pickPhoto.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        }

        binding.btnSave.setOnClickListener {
            val name = binding.etName.text.toString().trim()
            val phone = binding.etPhone.text.toString().trim()

            var isValid = true

            if (name.isEmpty()) {
                binding.tilName.error = "Nama tidak boleh kosong"
                isValid = false
            } else {
                binding.tilName.error = null
            }

            if (isValid) {
                prefs.displayName = name
                prefs.phone = phone
                setResult(RESULT_OK)
                finish()
            }
        }
    }

    // Disalin ke penyimpanan privat app (bukan dipakai langsung) karena URI dari Photo Picker
    // hanya valid sekali baca -- tidak persisten lintas restart aplikasi.
    private fun saveAvatar(uri: Uri) {
        try {
            val file = File(filesDir, "avatar.jpg")
            contentResolver.openInputStream(uri)?.use { input ->
                file.outputStream().use { output -> input.copyTo(output) }
            }
            prefs.avatarUrl = file.absolutePath
            binding.ivAvatar.loadAvatar(file.absolutePath)
        } catch (e: Exception) {
            Snackbar.make(binding.root, "Gagal memproses foto", Snackbar.LENGTH_SHORT).show()
        }
    }
}