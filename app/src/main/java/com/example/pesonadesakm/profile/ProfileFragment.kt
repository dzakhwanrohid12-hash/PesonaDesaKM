package com.example.pesonadesakm.profile

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.pesonadesakm.SplashScreenActivity
import com.example.pesonadesakm.auth.LoginActivity
import com.example.pesonadesakm.data.local.DummyData
import com.example.pesonadesakm.databinding.FragmentProfileBinding
import com.example.pesonadesakm.util.Prefs
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!
    private lateinit var prefs: Prefs

    private val editProfileLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == AppCompatActivity.RESULT_OK) {
            loadProfileData()
            Snackbar.make(binding.root, "Profil berhasil diperbarui", Snackbar.LENGTH_SHORT).show()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        prefs = Prefs(requireContext())

        setupClickListeners()
    }

    override fun onResume() {
        super.onResume()
        loadProfileData()
    }

    private fun loadProfileData() {
        binding.tvName.text = prefs.displayName ?: "Nama Pengguna"
        binding.tvUsernameVal.text = "@${prefs.username ?: "username"}"
        binding.tvEmailVal.text = prefs.email ?: "email@domain.com"
        binding.tvPhoneVal.text = prefs.phone ?: "Nomor belum diisi"
    }

    private fun setupClickListeners() {
        binding.btnEditProfile.setOnClickListener {
            editProfileLauncher.launch(Intent(requireContext(), EditProfileActivity::class.java))
        }

        binding.btnCopyUsername.setOnClickListener {
            val clipboard = requireContext().getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            val clip = ClipData.newPlainText("username", binding.tvUsernameVal.text)
            clipboard.setPrimaryClip(clip)
            Snackbar.make(binding.root, "Username disalin", Snackbar.LENGTH_SHORT).show()
        }

        binding.btnChangePassword.setOnClickListener {
            MaterialAlertDialogBuilder(requireContext())
                .setTitle("Ubah Password")
                .setMessage("Fitur ubah password belum tersedia.")
                .setPositiveButton("Tutup", null)
                .show()
        }

        binding.tvPhoneVal.setOnClickListener {
            val phone = prefs.phone ?: return@setOnClickListener
            openWhatsApp(phone)
        }

        binding.btnContactVillage.setOnClickListener {
            openWhatsApp(DummyData.adminWhatsApp)
        }

        binding.menuSaved.setOnClickListener {
            startActivity(Intent(requireContext(), SavedPlacesActivity::class.java))
        }

        binding.menuHelp.setOnClickListener {
            startActivity(Intent(requireContext(), HelpActivity::class.java))
        }

        binding.menuLang.setOnClickListener {
            val options = arrayOf("Bahasa Indonesia (ID)", "English (EN) - Segera Hadir")
            MaterialAlertDialogBuilder(requireContext())
                .setTitle("Pilih Bahasa")
                .setItems(options) { dialog, which ->
                    if (which == 0) {
                        prefs.lang = "id"
                        Snackbar.make(binding.root, "Bahasa diubah ke Indonesia", Snackbar.LENGTH_SHORT).show()
                    } else {
                        Snackbar.make(binding.root, "Bahasa Inggris belum tersedia", Snackbar.LENGTH_SHORT).show()
                    }
                }
                .setNegativeButton("Batal", null)
                .show()
        }

        binding.btnLogout.setOnClickListener {
            MaterialAlertDialogBuilder(requireContext())
                .setTitle("Keluar Akun")
                .setMessage("Keluar dari akun? Anda perlu masuk lagi untuk melanjutkan.")
                .setPositiveButton("Keluar") { _, _ ->
                    prefs.clear()
                    val intent = Intent(requireContext(), LoginActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                }
                .setNegativeButton("Batal", null)
                .show()
        }
    }

    private fun openWhatsApp(phone: String) {
        val intent = Intent(Intent.ACTION_VIEW).apply {
            data = Uri.parse("https://wa.me/$phone")
        }
        try {
            startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(requireContext(), "Aplikasi WhatsApp tidak ditemukan", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}