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
import com.example.pesonadesakm.data.AppDatabase
import com.example.pesonadesakm.data.dao.FavoriteDao
import com.example.pesonadesakm.data.entity.FavoriteEntity
import com.example.pesonadesakm.data.model.Place
import com.example.pesonadesakm.data.remote.RemotePlaceRepository
import com.example.pesonadesakm.databinding.ActivityPlaceDetailBinding
import com.example.pesonadesakm.util.Prefs
import com.example.pesonadesakm.util.applyStatusBarPadding
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.tabs.TabLayoutMediator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.NumberFormat
import java.util.Locale

class PlaceDetailActivity : AppCompatActivity(), ReviewTabFragment.DetailTabsHost {

    private lateinit var binding: ActivityPlaceDetailBinding
    // Satu sumber data: sama dengan Home/Maps/Kategori (cache dibagi lewat SharedPlaceData).
    private val repo = RemotePlaceRepository()
    private var currentPlace: Place? = null
    // Diisi kalau layar ini dibuka dari kartu Paket Wisata (lihat HomeFragment.openDetail()) --
    // supaya judul toolbar menampilkan nama paket, bukan nama tempat tujuannya, sementara
    // isi info/fasilitas/ulasan tetap milik tempat tujuan (karena belum ada tabel Paket di Supabase).
    private var packageTitle: String? = null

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
        packageTitle = intent.getStringExtra(EXTRA_PACKAGE_TITLE)

        if (placeId == null) {
            Toast.makeText(this, "ID Tempat tidak valid", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        // Cache yang sudah ada (misal diisi Home) dipakai dulu agar layar tidak kosong;
        // jika belum ada/tidak ketemu, ambil ulang dari Supabase.
        val cached = repo.getById(placeId)
        if (cached != null) {
            currentPlace = cached
            setupToolbar()
            populateData()
            setupTabs(placeId)
            setupActions()
        } else {
            lifecycleScope.launch {
                try {
                    repo.getPlacesFromApi()
                } catch (e: Exception) {
                    Toast.makeText(this@PlaceDetailActivity, "Gagal memuat data dari server.", Toast.LENGTH_SHORT).show()
                }
                currentPlace = repo.getById(placeId)
                if (currentPlace == null) {
                    Toast.makeText(this@PlaceDetailActivity, "Tempat tidak ditemukan", Toast.LENGTH_SHORT).show()
                    finish()
                    return@launch
                }
                setupToolbar()
                populateData()
                setupTabs(placeId)
                setupActions()
            }
        }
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
        binding.toolbar.applyStatusBarPadding()
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        // Biasanya kosong (transparan); kalau dibuka dari kartu Paket Wisata, tampilkan nama paketnya.
        supportActionBar?.title = packageTitle ?: ""
        
        binding.toolbar.setNavigationOnClickListener {
            finish()
        }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.detail_menu, menu)
        menu.findItem(R.id.action_share)?.icon?.setTint(ContextCompat.getColor(this, R.color.black))
        return true
    }

    override fun onPrepareOptionsMenu(menu: Menu): Boolean {
        val favItem = menu.findItem(R.id.action_favorite)
        if (isFavorite) {
            favItem.setIcon(R.drawable.ic_favorite)
            favItem.icon?.setTint(ContextCompat.getColor(this, R.color.primary))
        } else {
            favItem.setIcon(R.drawable.ic_favorite_border)
            favItem.icon?.setTint(ContextCompat.getColor(this, R.color.black))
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
            .placeholder(R.drawable.ic_photo_placeholder)
            .error(R.drawable.ic_photo_placeholder)
            .into(binding.ivCover)

        binding.chipCategory.text = place.category.name.replace("_", " ")
        binding.tvTitle.text = place.name
        binding.tvLocation.text = place.address
        binding.tvRating.text = if (place.reviewCount > 0) {
            "${place.rating} (${place.reviewCount})"
        } else {
            "Belum ada ulasan"
        }

        if (place.priceFrom != null) {
            val formatter = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
            val priceStr = formatter.format(place.priceFrom).replace("Rp", "Rp ").substringBefore(",")
            binding.tvPrice.text = "$priceStr${place.priceUnit ?: ""}"
        } else {
            binding.tvPrice.text = "Hubungi pengelola"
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

        // Badge jumlah ulasan diisi oleh ReviewTabFragment lewat onUlasanCountChanged()
        // setelah GET ke Supabase selesai (jumlah ulasan hanya dari data asli).

        // FAB tambah ulasan hanya relevan di tab Ulasan (index 2).
        binding.viewPager.registerOnPageChangeCallback(object : androidx.viewpager2.widget.ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                binding.fabAddUlasan.visibility = if (position == 2) android.view.View.VISIBLE else android.view.View.GONE
            }
        })
        binding.fabAddUlasan.setOnClickListener {
            val intent = Intent(this, UlasanFormActivity::class.java).apply {
                putExtra(UlasanFormActivity.EXTRA_PLACE_ID, placeId)
            }
            startActivity(intent)
        }

        // Ambil jumlah ulasan langsung di sini, tidak menunggu tab Ulasan dibuka
        // (ViewPager2 baru membuat fragment tab ke-2 saat tab itu digeser ke).
        fetchUlasanCount(placeId)
    }

    private fun fetchUlasanCount(placeId: String) {
        lifecycleScope.launch {
            try {
                val ulasan = com.example.pesonadesakm.data.api.RetrofitClient.ulasanService.getUlasan(
                    com.example.pesonadesakm.data.api.RetrofitClient.API_KEY, "eq.$placeId"
                )
                onUlasanCountChanged(ulasan.size)
            } catch (e: Exception) {
                // Biarkan ReviewTabFragment yang mencoba lagi saat tab dibuka.
            }
        }
    }

    override fun onUlasanCountChanged(count: Int) {
        // Kartu ringkasan (tvRating) ikut disesuaikan di sini karena jumlah ulasan
        // asli hanya diketahui setelah ReviewTabFragment selesai GET ke Supabase
        // (place.reviewCount selalu 0, belum ada kolom agregat di tabel pesona.places).
        binding.tvRating.text = if (count > 0) "$count ulasan" else "Belum ada ulasan"

        val tab = binding.tabLayout.getTabAt(2) ?: return
        if (count > 0) {
            val badge = tab.orCreateBadge
            badge.number = count
            badge.backgroundColor = ContextCompat.getColor(this, R.color.error)
            badge.badgeTextColor = ContextCompat.getColor(this, R.color.white)
        } else {
            tab.removeBadge()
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
            if (place.latitude == 0.0 && place.longitude == 0.0) {
                Toast.makeText(this, "Koordinat tempat ini belum diverifikasi", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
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
        const val EXTRA_PACKAGE_TITLE = "extra_package_title"
    }
}