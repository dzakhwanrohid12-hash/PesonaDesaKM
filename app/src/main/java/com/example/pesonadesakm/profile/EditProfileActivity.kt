package com.example.pesonadesakm.profile

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.pesonadesakm.databinding.ActivityEditProfileBinding
import com.example.pesonadesakm.util.Prefs
import com.example.pesonadesakm.util.applyStatusBarPadding

class EditProfileActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEditProfileBinding
    private lateinit var prefs: Prefs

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
}