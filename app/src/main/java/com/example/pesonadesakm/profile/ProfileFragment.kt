package com.example.pesonadesakm.profile

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.text.InputType
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.pesonadesakm.SplashScreenActivity
import com.example.pesonadesakm.auth.LoginActivity
import com.example.pesonadesakm.data.local.DummyData
import com.example.pesonadesakm.data.local.LocalAuthRepository
import com.example.pesonadesakm.databinding.FragmentProfileBinding
import com.example.pesonadesakm.util.Prefs
import com.example.pesonadesakm.util.applyStatusBarMargin
import com.example.pesonadesakm.util.loadAvatar
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!
    private lateinit var prefs: Prefs
    private val authRepo by lazy { LocalAuthRepository(requireContext()) }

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

        binding.btnEditProfile.applyStatusBarMargin()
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
        binding.ivAvatar.loadAvatar(prefs.avatarUrl)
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
            showChangePasswordDialog()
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
            // Hanya Bahasa Indonesia yang didukung saat ini -- opsi lain tidak ditampilkan
            // daripada menampilkan pilihan yang ujung-ujungnya ditolak (lihat docs/audit.md).
            prefs.lang = "id"
            Snackbar.make(binding.root, "Aplikasi ini memakai Bahasa Indonesia", Snackbar.LENGTH_SHORT).show()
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

    private fun showChangePasswordDialog() {
        val ctx = requireContext()
        val container = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 24, 48, 0)
        }
        fun passwordField(hintText: String): TextInputEditText {
            val input = TextInputEditText(ctx).apply {
                inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
            }
            val til = TextInputLayout(ctx).apply {
                hint = hintText
                endIconMode = TextInputLayout.END_ICON_PASSWORD_TOGGLE
                addView(input)
            }
            container.addView(til)
            return input
        }

        val etOld = passwordField("Password lama")
        val etNew = passwordField("Password baru")
        val etConfirm = passwordField("Konfirmasi password baru")

        MaterialAlertDialogBuilder(ctx)
            .setTitle("Ubah Password")
            .setView(container)
            .setNegativeButton("Batal", null)
            .setPositiveButton("Simpan") { _, _ ->
                val old = etOld.text?.toString().orEmpty()
                val new = etNew.text?.toString().orEmpty()
                val confirm = etConfirm.text?.toString().orEmpty()
                when {
                    old.isBlank() || new.isBlank() ->
                        Snackbar.make(binding.root, "Isi semua kolom", Snackbar.LENGTH_SHORT).show()
                    new.length < 6 ->
                        Snackbar.make(binding.root, "Password baru minimal 6 karakter", Snackbar.LENGTH_SHORT).show()
                    new != confirm ->
                        Snackbar.make(binding.root, "Konfirmasi password tidak sama", Snackbar.LENGTH_SHORT).show()
                    else -> {
                        val id = prefs.username ?: prefs.email
                        if (id == null) {
                            Snackbar.make(binding.root, "Akun tidak ditemukan", Snackbar.LENGTH_SHORT).show()
                            return@setPositiveButton
                        }
                        authRepo.changePassword(id, old, new)
                            .onSuccess {
                                Snackbar.make(binding.root, "Password berhasil diubah", Snackbar.LENGTH_SHORT).show()
                            }
                            .onFailure { e ->
                                Snackbar.make(binding.root, e.message ?: "Gagal mengubah password", Snackbar.LENGTH_SHORT).show()
                            }
                    }
                }
            }
            .show()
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