package com.example.pesonadesakm.gallery

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.LinearLayout
import android.widget.Spinner
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.MenuProvider
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.recyclerview.widget.GridLayoutManager
import com.example.pesonadesakm.R
import com.example.pesonadesakm.databinding.FragmentGalleryBinding
import com.example.pesonadesakm.util.applyStatusBarPadding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

import com.example.pesonadesakm.data.remote.RemotePhotoRepository
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class GalleryFragment : Fragment() {

    private var _binding: FragmentGalleryBinding? = null
    private val binding get() = _binding!!
    
    private val repo = RemotePhotoRepository()
    private lateinit var photoAdapter: PhotoAdapter

    private val pickUploadPhoto = registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) showUploadFormDialog(uri)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentGalleryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupToolbar()
        
        // Memanggil data foto dari Supabase (REST API)
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                binding.progressBar.visibility = View.VISIBLE
                repo.getPhotosFromApi()
                
                // Setelah selesai ambil dari API, setup RecyclerView-nya
                setupGallery()
                setupFilters()
                setupCta()
            } catch (e: Exception) {
                Snackbar.make(binding.root, "Gagal mengambil foto dari server", Snackbar.LENGTH_LONG).show()
                // Jika offline/gagal, tampilkan foto dummy cadangan agar tidak blank
                setupGallery()
                setupFilters()
                setupCta()
            } finally {
                binding.progressBar.visibility = View.GONE
            }
        }
    }

    private fun setupToolbar() {
        val activity = requireActivity() as AppCompatActivity
        activity.setSupportActionBar(binding.toolbar)
        binding.toolbar.applyStatusBarPadding()
        
        activity.addMenuProvider(object : MenuProvider {
            override fun onCreateMenu(menu: Menu, menuInflater: MenuInflater) {
                menuInflater.inflate(R.menu.gallery_menu, menu)
            }

            override fun onMenuItemSelected(menuItem: MenuItem): Boolean {
                return when (menuItem.itemId) {
                    R.id.action_search -> {
                        showSearchDialog()
                        true
                    }
                    R.id.action_share -> {
                        shareGallery()
                        true
                    }
                    else -> false
                }
            }
        }, viewLifecycleOwner, Lifecycle.State.RESUMED)
    }

    private fun setupGallery() {
        val photos = repo.getAll()
        binding.chipTotal.text = "${photos.size} Foto Visual"
        photoAdapter = PhotoAdapter(
            photos = photos,
            onItemClick = { photo ->
                val intent = Intent(requireContext(), PhotoDetailActivity::class.java).apply {
                    putExtra(PhotoDetailActivity.EXTRA_PHOTO_ID, photo.id)
                }
                startActivity(intent)
            }
        )
        
        binding.rvGallery.apply {
            layoutManager = GridLayoutManager(requireContext(), 2)
            adapter = photoAdapter
        }
        
        updateEmptyState(photos.isEmpty())
    }
    
    private fun setupFilters() {
        binding.cgFilters.setOnCheckedStateChangeListener { _, checkedIds ->
            if (checkedIds.isEmpty()) return@setOnCheckedStateChangeListener
            
            val checkedId = checkedIds.first()
            val filteredList = when (checkedId) {
                R.id.chipDest -> repo.getByCategory("Destinasi")
                R.id.chipCulinary -> repo.getByCategory("Kuliner Patin")
                R.id.chipHomestay -> repo.getByCategory("Homestay")
                R.id.chipCulture -> repo.getByCategory("Budaya Desa")
                else -> repo.getAll()
            }
            photoAdapter.updateData(filteredList)
            updateEmptyState(filteredList.isEmpty())
        }
    }
    
    private fun showSearchDialog() {
        val input = TextInputEditText(requireContext())
        val layout = TextInputLayout(requireContext()).apply {
            hint = "Judul atau tag foto"
            setPadding(48, 16, 48, 0)
            addView(input)
        }
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Cari Foto")
            .setView(layout)
            .setNegativeButton("Batal", null)
            .setPositiveButton("Cari") { _, _ ->
                val q = input.text?.toString()?.trim().orEmpty()
                val result = if (q.isBlank()) {
                    repo.getAll()
                } else {
                    repo.getAll().filter {
                        it.title.contains(q, ignoreCase = true) || it.subtitle.contains(q, ignoreCase = true) || it.tag.contains(q, ignoreCase = true)
                    }
                }
                photoAdapter.updateData(result)
                updateEmptyState(result.isEmpty())
            }
            .show()
    }

    private fun shareGallery() {
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, "Lihat galeri foto Desa Wisata Koto Mesjid di aplikasi Pesona Koto Mesjid!")
        }
        startActivity(Intent.createChooser(shareIntent, "Bagikan Galeri"))
    }

    private fun setupCta() {
        binding.btnUpload.setOnClickListener {
            pickUploadPhoto.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        }
    }

    private fun showUploadFormDialog(uri: Uri) {
        val ctx = requireContext()
        val container = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 24, 48, 0)
        }
        val titleInput = TextInputEditText(ctx)
        val titleLayout = TextInputLayout(ctx).apply {
            hint = "Judul foto"
            addView(titleInput)
        }
        val categories = listOf("Destinasi", "Kuliner Patin", "Homestay", "Budaya Desa")
        val spinner = Spinner(ctx).apply {
            adapter = ArrayAdapter(ctx, android.R.layout.simple_spinner_dropdown_item, categories)
        }
        container.addView(titleLayout)
        container.addView(spinner)

        MaterialAlertDialogBuilder(ctx)
            .setTitle("Unggah Foto")
            .setView(container)
            .setNegativeButton("Batal", null)
            .setPositiveButton("Unggah") { _, _ ->
                val title = titleInput.text?.toString()?.trim().orEmpty()
                if (title.isBlank()) {
                    Snackbar.make(binding.root, "Judul foto tidak boleh kosong", Snackbar.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                val category = categories[spinner.selectedItemPosition]
                uploadPhoto(uri, title, category)
            }
            .show()
    }

    private fun uploadPhoto(uri: Uri, title: String, category: String) {
        binding.progressBar.visibility = View.VISIBLE
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val bytes = requireContext().contentResolver.openInputStream(uri)?.use { it.readBytes() }
                if (bytes == null) {
                    Snackbar.make(binding.root, "Gagal membaca foto", Snackbar.LENGTH_SHORT).show()
                    return@launch
                }
                val result = repo.uploadPhoto(bytes, title, category, tag = category)
                result.onSuccess {
                    Snackbar.make(binding.root, "Foto berhasil diunggah", Snackbar.LENGTH_SHORT).show()
                    repo.getPhotosFromApi()
                    setupGallery()
                    setupFilters()
                }.onFailure { e ->
                    Snackbar.make(binding.root, e.message ?: "Gagal mengunggah foto", Snackbar.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                Snackbar.make(binding.root, "Gagal mengunggah foto", Snackbar.LENGTH_LONG).show()
            } finally {
                binding.progressBar.visibility = View.GONE
            }
        }
    }
    
    private fun updateEmptyState(isEmpty: Boolean) {
        if (isEmpty) {
            binding.rvGallery.visibility = View.GONE
            binding.emptyState.visibility = View.VISIBLE
        } else {
            binding.rvGallery.visibility = View.VISIBLE
            binding.emptyState.visibility = View.GONE
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}