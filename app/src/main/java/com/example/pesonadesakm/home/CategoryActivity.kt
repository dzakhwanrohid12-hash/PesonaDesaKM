package com.example.pesonadesakm.home

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.pesonadesakm.data.AppDatabase
import com.example.pesonadesakm.data.dao.FavoriteDao
import com.example.pesonadesakm.data.entity.FavoriteEntity
import com.example.pesonadesakm.data.local.DummyData
import com.example.pesonadesakm.data.model.Place
import com.example.pesonadesakm.data.model.PlaceCategory
import com.example.pesonadesakm.data.remote.RemotePlaceRepository
import com.example.pesonadesakm.databinding.ActivityCategoryBinding
import com.example.pesonadesakm.detail.PlaceDetailActivity
import com.example.pesonadesakm.util.applyStatusBarPadding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class CategoryActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCategoryBinding
    // Satu sumber data: sama dengan Home/Maps (cache dibagi lewat SharedPlaceData).
    private val repo = RemotePlaceRepository()
    private lateinit var adapter: PlaceCardAdapter
    private lateinit var favoriteDao: FavoriteDao
    private var items: List<Place> = emptyList()
    private var query: String? = null
    private var categoryName: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCategoryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        favoriteDao = AppDatabase.getDatabase(this).favoriteDao()

        categoryName = intent.getStringExtra(EXTRA_CATEGORY)
        query = intent.getStringExtra(EXTRA_QUERY)

        setSupportActionBar(binding.toolbar)
        binding.toolbar.applyStatusBarPadding()
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }

        items = loadItems()

        adapter = PlaceCardAdapter(
            places = items,
            onItemClick = { place ->
                val intent = Intent(this, PlaceDetailActivity::class.java).apply {
                    putExtra(PlaceDetailActivity.EXTRA_PLACE_ID, place.id)
                }
                startActivity(intent)
            },
            onContactClick = {
                openWhatsApp()
            },
            onFavoriteClick = { place -> toggleFavorite(place) }
        )

        binding.rvCategory.layoutManager = LinearLayoutManager(this)
        binding.rvCategory.adapter = adapter

        updateEmptyState(items.isEmpty())
        refreshFavorites()

        binding.cgFilters.setOnCheckedStateChangeListener { _, checkedIds ->
            if (checkedIds.isEmpty()) return@setOnCheckedStateChangeListener

            val filteredItems = if (checkedIds.first() == binding.chipPopuler.id) {
                items.filter { it.isPopular }
            } else {
                items
            }
            adapter.updateData(filteredItems)
            updateEmptyState(filteredItems.isEmpty())
        }

        // Ambil data terbaru dari Supabase agar konsisten dengan Home/Maps.
        lifecycleScope.launch {
            try {
                repo.getPlacesFromApi()
            } catch (e: Exception) {
                Toast.makeText(this@CategoryActivity, "Gagal memuat data dari server.", Toast.LENGTH_SHORT).show()
            }
            items = loadItems()
            adapter.updateData(items)
            updateEmptyState(items.isEmpty())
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
                adapter.favoriteIds = favs
                adapter.notifyDataSetChanged()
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
            refreshFavorites()
        }
    }

    private fun loadItems(): List<Place> {
        val q = query
        return if (q != null) {
            supportActionBar?.title = "Pencarian: \"$q\""
            repo.search(q)
        } else {
            val catEnum = PlaceCategory.valueOf(categoryName ?: PlaceCategory.DESTINASI.name)
            supportActionBar?.title = catEnum.name.replace("_", " ")
            repo.getByCategory(catEnum)
        }
    }

    private fun updateEmptyState(isEmpty: Boolean) {
        if (isEmpty) {
            binding.rvCategory.visibility = View.GONE
            binding.emptyState.visibility = View.VISIBLE
        } else {
            binding.rvCategory.visibility = View.VISIBLE
            binding.emptyState.visibility = View.GONE
        }
    }

    private fun openWhatsApp() {
        val intent = Intent(Intent.ACTION_VIEW).apply {
            data = Uri.parse("https://wa.me/${DummyData.adminWhatsApp}")
        }
        try {
            startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, "Aplikasi WhatsApp tidak ditemukan", Toast.LENGTH_SHORT).show()
        }
    }

    companion object {
        const val EXTRA_CATEGORY = "extra_category"
        const val EXTRA_QUERY = "extra_query"
    }
}
