package com.example.pesonadesakm.auth

import android.os.Bundle
import android.util.Patterns
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.pesonadesakm.data.local.LocalAuthRepository
import com.example.pesonadesakm.databinding.ActivityRegisterBinding
import com.example.pesonadesakm.util.applyStatusBarPadding

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding
    private val authRepo by lazy { LocalAuthRepository(this) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        binding.toolbar.applyStatusBarPadding()
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowTitleEnabled(false)

        binding.toolbar.setNavigationOnClickListener {
            finish()
        }

        binding.tvLogin.setOnClickListener {
            finish()
        }

        binding.btnRegister.setOnClickListener {
            val name = binding.etName.text?.toString()?.trim() ?: ""
            val email = binding.etEmail.text?.toString()?.trim() ?: ""
            val phone = binding.etPhone.text?.toString()?.trim() ?: ""
            val password = binding.etPassword.text?.toString() ?: ""
            val confirm = binding.etConfirmPassword.text?.toString() ?: ""

            var isValid = true

            if (name.isEmpty()) {
                binding.tilName.error = "Nama tidak boleh kosong"
                isValid = false
            } else {
                binding.tilName.error = null
            }

            if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                binding.tilEmail.error = "Email tidak valid"
                isValid = false
            } else {
                binding.tilEmail.error = null
            }

            if (phone.isEmpty()) {
                binding.tilPhone.error = "WhatsApp tidak boleh kosong"
                isValid = false
            } else {
                binding.tilPhone.error = null
            }

            if (password.length < 6) {
                binding.tilPassword.error = "Password minimal 6 karakter"
                isValid = false
            } else {
                binding.tilPassword.error = null
            }

            if (password != confirm) {
                binding.tilConfirmPassword.error = "Password tidak sama"
                isValid = false
            } else {
                binding.tilConfirmPassword.error = null
            }

            if (isValid) {
                val result = authRepo.register(name, email, phone, password)
                if (result.isSuccess) {
                    // Gunakan Toast agar lebih aman dari window leak saat activity di-finish
                    Toast.makeText(this, "Pendaftaran berhasil, silakan masuk", Toast.LENGTH_LONG).show()
                    finish()
                } else {
                    Toast.makeText(this, result.exceptionOrNull()?.message ?: "Gagal daftar", Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}