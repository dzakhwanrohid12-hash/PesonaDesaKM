package com.example.pesonadesakm.data.local

import com.example.pesonadesakm.data.model.Photo
import com.example.pesonadesakm.data.model.Place
import com.example.pesonadesakm.data.model.PlaceCategory
import com.example.pesonadesakm.data.model.Review
import com.example.pesonadesakm.data.model.TourPackage

object DummyData {
    val adminWhatsApp = "6281234567890"

    val places = listOf(
        Place(
            "p1", "Ekowisata Tepian Mahligai", PlaceCategory.DESTINASI,
            "Gazebo terapung, sampan danau, hutan pinus asri", "Menawarkan keindahan alam danau dengan gazebo...",
            25000L, "/orang", 4.9, 120, "Dusun II Koto Mesjid, Kampar", 0.3, 100.8, // TODO verifikasi koordinat
            "https://picsum.photos/seed/mahligai/800/600", listOf("Populer"), listOf("Gazebo", "Toilet"),
            "Buka hari ini 08:00 - 18:00", adminWhatsApp, true
        ),
        Place(
            "p2", "Jelajah Puncak Kompe", PlaceCategory.DESTINASI,
            "Panorama gugusan pulau mini Raja Ampat-nya Riau", "Puncak Kompe menyajikan pemandangan indah...",
            50000L, "/paket", 4.8, 95, "Dusun Koto Mesjid", 0.31, 100.81, 
            "https://picsum.photos/seed/kompe/800/600", listOf("Populer"), listOf("Spot Foto", "Warung"),
            "Buka hari ini 07:00 - 17:00", adminWhatsApp, true
        ),
        Place(
            "p3", "Sentra Ikan Patin Salai Koto Mesjid", PlaceCategory.KULINER,
            "Pengasapan tradisional kayu karet", "Pengasapan ikan patin yang khas dan autentik...",
            65000L, "/kg", 4.9, 200, "Dusun II Koto Mesjid, Kampar", 0.32, 100.82,
            "https://picsum.photos/seed/patin/800/600", listOf("Pengasapan Asli", "Vacuum Pack Siap Bawa"), listOf("Toko", "Parkir"),
            "Buka hari ini 08:00 - 20:00", adminWhatsApp, false
        ),
        Place(
            "p4", "Gulai Patin Salai", PlaceCategory.KULINER,
            "Ikan asap rempah kuning", "Kuliner khas gulai patin dengan bumbu rempah kuning...",
            null, null, 4.7, 50, "Pusat Kuliner Desa", 0.33, 100.83,
            "https://picsum.photos/seed/gulai/800/600", listOf("Sentra Kuliner"), listOf("Dine In", "Takeaway"),
            "Buka hari ini 10:00 - 22:00", adminWhatsApp, false
        ),
        Place(
            "p5", "Homestay Rumah Gadang", PlaceCategory.HOMESTAY,
            "Menginap rumah adat tepi danau", "Pengalaman menginap yang asri dengan arsitektur lokal...",
            150000L, "/malam", 4.8, 30, "Tepi Danau", 0.34, 100.84,
            "https://picsum.photos/seed/homestay1/800/600", emptyList(), listOf("Kamar Mandi", "Kipas Angin"),
            "Check-in 14:00", adminWhatsApp, false
        ),
        Place(
            "p6", "Homestay Danau Asri", PlaceCategory.HOMESTAY,
            "Bermalam di tepi air", "Homestay dengan pemandangan langsung ke danau...",
            200000L, "/malam", 4.6, 25, "Pinggir Danau", 0.35, 100.85,
            "https://picsum.photos/seed/homestay2/800/600", listOf("Ekowisata"), listOf("Sarapan", "AC"),
            "Check-in 14:00", adminWhatsApp, false
        ),
        Place(
            "p7", "Kampung 1000 Kolam", PlaceCategory.DESTINASI,
            "Sentra patin mandiri; edukasi perikanan", "Tempat belajar pembibitan dan perawatan ikan patin...",
            null, null, 4.8, 110, "Koto Mesjid", 0.36, 100.86,
            "https://picsum.photos/seed/kolam/800/600", listOf("Edukasi"), listOf("Kolam Ikan", "Pemandu"),
            "Buka hari ini 09:00 - 16:00", adminWhatsApp, false
        ),
        Place(
            "p8", "Paket Salai Patin Vacuum", PlaceCategory.OLEH_OLEH,
            "Rp 65.000/kg", "Oleh-oleh praktis yang bisa tahan lama...",
            65000L, "/kg", 4.9, 150, "Pusat Oleh-oleh", 0.37, 100.87,
            "https://picsum.photos/seed/vacuum/800/600", emptyList(), emptyList(),
            "Buka hari ini 08:00 - 20:00", adminWhatsApp, false
        ),
        Place(
            "p9", "Senja Koto Panjang", PlaceCategory.DESTINASI,
            "Spot foto golden hour danau", "Spot terbaik menikmati senja...",
            10000L, "/orang", 4.8, 80, "Danau Koto Panjang", 0.38, 100.88,
            "https://picsum.photos/seed/senja/800/600", listOf("Panorama"), listOf("Spot Foto"),
            "Buka hari ini 16:00 - 19:00", adminWhatsApp, true
        )
    )

    val tourPackages = listOf(
        TourPackage("tp1", "Paket Ekowisata Lengkap", "Termasuk makan siang dan pemandu", 150000, 4.9, 50, "https://picsum.photos/seed/paket1/800/600", "p1"),
        TourPackage("tp2", "Paket Edukasi Patin", "Belajar budidaya ikan patin", 100000, 4.8, 30, "https://picsum.photos/seed/paket2/800/600", "p7"),
        TourPackage("tp3", "Jelajah Pulau Mini", "Keliling Puncak Kompe dengan perahu", 200000, 4.9, 75, "https://picsum.photos/seed/paket3/800/600", "p2")
    )

    val photos = listOf(
        Photo("ph1", "Puncak Kompe", "Pemandangan dari atas", "Destinasi", "Spot Favorit", 120, 500, "https://picsum.photos/seed/kompe1/800/600", "p2"),
        Photo("ph2", "Tepian Mahligai", "Suasana pagi hari", "Destinasi", "Panorama", 150, 600, "https://picsum.photos/seed/mahligai1/800/600", "p1"),
        Photo("ph3", "Gulai Patin Salai", "Kuliner khas Kampar", "Kuliner Patin", "Kuliner Khas", 200, 800, "https://picsum.photos/seed/gulai1/800/600", "p4"),
        Photo("ph4", "Homestay Danau Asri", "Tampak depan penginapan", "Homestay", "Homestay", 80, 300, "https://picsum.photos/seed/homestay3/800/600", "p6"),
        Photo("ph5", "Kampung 1000 Kolam", "Kolam pembibitan patin", "Destinasi", "Edukasi", 95, 400, "https://picsum.photos/seed/kolam1/800/600", "p7"),
        Photo("ph6", "Senja Koto Panjang", "Golden hour di danau", "Destinasi", "Panorama", 250, 1000, "https://picsum.photos/seed/senja1/800/600", "p9"),
        Photo("ph7", "Ikan Patin Asap", "Proses pengasapan", "Kuliner Patin", "Edukasi", 110, 450, "https://picsum.photos/seed/patin2/800/600", "p3"),
        Photo("ph8", "Gazebo Tepian", "Tempat bersantai", "Destinasi", "Spot Favorit", 130, 550, "https://picsum.photos/seed/mahligai2/800/600", "p1"),
        Photo("ph9", "Rumah Gadang Homestay", "Interior kamar", "Homestay", "Homestay", 70, 250, "https://picsum.photos/seed/homestay4/800/600", "p5"),
        Photo("ph10", "Puncak Kompe Senja", "Pulau mini saat senja", "Destinasi", "Panorama", 180, 700, "https://picsum.photos/seed/kompe2/800/600", "p2")
    )

    val reviews = listOf(
        Review("r1", "p1", "Budi Santoso", "https://picsum.photos/seed/budi/200/200", 5, "Tempatnya sangat asri dan menenangkan.", "2023-10-01"),
        Review("r2", "p1", "Siti Aminah", "https://picsum.photos/seed/siti/200/200", 4, "Bagus untuk liburan keluarga.", "2023-10-05"),
        Review("r3", "p2", "Andi", "https://picsum.photos/seed/andi/200/200", 5, "Pemandangannya luar biasa, mirip Raja Ampat beneran!", "2023-09-15"),
        Review("r4", "p2", "Rina", "https://picsum.photos/seed/rina/200/200", 5, "Worth it banget datang ke sini pas pagi hari.", "2023-09-20"),
        Review("r5", "p3", "Dedi", "https://picsum.photos/seed/dedi/200/200", 5, "Patin asalnya mantap, cocok buat oleh-oleh.", "2023-10-10")
    )
    
    val cultureDictionary = listOf(
        "Tiada Hari Tanpa Ikan" to "Filosofi desa Koto Mesjid di mana hampir seluruh warganya memiliki kolam ikan dan mengonsumsi ikan setiap hari.",
        "Tiada Rumah Tanpa Kolam" to "Slogan desa yang menunjukkan bahwa setiap kepala keluarga memiliki setidaknya satu kolam ikan patin.",
        "Patin Salai" to "Olahan ikan patin yang diawetkan melalui proses pengasapan tradisional.",
        "Pokdarwis" to "Kelompok Sadar Wisata, organisasi masyarakat yang mengelola desa wisata.",
        "Puncak Kompe" to "Destinasi wisata yang menyajikan pemandangan gugusan pulau di danau buatan, sering disebut Raja Ampat Riau.",
        "Tepian Mahligai" to "Destinasi ekowisata di pinggir danau PLTA Koto Panjang yang dilengkapi dengan gazebo dan fasilitas perahu.",
        "Gulai Kuning" to "Masakan khas Riau dengan kuah berbumbu rempah warna kuning, sangat cocok untuk ikan patin.",
        "Keramba" to "Keranjang atau kotak jaring yang ditempatkan di sungai atau danau untuk memelihara ikan.",
        "Desa Mandiri" to "Status desa wisata yang sudah mampu mengelola potensi pariwisatanya secara berkelanjutan.",
        "Kampung Patin" to "Julukan untuk Desa Koto Mesjid sebagai sentra penghasil ikan patin terbesar di wilayah tersebut."
    )
}