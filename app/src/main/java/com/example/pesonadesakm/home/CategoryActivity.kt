package com.example.pesonadesakm.home

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.pesonadesakm.data.local.DummyData
import com.example.pesonadesakm.data.local.LocalPlaceRepository
import com.example.pesonadesakm.data.model.PlaceCategory
import com.example.pesonadesakm.databinding.ActivityCategoryBinding
import com.example.pesonadesakm.detail.PlaceDetailActivity

class CategoryActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCategoryBinding
    private val repo = LocalPlaceRepository()
    private lateinit var adapter: PlaceCardAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCategoryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val categoryName = intent.getStringExtra(EXTRA_CATEGORY)
        val query = intent.getStringExtra(EXTRA_QUERY)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }

        var items = if (query != null) {
            supportActionBar?.title = "Pencarian: \"$query\""
            repo.search(query)
        } else {
            val catEnum = PlaceCategory.valueOf(categoryName ?: PlaceCategory.DESTINASI.name)
            supportActionBar?.title = catEnum.name.replace("_", " ")
            repo.getByCategory(catEnum)
        }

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
            onFavoriteClick = { place ->
                // M5 / Home M10 Favorite click dari category
                // Untuk sementara munculkan Toast
                Toast.makeText(this, "Gunakan ikon hati di Halaman Detail untuk Favorit", Toast.LENGTH_SHORT).show()
            }
        )

        binding.rvCategory.layoutManager = LinearLayoutManager(this)
        binding.rvCategory.adapter = adapter

        updateEmptyState(items.isEmpty())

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