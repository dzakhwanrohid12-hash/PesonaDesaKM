package com.example.pesonadesakm.profile

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.pesonadesakm.data.AppDatabase
import com.example.pesonadesakm.data.dao.FavoriteDao
import com.example.pesonadesakm.databinding.ActivitySavedPlacesBinding
import com.example.pesonadesakm.detail.PlaceDetailActivity
import com.example.pesonadesakm.util.applyStatusBarPadding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class SavedPlacesActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySavedPlacesBinding
    private lateinit var favoriteDao: FavoriteDao

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySavedPlacesBinding.inflate(layoutInflater)
        setContentView(binding.root)

        favoriteDao = AppDatabase.getDatabase(this).favoriteDao()

        setSupportActionBar(binding.toolbar)
        binding.toolbar.applyStatusBarPadding()
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }

        loadFavorites()
    }

    override fun onResume() {
        super.onResume()
        loadFavorites()
    }

    private fun loadFavorites() {
        lifecycleScope.launch(Dispatchers.IO) {
            val favs = favoriteDao.getAllFavorites()
            withContext(Dispatchers.Main) {
                if (favs.isEmpty()) {
                    binding.emptyState.visibility = View.VISIBLE
                    binding.lvSaved.visibility = View.GONE
                } else {
                    binding.emptyState.visibility = View.GONE
                    binding.lvSaved.visibility = View.VISIBLE

                    val adapter = SavedPlaceAdapter(this@SavedPlacesActivity, favs)
                    binding.lvSaved.adapter = adapter

                    binding.lvSaved.setOnItemClickListener { _, _, position, _ ->
                        val favorite = favs[position]
                        val placeId = if (favorite.type == com.example.pesonadesakm.data.entity.FavoriteEntity.TYPE_PAKET) {
                            favorite.refPlaceId
                        } else {
                            favorite.id
                        }
                        if (placeId == null) {
                            Toast.makeText(this@SavedPlacesActivity, "Tempat terkait tidak ditemukan", Toast.LENGTH_SHORT).show()
                            return@setOnItemClickListener
                        }
                        val intent = Intent(this@SavedPlacesActivity, PlaceDetailActivity::class.java).apply {
                            putExtra(PlaceDetailActivity.EXTRA_PLACE_ID, placeId)
                        }
                        startActivity(intent)
                    }
                }
            }
        }
    }
}