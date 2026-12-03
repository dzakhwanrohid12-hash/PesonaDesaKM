package com.example.pesonadesakm.home

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.MenuProvider
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.pesonadesakm.R
import com.example.pesonadesakm.data.local.DummyData
import com.example.pesonadesakm.data.remote.RemotePlaceRepository
import com.example.pesonadesakm.data.local.room.AppDatabase
import com.example.pesonadesakm.data.local.room.FavoriteDao
import com.example.pesonadesakm.data.local.room.FavoriteEntity
import com.example.pesonadesakm.data.model.Place
import com.example.pesonadesakm.data.model.PlaceCategory
import com.example.pesonadesakm.databinding.FragmentHomeBinding
import com.example.pesonadesakm.tutorial.TutorialActivity
import com.example.pesonadesakm.util.Prefs
import com.google.android.material.chip.Chip
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private val repo = RemotePlaceRepository()
    private lateinit var packageAdapter: PackageAdapter
    private lateinit var popularAdapter: PlaceCardAdapter
    private lateinit var prefs: Prefs
    
    private lateinit var db: AppDatabase
    private lateinit var favoriteDao: FavoriteDao

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        prefs = Prefs(requireContext())
        db = AppDatabase.getDatabase(requireContext())
        favoriteDao = db.favoriteDao()
        
        setupToolbar()
        setupHeader()
        
        // Mulai memuat data dari Supabase
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                binding.progressBar.visibility = View.VISIBLE
                repo.getPlacesFromApi()
                
                // Panggil setup UI setelah data berhasil diambil
                setupPackages()
                setupPopular()
                setupCategories()
                setupCulture()
            } catch (e: Exception) {
                Snackbar.make(binding.root, "Gagal memuat data dari server.", Snackbar.LENGTH_LONG).show()
                // Panggil setup UI menggunakan data cadangan (DummyData) agar layar tidak kosong
                setupPackages()
                setupPopular()
                setupCategories()
                setupCulture()
            } finally {
                binding.progressBar.visibility = View.GONE
            }
        }
    }
    
    override fun onResume() {
        super.onResume()
        refreshFavorites()
    }

    private fun refreshFavorites() {
        lifecycleScope.launch(Dispatchers.IO) {
            val favs = favoriteDao.getAllFavorites().map { it.id }.toSet()
            withContext(Dispatchers.Main) {
                if (::popularAdapter.isInitialized) {
                    popularAdapter.favoriteIds = favs
                    popularAdapter.notifyDataSetChanged()
                }
                if (::packageAdapter.isInitialized) {
                    packageAdapter.favoriteIds = favs
                    packageAdapter.notifyDataSetChanged()
                }
            }
        }
    }

    private fun toggleFavorite(place: Place) {
        lifecycleScope.launch(Dispatchers.IO) {
            val isFav = favoriteDao.isFavorite(place.id)
            if (isFav) {
                favoriteDao.deleteFavorite(place.id)
            } else {
                favoriteDao.insertFavorite(
                    FavoriteEntity(place.id, place.name, place.category.name, place.address, place.rating, place.imageUrl)
                )
            }
            refreshFavorites() // Update UI immediately after DB update
        }
    }

    
    private fun setupToolbar() {
        val activity = requireActivity() as AppCompatActivity
        activity.setSupportActionBar(binding.toolbar)
        
        activity.addMenuProvider(object : MenuProvider {
            override fun onCreateMenu(menu: Menu, menuInflater: MenuInflater) {
                menuInflater.inflate(R.menu.home_menu, menu)
            }

            override fun onMenuItemSelected(menuItem: MenuItem): Boolean {
                return when (menuItem.itemId) {
                    R.id.action_info -> {
                        startActivity(Intent(requireContext(), TutorialActivity::class.java))
                        true
                    }
                    R.id.action_about -> {
                        MaterialAlertDialogBuilder(requireContext())
                            .setTitle("Tentang Aplikasi")
                            .setMessage("Pesona Koto Mesjid v1.0.0\n\nAplikasi ini dikembangkan untuk memfasilitasi informasi pariwisata Desa Wisata Koto Mesjid.")
                            .setPositiveButton("Tutup", null)
                            .show()
                        true
                    }
                    else -> false
                }
            }
        }, viewLifecycleOwner, Lifecycle.State.RESUMED)
    }
    
    private fun setupHeader() {
        val name = prefs.displayName ?: prefs.username ?: "Wisatawan"
        binding.tvGreeting.text = "Halo, $name!"
        
        // Setup klik pencarian (akan mengarah ke pencarian/kategori nantinya di M5)
        binding.searchContainer.setOnClickListener {
            Snackbar.make(binding.root, "Fitur pencarian segera hadir", Snackbar.LENGTH_SHORT).show()
        }
    }
    
    private fun setupCategories() {
        binding.catDestinasi.setOnClickListener { openCategory(PlaceCategory.DESTINASI) }
        binding.catKuliner.setOnClickListener { openCategory(PlaceCategory.KULINER) }
        binding.catHomestay.setOnClickListener { openCategory(PlaceCategory.HOMESTAY) }
        binding.catOlehOleh.setOnClickListener { openCategory(PlaceCategory.OLEH_OLEH) }
    }
    
    private fun openCategory(category: PlaceCategory) {
        // Akan membuka CategoryActivity di M5
        Snackbar.make(binding.root, "Membuka kategori ${category.name}", Snackbar.LENGTH_SHORT).show()
    }
    
    private fun setupPackages() {
        val packages = repo.getPackages()
        packageAdapter = PackageAdapter(
            packages = packages,
            onItemClick = { pkg -> 
                openDetail(pkg.placeId)
            },
            onContactClick = { openWhatsApp() },
            onFavoriteClick = { pkg ->
                val place = repo.getById(pkg.placeId)
                if (place != null) {
                    toggleFavorite(place)
                }
            }
        )
        binding.rvPackages.apply {
            layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
            adapter = packageAdapter
        }
        
        binding.btnViewAllPackages.setOnClickListener {
            Snackbar.make(binding.root, "Lihat semua paket wisata", Snackbar.LENGTH_SHORT).show()
        }
    }
    
    private fun setupPopular() {
        // Ambil data yang berstatus popular
        val allPlaces = repo.getAll().filter { it.isPopular }
        
        popularAdapter = PlaceCardAdapter(
            places = allPlaces,
            onItemClick = { place -> openDetail(place.id) },
            onContactClick = { openWhatsApp() },
            onFavoriteClick = { place -> toggleFavorite(place) }
        )
        binding.rvPopular.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = popularAdapter
        }
        
        // Setup filter chips
        binding.cgFilters.setOnCheckedStateChangeListener { _, checkedIds ->
            if (checkedIds.isEmpty()) return@setOnCheckedStateChangeListener
            
            val checkedId = checkedIds.first()
            val filteredList = when (checkedId) {
                R.id.chipDest -> allPlaces.filter { it.category == PlaceCategory.DESTINASI }
                R.id.chipCulinary -> allPlaces.filter { it.category == PlaceCategory.KULINER }
                else -> allPlaces
            }
            popularAdapter.updateData(filteredList)
        }
    }
    
    private fun setupCulture() {
        binding.cardCulture.setOnClickListener {
            // Akan membuka CultureActivity di M9
            Snackbar.make(binding.root, "Membuka Kamus Budaya", Snackbar.LENGTH_SHORT).show()
        }
    }
    
    private fun openDetail(placeId: String) {
        // Akan membuka PlaceDetailActivity di M5
        Snackbar.make(binding.root, "Membuka detail tempat: $placeId", Snackbar.LENGTH_SHORT).show()
    }
    
    private fun openWhatsApp() {
        val intent = Intent(Intent.ACTION_VIEW).apply {
            data = Uri.parse("https://wa.me/${DummyData.adminWhatsApp}")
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