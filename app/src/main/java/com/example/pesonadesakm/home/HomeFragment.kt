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
import com.example.pesonadesakm.data.AppDatabase
import com.example.pesonadesakm.data.dao.FavoriteDao
import com.example.pesonadesakm.data.entity.FavoriteEntity
import com.example.pesonadesakm.data.model.Place
import com.example.pesonadesakm.data.model.PlaceCategory
import com.example.pesonadesakm.data.model.TourPackage
import com.example.pesonadesakm.databinding.FragmentHomeBinding
import com.example.pesonadesakm.culture.CultureActivity
import com.example.pesonadesakm.detail.PlaceDetailActivity
import com.example.pesonadesakm.intro.IntroActivity
import com.example.pesonadesakm.util.Prefs
import com.example.pesonadesakm.util.applyStatusBarPadding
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
                setupPackages()
                setupPopular()
                setupCategories()
                setupCulture()
                refreshFavorites()
            } catch (e: Exception) {
                Snackbar.make(binding.root, "Gagal memuat data dari server.",
                    Snackbar.LENGTH_LONG).show()
                setupPackages()
                setupPopular()
                setupCategories()
                setupCulture()
                refreshFavorites()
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
                    FavoriteEntity(
                        id = place.id,
                        name = place.name,
                        categoryName = place.category.name,
                        address = place.address,
                        rating = place.rating,
                        imageUrl = place.imageUrl,
                        type = FavoriteEntity.TYPE_PLACE
                    )
                )
            }
            refreshFavorites() // Update UI immediately after DB update
        }
    }

    private fun toggleFavoritePackage(pkg: TourPackage) {
        val favId = "paket_${pkg.id}"
        lifecycleScope.launch(Dispatchers.IO) {
            val isFav = favoriteDao.isFavorite(favId)
            if (isFav) {
                favoriteDao.deleteFavorite(favId)
            } else {
                favoriteDao.insertFavorite(
                    FavoriteEntity(
                        id = favId,
                        name = pkg.title,
                        categoryName = "Paket Wisata",
                        address = pkg.subtitle,
                        rating = pkg.rating,
                        imageUrl = pkg.imageUrl,
                        type = FavoriteEntity.TYPE_PAKET,
                        refPlaceId = pkg.placeId
                    )
                )
            }
            refreshFavorites()
        }
    }

    
    private fun setupToolbar() {
        val activity = requireActivity() as AppCompatActivity
        activity.setSupportActionBar(binding.toolbar)
        activity.supportActionBar?.title = "" // Toolbar transparan tanpa judul, cuma ikon menu
        binding.toolbar.applyStatusBarPadding()

        activity.addMenuProvider(object : MenuProvider {
            override fun onCreateMenu(menu: Menu, menuInflater: MenuInflater) {
                menuInflater.inflate(R.menu.home_menu, menu)
            }

            override fun onMenuItemSelected(menuItem: MenuItem): Boolean {
                return when (menuItem.itemId) {
                    R.id.action_info -> {
                        startActivity(IntroActivity.newIntent(requireContext(), openedFromHome = true))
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
        
        binding.etHomeSearch.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH) {
                val query = binding.etHomeSearch.text?.toString().orEmpty()
                if (query.isNotBlank()) {
                    val intent = Intent(requireContext(), CategoryActivity::class.java).apply {
                        putExtra(CategoryActivity.EXTRA_QUERY, query)
                    }
                    startActivity(intent)
                }
                true
            } else {
                false
            }
        }
    }
    
    private fun setupCategories() {
        binding.catDestinasi.setOnClickListener { openCategory(PlaceCategory.DESTINASI) }
        binding.catKuliner.setOnClickListener { openCategory(PlaceCategory.KULINER) }
        binding.catHomestay.setOnClickListener { openCategory(PlaceCategory.HOMESTAY) }
        binding.catOlehOleh.setOnClickListener { openCategory(PlaceCategory.OLEH_OLEH) }
    }
    
    private fun openCategory(category: PlaceCategory) {
        val intent = Intent(requireContext(), CategoryActivity::class.java).apply {
            putExtra(CategoryActivity.EXTRA_CATEGORY, category.name)
        }
        startActivity(intent)
    }
    
    private fun setupPackages() {
        val packages = repo.getPackages()
        packageAdapter = PackageAdapter(
            packages = packages,
            onItemClick = { pkg ->
                openDetail(pkg.placeId, pkg.title)
            },
            onContactClick = { openWhatsApp() },
            onFavoriteClick = { pkg -> toggleFavoritePackage(pkg) }
        )
        binding.rvPackages.apply {
            layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
            adapter = packageAdapter
        }

        binding.btnViewAllPackages.setOnClickListener {
            binding.homeScrollView.smoothScrollTo(0, binding.tvSectionPopular.top)
        }
    }
    
    private fun setupPopular() {
        // "Destinasi & Kuliner Populer": semua tempat kategori Destinasi/Kuliner
        // (bukan flag "isPopular" buatan yang bisa kosong karena data Supabase belum punya kolom itu).
        val allPlaces = repo.getAll().filter { it.category == PlaceCategory.DESTINASI || it.category == PlaceCategory.KULINER }

        popularAdapter = PlaceCardAdapter(
            places = allPlaces,
            onItemClick = { place -> openDetail(place.id) },
            onContactClick = { openWhatsApp() },
            onFavoriteClick = { place -> toggleFavorite(place) },
            horizontal = true
        )
        binding.rvPopular.apply {
            layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
            adapter = popularAdapter
        }
        updatePopularEmptyState(allPlaces.isEmpty())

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
            binding.rvPopular.scrollToPosition(0)
            updatePopularEmptyState(filteredList.isEmpty())
        }
    }

    private fun updatePopularEmptyState(isEmpty: Boolean) {
        binding.rvPopular.visibility = if (isEmpty) View.GONE else View.VISIBLE
        binding.tvPopularEmpty.visibility = if (isEmpty) View.VISIBLE else View.GONE
    }
    
    private fun setupCulture() {
        binding.cardCulture.setOnClickListener {
            startActivity(Intent(requireContext(), CultureActivity::class.java))
        }
    }

    private fun openDetail(placeId: String, packageTitle: String? = null) {
        val intent = Intent(requireContext(), PlaceDetailActivity::class.java).apply {
            putExtra(PlaceDetailActivity.EXTRA_PLACE_ID, placeId)
            if (packageTitle != null) {
                putExtra(PlaceDetailActivity.EXTRA_PACKAGE_TITLE, packageTitle)
            }
        }
        startActivity(intent)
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