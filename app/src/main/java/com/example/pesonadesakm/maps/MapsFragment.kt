package com.example.pesonadesakm.maps

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.example.pesonadesakm.R
import com.example.pesonadesakm.data.model.Place
import com.example.pesonadesakm.data.model.PlaceCategory
import com.example.pesonadesakm.databinding.FragmentMapsBinding
import com.example.pesonadesakm.detail.PlaceDetailActivity
import com.example.pesonadesakm.util.MapIcons
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MapStyleOptions
import com.google.android.gms.maps.model.Marker
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import com.example.pesonadesakm.data.remote.RemotePlaceRepository
import com.google.android.gms.maps.model.MarkerOptions
import com.google.android.material.snackbar.Snackbar

class MapsFragment : Fragment(), OnMapReadyCallback {

    private var _binding: FragmentMapsBinding? = null
    private val binding get() = _binding!!

    // Menggunakan Remote Repository untuk mengambil data API Supabase
    private val repo = RemotePlaceRepository()
    private var googleMap: GoogleMap? = null
    private val markers = mutableMapOf<Marker, Place>()
    private var selectedMarker: Marker? = null
    private var fusedLocationClient: FusedLocationProviderClient? = null
    private var lastLocation: Location? = null

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            enableMyLocation()
        } else {
            Snackbar.make(binding.root, "Izin lokasi ditolak, jarak tidak bisa ditampilkan.", Snackbar.LENGTH_LONG).show()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMapsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireActivity())

        val mapFragment = childFragmentManager.findFragmentById(R.id.map) as SupportMapFragment
        mapFragment.getMapAsync(this)

        setupControls()
        setupFilters()
    }

    override fun onMapReady(map: GoogleMap) {
        googleMap = map
        
        // Coba pasang style kustom hijau-biru pucat sesuai design.md
        try {
            map.setMapStyle(MapStyleOptions.loadRawResourceStyle(requireContext(), R.raw.map_style))
        } catch (e: Exception) {
            e.printStackTrace()
        }

        map.uiSettings.apply {
            isZoomControlsEnabled = false
            isMyLocationButtonEnabled = false
            isMapToolbarEnabled = false
            isCompassEnabled = false
        }

        map.setOnMapClickListener {
            hideCard()
            resetSelectedMarker()
        }

        map.setOnMarkerClickListener { marker ->
            resetSelectedMarker()
            selectedMarker = marker
            
            val place = markers[marker]
            if (place != null) {
                // Set marker ke icon yang lebih besar
                marker.setIcon(MapIcons.getMarkerIcon(requireContext(), place.category, isSelected = true))
                showCard(place)
            }
            true // True berarti kita consume eventnya, camera tidak otomatis move ke tengah. (Atau false jika ingin move)
        }

        // Jalankan pengambilan API dengan coroutine
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                binding.progressBar.visibility = View.VISIBLE
                repo.getPlacesFromApi()
                loadMarkers(null)
            } catch (e: Exception) {
                Snackbar.make(binding.root, "Gagal memuat data dari server.", Snackbar.LENGTH_LONG).show()
                // Jika error, panggil dari lokal (cadangan) agar tidak blank
                loadMarkers(null)
            } finally {
                binding.progressBar.visibility = View.GONE
            }
        }
    }

    private fun loadMarkers(filterCategory: PlaceCategory?) {
        val map = googleMap ?: return
        map.clear()
        markers.clear()
        resetSelectedMarker()

        val places = if (filterCategory == null) repo.getAll() else repo.getByCategory(filterCategory)
        
        var boundsTotalLat = 0.0
        var boundsTotalLng = 0.0
        var count = 0

        places.forEach places@{ place ->
            // Lewati koordinat yang belum diverifikasi pemilik (sentinel 0.0, 0.0).
            if (place.latitude == 0.0 && place.longitude == 0.0) return@places
            val pos = LatLng(place.latitude, place.longitude)
            boundsTotalLat += place.latitude
            boundsTotalLng += place.longitude
            count++

            val markerOptions = MarkerOptions()
                .position(pos)
                .title(place.name)
                .icon(MapIcons.getMarkerIcon(requireContext(), place.category, isSelected = false))
                
            val marker = map.addMarker(markerOptions)
            if (marker != null) {
                markers[marker] = place
            }
        }

        // Arahkan kamera ke tengah-tengah semua tempat
        if (count > 0) {
            val center = LatLng(boundsTotalLat / count, boundsTotalLng / count)
            map.moveCamera(CameraUpdateFactory.newLatLngZoom(center, 13f))
        }
    }

    private fun resetSelectedMarker() {
        selectedMarker?.let { marker ->
            val place = markers[marker]
            if (place != null) {
                marker.setIcon(MapIcons.getMarkerIcon(requireContext(), place.category, isSelected = false))
            }
        }
        selectedMarker = null
    }

    private fun setupControls() {
        binding.fabZoomIn.setOnClickListener {
            googleMap?.animateCamera(CameraUpdateFactory.zoomIn())
        }
        binding.fabZoomOut.setOnClickListener {
            googleMap?.animateCamera(CameraUpdateFactory.zoomOut())
        }
        binding.fabLayers.setOnClickListener {
            val map = googleMap ?: return@setOnClickListener
            map.mapType = if (map.mapType == GoogleMap.MAP_TYPE_NORMAL) GoogleMap.MAP_TYPE_HYBRID else GoogleMap.MAP_TYPE_NORMAL
        }
        binding.fabMyLocation.setOnClickListener {
            checkLocationPermission()
        }
    }

    private fun checkLocationPermission() {
        when {
            ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED -> {
                enableMyLocation()
            }
            shouldShowRequestPermissionRationale(Manifest.permission.ACCESS_FINE_LOCATION) -> {
                Snackbar.make(binding.root, "Izin lokasi diperlukan untuk fitur ini", Snackbar.LENGTH_INDEFINITE)
                    .setAction("IZINKAN") {
                        requestPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
                    }.show()
            }
            else -> {
                requestPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
            }
        }
    }

    @SuppressWarnings("MissingPermission")
    private fun enableMyLocation() {
        val map = googleMap ?: return
        map.isMyLocationEnabled = true
        fusedLocationClient?.lastLocation?.addOnSuccessListener { location: Location? ->
            if (location != null) {
                lastLocation = location
                map.animateCamera(CameraUpdateFactory.newLatLngZoom(LatLng(location.latitude, location.longitude), 15f))
            } else {
                Toast.makeText(requireContext(), "Gagal mendapatkan lokasi saat ini", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setupFilters() {
        binding.cgMapFilters.setOnCheckedStateChangeListener { _, checkedIds ->
            if (checkedIds.isEmpty()) return@setOnCheckedStateChangeListener
            
            val cat = when (checkedIds.first()) {
                R.id.chipWisata -> PlaceCategory.DESTINASI
                R.id.chipPatin -> PlaceCategory.KULINER
                R.id.chipHomestay -> PlaceCategory.HOMESTAY
                else -> null
            }
            loadMarkers(cat)
            hideCard()
        }
    }

    private fun showCard(place: Place) {
        binding.cardMapInfo.visibility = View.VISIBLE
        binding.tvCardTitle.text = place.name
        
        // Kalkulasi jarak
        val myLoc = lastLocation
        val distanceStr = if (myLoc != null) {
            val placeLoc = Location("").apply {
                latitude = place.latitude
                longitude = place.longitude
            }
            val distanceMeters = myLoc.distanceTo(placeLoc)
            if (distanceMeters < 1000) {
                "${distanceMeters.toInt()} m dari Anda"
            } else {
                "%.1f km dari Anda".format(distanceMeters / 1000f)
            }
        } else {
            place.address
        }

        binding.tvCardSubtitle.text = "${place.category.name.replace("_", " ")} • $distanceStr"
        binding.tvCardRating.text = if (place.reviewCount > 0) {
            "${place.rating} (${place.reviewCount})"
        } else {
            "Belum ada ulasan"
        }
        binding.tvCardOpen.text = if (place.openInfo.contains("tutup", ignoreCase = true)) "Tutup" else "Buka hari ini"

        binding.tvCardBadge.visibility = if (place.isPopular) View.VISIBLE else View.GONE

        binding.btnCardDetail.setOnClickListener {
            val intent = Intent(requireContext(), PlaceDetailActivity::class.java).apply {
                putExtra(PlaceDetailActivity.EXTRA_PLACE_ID, place.id)
            }
            startActivity(intent)
        }

        binding.btnCardRoute.setOnClickListener {
            val geoUri = Uri.parse("geo:${place.latitude},${place.longitude}?q=${Uri.encode(place.name)}")
            val mapIntent = Intent(Intent.ACTION_VIEW, geoUri)
            mapIntent.setPackage("com.google.android.apps.maps")
            try {
                startActivity(mapIntent)
            } catch (e: ActivityNotFoundException) {
                val webIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/maps/search/?api=1&query=${place.latitude},${place.longitude}"))
                startActivity(webIntent)
            }
        }
    }

    private fun hideCard() {
        binding.cardMapInfo.visibility = View.GONE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        googleMap?.clear()
        googleMap = null
        _binding = null
    }
}