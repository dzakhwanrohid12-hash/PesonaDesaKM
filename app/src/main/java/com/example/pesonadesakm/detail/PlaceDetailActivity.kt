package com.example.pesonadesakm.detail

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.example.pesonadesakm.R
import com.example.pesonadesakm.data.local.LocalPlaceRepository
import com.example.pesonadesakm.data.local.room.AppDatabase
import com.example.pesonadesakm.data.local.room.FavoriteDao
import com.example.pesonadesakm.data.local.room.FavoriteEntity
import com.example.pesonadesakm.data.model.Place
import com.example.pesonadesakm.databinding.ActivityPlaceDetailBinding
import com.example.pesonadesakm.util.Prefs
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.tabs.TabLayoutMediator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.NumberFormat
import java.util.Locale

class PlaceDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPlaceDetailBinding
    private val repo = LocalPlaceRepository()
    private var currentPlace: Place? = null
    
    private lateinit var db: AppDatabase
    private lateinit var favoriteDao: FavoriteDao
    private var isFavorite = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPlaceDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = AppDatabase.getDatabase(this)
        favoriteDao = db.favoriteDao()

        val placeId = intent.getStringExtra(EXTRA_PLACE_ID)

        if (placeId == null) {
            Toast.makeText(this, "ID Tempat tidak valid", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        currentPlace = repo.getById(placeId)
        if (currentPlace == null) {
            Toast.makeText(this, "Tempat tidak ditemukan", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        setupToolbar()
        populateData()
        setupTabs(placeId)
        setupActions()
    }

    override fun onResume() {
        super.onResume()
        currentPlace?.let { place ->
            lifecycleScope.launch(Dispatchers.IO) {
                val isFav = favoriteDao.isFavorite(place.id)
                withContext(Dispatchers.Main) {
                    isFavorite = isFav
                    invalidateOptionsMenu() // Refresh menu icon
                }
            }
        }
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "" // Judul kosong, transparan di awal
        
        binding.toolbar.setNavigationOnClickListener {
            finish()
        }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.detail_menu, menu)
        return true
    }

    override fun onPrepareOptionsMenu(menu: Menu): Boolean {
        val favItem = menu.findItem(R.id.action_favorite)
        if (isFavorite) {
            favItem.setIcon(R.drawable.ic_favorite)
            favItem.icon?.setTint(ContextCompat.getColor(this, R.color.primary))
        } else {
            favItem.setIcon(R.drawable.ic_favorite_border)
            favItem.icon?.setTint(ContextCompat.getColor(this, R.color.white))
        }
        return super.onPrepareOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_share -> {
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, "Lihat ${currentPlace?.name} di Aplikasi Pesona Koto Mesjid!")
                }
                startActivity(Intent.createChooser(shareIntent, "Bagikan via"))
                true
            }
            R.id.action_favorite -> {
                toggleFavorite()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun toggleFavorite() {
        val place = currentPlace ?: return
        
        lifecycleScope.launch(Dispatchers.IO) {
            if (isFavorite) {
                favoriteDao.deleteFavorite(place.id)
                isFavorite = false
                withContext(Dispatchers.Main) {
                    Snackbar.make(binding.root, "Dihapus dari favorit", Snackbar.LENGTH_SHORT)
                        .setAction("BATAL") {
                            toggleFavorite()
                        }
                        .show()
                    invalidateOptionsMenu()
                }
            } else {
                val favEntity = FavoriteEntity(
                    id = place.id,
                    name = place.name,
                    categoryName = place.category.name,
                    address = place.address,
                    rating = place.rating,
                    imageUrl = place.imageUrl
                )
                favoriteDao.insertFavorite(favEntity)
                isFavorite = true
                withContext(Dispatchers.Main) {
                    Snackbar.make(binding.root, "Ditambahkan ke favorit", Snackbar.LENGTH_SHORT)
                        .setAction("BATAL") {
                            toggleFavorite()
                        }
                        .show()
                    invalidateOptionsMenu()
                }
            }
        }
    }

    private fun populateData() {
        val place = currentPlace ?: return

        Glide.with(this)
            .load(place.imageUrl)
            .transform(CenterCrop())
            .into(binding.ivCover)

        binding.chipCategory.text = place.category.name.replace("_", " ")
        binding.tvTitle.text = place.name
        binding.tvLocation.text = place.address
        binding.tvRating.text = "${place.rating} (${place.reviewCount})"

        if (place.priceFrom != null) {
            val formatter = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
            val priceStr = formatter.format(place.priceFrom).replace("Rp", "Rp ").substringBefore(",")
            binding.tvPrice.text = "$priceStr${place.priceUnit ?: ""}"
        } else {
            binding.tvPrice.text = "Gratis"
        }
    }

    private fun setupTabs(placeId: String) {
        val adapter = DetailTabsAdapter(this, placeId)
        binding.viewPager.adapter = adapter

        TabLayoutMediator(binding.tabLayout, binding.viewPager) { tab, position ->
            tab.text = when (position) {
                0 -> "Info"
                1 -> "Fasilitas"
                2 -> "Ulasan"
                else -> ""
            }
        }.attach()

        // Tambah badge untuk tab ulasan
        val reviews = repo.getReviews(placeId)
        if (reviews.isNotEmpty()) {
            val badge = binding.tabLayout.getTabAt(2)?.orCreateBadge
            badge?.number = reviews.size
            badge?.backgroundColor = ContextCompat.getColor(this, R.color.error)
            badge?.badgeTextColor = ContextCompat.getColor(this, R.color.white)
        }
    }

    private fun setupActions() {
        binding.btnContact.setOnClickListener {
            val adminWa = currentPlace?.adminWhatsApp ?: return@setOnClickListener
            val intent = Intent(Intent.ACTION_VIEW).apply {
                data = Uri.parse("https://wa.me/$adminWa")
            }
            try {
                startActivity(intent)
            } catch (e: ActivityNotFoundException) {
                Toast.makeText(this, "Aplikasi WhatsApp tidak ditemukan", Toast.LENGTH_SHORT).show()
            }
        }

        binding.btnRoute.setOnClickListener {
            val place = currentPlace ?: return@setOnClickListener
            // Implicit Intent Geo / Maps
            val geoUri = Uri.parse("geo:${place.latitude},${place.longitude}?q=${Uri.encode(place.name)}")
            val mapIntent = Intent(Intent.ACTION_VIEW, geoUri)
            mapIntent.setPackage("com.google.android.apps.maps")
            
            try {
                startActivity(mapIntent)
            } catch (e: ActivityNotFoundException) {
                // Fallback ke browser jika tidak ada app maps
                val webIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/maps/search/?api=1&query=${place.latitude},${place.longitude}"))
                startActivity(webIntent)
            }
        }
    }

    companion object {
        const val EXTRA_PLACE_ID = "extra_place_id"
    }
}