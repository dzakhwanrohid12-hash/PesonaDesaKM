package com.example.pesonadesakm.gallery

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.MenuProvider
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.recyclerview.widget.GridLayoutManager
import com.example.pesonadesakm.R
import com.example.pesonadesakm.databinding.FragmentGalleryBinding
import com.example.pesonadesakm.util.applyStatusBarPadding
import com.google.android.material.snackbar.Snackbar

import com.example.pesonadesakm.data.remote.RemotePhotoRepository
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class GalleryFragment : Fragment() {

    private var _binding: FragmentGalleryBinding? = null
    private val binding get() = _binding!!
    
    private val repo = RemotePhotoRepository()
    private lateinit var photoAdapter: PhotoAdapter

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
                        Snackbar.make(binding.root, "Fitur cari segera hadir", Snackbar.LENGTH_SHORT).show()
                        true
                    }
                    R.id.action_share -> {
                        Snackbar.make(binding.root, "Fitur bagikan galeri segera hadir", Snackbar.LENGTH_SHORT).show()
                        true
                    }
                    else -> false
                }
            }
        }, viewLifecycleOwner, Lifecycle.State.RESUMED)
    }

    private fun setupGallery() {
        val photos = repo.getAll()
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
    
    private fun setupCta() {
        binding.btnUpload.setOnClickListener {
            Snackbar.make(binding.root, "Unggah foto tersedia setelah integrasi Supabase (Fase 2)", Snackbar.LENGTH_LONG).show()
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