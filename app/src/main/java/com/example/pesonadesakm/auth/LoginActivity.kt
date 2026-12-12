package com.example.pesonadesakm.auth

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.pesonadesakm.BaseActivity
import com.example.pesonadesakm.data.local.LocalAuthRepository
import com.example.pesonadesakm.databinding.ActivityLoginBinding
import com.example.pesonadesakm.util.Prefs
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private val authRepo by lazy { LocalAuthRepository(this) }
    private lateinit var prefs: Prefs

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        prefs = Prefs(this)
        
        // Auto-fill untuk mempermudah saat testing
        binding.etIdentifier.setText("dakhwan")
        binding.etPassword.setText("dakhwan")
        
        binding.tvRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }

        binding.btnLogin.setOnClickListener {
            val identifier = binding.etIdentifier.text.toString().trim()
            val password = binding.etPassword.text.toString()

            var isValid = true

            if (identifier.isEmpty()) {
                binding.tilIdentifier.error = "Email/Username tidak boleh kosong"
                isValid = false
            } else {
                binding.tilIdentifier.error = null
            }

            if (password.length < 6) {
                binding.tilPassword.error = "Password minimal 6 karakter"
                isValid = false
            } else {
                binding.tilPassword.error = null
            }

            if (isValid) {
                val result = authRepo.login(identifier, password)
                if (result.isSuccess) {
                    val user = result.getOrNull()
                    prefs.isLogin = true
                    prefs.username = user?.username
                    prefs.displayName = user?.displayName
                    prefs.email = user?.email
                    prefs.phone = user?.phone
                    prefs.avatarUrl = user?.avatarUrl
                    prefs.rememberMe = binding.cbRemember.isChecked

                    val intent = Intent(this, BaseActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                    finish()
                } else {
                    MaterialAlertDialogBuilder(this)
                        .setTitle("Login Gagal")
                        .setMessage("Silahkan coba lagi. Pastikan Email/Username dan Password benar.")
                        .setPositiveButton("OK", null)
                        .show()
                }
            }
        }

        binding.tvForgot.setOnClickListener {
            MaterialAlertDialogBuilder(this)
                .setTitle("Lupa Password")
                .setMessage("Fitur reset password belum tersedia di versi ini.")
                .setPositiveButton("OK", null)
                .show()
        }

        binding.btnGoogle.setOnClickListener {
            Snackbar.make(binding.root, "Segera hadir di versi berikutnya", Snackbar.LENGTH_SHORT).show()
        }

        binding.btnApple.setOnClickListener {
            Snackbar.make(binding.root, "Segera hadir di versi berikutnya", Snackbar.LENGTH_SHORT).show()
        }
    }
}