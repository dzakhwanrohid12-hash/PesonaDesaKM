package com.example.pesonadesakm.profile

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.pesonadesakm.data.local.room.AppDatabase
import com.example.pesonadesakm.data.local.room.FavoriteDao
import com.example.pesonadesakm.databinding.ActivitySavedPlacesBinding
import com.example.pesonadesakm.detail.PlaceDetailActivity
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
                        val place = favs[position]
                        val intent = Intent(this@SavedPlacesActivity, PlaceDetailActivity::class.java).apply {
                            putExtra(PlaceDetailActivity.EXTRA_PLACE_ID, place.id)
                        }
                        startActivity(intent)
                    }
                }
            }
        }
    }
}