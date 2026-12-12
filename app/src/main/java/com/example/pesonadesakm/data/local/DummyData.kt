package com.example.pesonadesakm.data.local

import com.example.pesonadesakm.data.model.Photo
import com.example.pesonadesakm.data.model.Place
import com.example.pesonadesakm.data.model.PlaceCategory
import com.example.pesonadesakm.data.model.TourPackage

/**
 * Data di bawah ini adalah cadangan offline (dipakai saat Supabase tidak terjangkau), disalin
 * persis dari isi tabel pesona.places dan pesona.photos yang sudah dijalankan pemilik project
 * (bukan dikarang) -- lihat id/nama/kategori/koordinat/foto agar sama persis dengan Supabase,
 * supaya ID antara cache online dan cadangan offline konsisten (dipakai juga oleh paket wisata
 * dan Favorit).
 *
 * Paket wisata [J] https://jadesta.kemenpar.go.id/desa/kampung_patin_1 : harga/rating/jumlah
 * ulasan yang tidak tercantum di sumber TIDAK diisi/diarang.
 * Koordinat 0.0, 0.0 = belum diverifikasi pemilik (lihat docs/koordinat_checklist.md); peta
 * tidak menampilkan marker untuk koordinat ini.
 */
object DummyData {
    // Nomor placeholder; modul.md: baru diganti ke 081378236721 setelah pemilik
    // mengonfirmasi nomor itu aktif (belum dikonfirmasi).
    val adminWhatsApp = "6281234567890"

    val places = listOf(
        Place(
            "6", "Puncak Kompe", PlaceCategory.DESTINASI,
            "Titik pandang ke gugusan pulau di Danau PLTA Koto Panjang",
            "Titik pandang ke gugusan pulau di Danau PLTA Koto Panjang.",
            null, null, 0.0, 0,
            "Danau PLTA Koto Panjang, Desa Koto Mesjid",
            0.2974747, 100.8541094,
            "https://picsum.photos/seed/kompe/800/600", emptyList(), emptyList(),
            "Hubungi pengelola", adminWhatsApp, false
        ),
        Place(
            "7", "Air Terjun Sungai Gagak", PlaceCategory.DESTINASI,
            "Wisata alam air terjun di kawasan Tanjung Alai",
            "Wisata alam air terjun di kawasan Tanjung Alai, XIII Koto Kampar.",
            null, null, 0.0, 0,
            "Tanjung Alai, Kec. XIII Koto Kampar",
            0.316778, 100.8524624,
            "https://picsum.photos/seed/gagak/800/600", emptyList(), emptyList(),
            "Hubungi pengelola", adminWhatsApp, false
        ),
        Place(
            "8", "Lembah Aman", PlaceCategory.DESTINASI,
            "Wisata air dan alam di kawasan Tanjung Alai",
            "Wisata air dan alam di kawasan Tanjung Alai, XIII Koto Kampar.",
            null, null, 0.0, 0,
            "Tanjung Alai, Kec. XIII Koto Kampar",
            0.3006323, 100.8654447,
            "https://picsum.photos/seed/lembah/800/600", emptyList(), emptyList(),
            "Hubungi pengelola", adminWhatsApp, false
        ),
        Place(
            "9", "Dermaga Tepian Mahligai", PlaceCategory.DESTINASI,
            "Dermaga di tepi Danau PLTA Koto Panjang",
            "Dermaga di tepi Danau PLTA Koto Panjang, XIII Koto Kampar.",
            null, null, 0.0, 0,
            "Danau PLTA Koto Panjang, Kec. XIII Koto Kampar",
            0.3070642, 100.8300261,
            "https://picsum.photos/seed/mahligai/800/600", emptyList(), emptyList(),
            "Hubungi pengelola", adminWhatsApp, false
        ),
        Place(
            "10", "Wisata Edukasi Patin Graha Pratama Fish", PlaceCategory.DESTINASI,
            "Edukasi budidaya dan pengolahan ikan patin",
            "Edukasi budidaya dan pengolahan ikan patin di Kampung Patin, Koto Mesjid.",
            null, null, 0.0, 0,
            "Kampung Patin, Desa Koto Mesjid",
            0.3341527, 100.847207,
            "https://picsum.photos/seed/graha/800/600", emptyList(), emptyList(),
            "Hubungi pengelola", adminWhatsApp, false
        ),
        Place(
            "11", "Sentra Salai Patin", PlaceCategory.KULINER,
            "Sentra pengolahan hasil perikanan: salai dan olahan patin",
            "Sentra pengolahan hasil perikanan di Koto Mesjid: salai (ikan asap) dan olahan patin.",
            null, null, 0.0, 0,
            "Desa Koto Mesjid",
            0.329346, 100.8549686,
            "https://picsum.photos/seed/salai/800/600", emptyList(), emptyList(),
            "Hubungi pengelola", adminWhatsApp, false
        ),
        Place(
            "12", "Pudung Anugrah", PlaceCategory.OLEH_OLEH,
            "Tempat usaha pangan olahan di Dusun III",
            "Tempat usaha pangan olahan di Dusun III, Koto Mesjid.",
            null, null, 0.0, 0,
            "Dusun III, Desa Koto Mesjid",
            0.3316415, 100.8458029,
            "https://picsum.photos/seed/pudung/800/600", emptyList(), emptyList(),
            "Hubungi pengelola", adminWhatsApp, false
        ),
        Place(
            "13", "Oleh-Oleh Olahan Patin Kampung Patin", PlaceCategory.OLEH_OLEH,
            "Oleh-oleh dan camilan olahan ikan patin",
            "Oleh-oleh dan camilan olahan ikan patin di Koto Mesjid.",
            null, null, 0.0, 0,
            "Desa Koto Mesjid",
            0.333859, 100.8470904,
            "https://picsum.photos/seed/oleholeh/800/600", emptyList(), emptyList(),
            "Hubungi pengelola", adminWhatsApp, false
        ),
        Place(
            "14", "Homestay Patin 4", PlaceCategory.HOMESTAY,
            "Penginapan di Desa Koto Mesjid",
            "Penginapan di Desa Koto Mesjid.",
            null, null, 0.0, 0,
            "Desa Koto Mesjid",
            0.3303611, 100.8488966,
            "https://picsum.photos/seed/patin4/800/600", emptyList(), emptyList(),
            "Hubungi pengelola", adminWhatsApp, false
        ),
        Place(
            "15", "Homestay Patin", PlaceCategory.HOMESTAY,
            "Homestay Desa Wisata Kampung Patin",
            "Homestay Desa Wisata Kampung Patin. Hubungi pengelola.",
            null, null, 0.0, 0, "Hubungi pengelola",
            0.0, 0.0,
            "https://picsum.photos/seed/hs-patin/800/600", emptyList(), emptyList(),
            "Hubungi pengelola", adminWhatsApp, false
        ),
        Place(
            "16", "Homestay Patin 1", PlaceCategory.HOMESTAY,
            "Homestay Desa Wisata Kampung Patin",
            "Homestay Desa Wisata Kampung Patin. Hubungi pengelola.",
            null, null, 0.0, 0, "Hubungi pengelola",
            0.0, 0.0,
            "https://picsum.photos/seed/hs-patin1/800/600", emptyList(), emptyList(),
            "Hubungi pengelola", adminWhatsApp, false
        ),
        Place(
            "17", "Homestay Patin 3", PlaceCategory.HOMESTAY,
            "Homestay Desa Wisata Kampung Patin",
            "Homestay Desa Wisata Kampung Patin. Hubungi pengelola.",
            null, null, 0.0, 0, "Hubungi pengelola",
            0.0, 0.0,
            "https://picsum.photos/seed/hs-patin3/800/600", emptyList(), emptyList(),
            "Hubungi pengelola", adminWhatsApp, false
        ),
        Place(
            "18", "Homestay Gombang", PlaceCategory.HOMESTAY,
            "Homestay Desa Wisata Kampung Patin",
            "Homestay Desa Wisata Kampung Patin. Hubungi pengelola.",
            null, null, 0.0, 0, "Hubungi pengelola",
            0.0, 0.0,
            "https://picsum.photos/seed/hs-gombang/800/600", emptyList(), emptyList(),
            "Hubungi pengelola", adminWhatsApp, false
        )
    )

    // Paket wisata [J]. "Pulau Gombang" hanya muncul di dalam nama paket, bukan destinasi tersendiri.
    // placeId memakai ID tempat yang sama dengan pesona.places. Paket tanpa tujuan tunggal yang
    // eksplisit di sumber diarahkan ke destinasi unggulan (Puncak Kompe, id "6") sebagai default
    // navigasi -- sesuaikan bila pemilik punya tujuan pasti.
    val tourPackages = listOf(
        TourPackage(
            "paket_1hari_kampung_patin", "1 Hari Kegiatan di Kampung Patin",
            "Kunjungi Wisata Edukasi Patin Graha Pratama Fish", null, 0.0, 0,
            "", "10" // Wisata Edukasi Patin Graha Pratama Fish
        ),
        TourPackage(
            "paket_molakakampar", "Wisata Molakakampar",
            "Kunjungi Puncak Kompe", 150000L, 0.0, 0,
            "", "6" // Puncak Kompe (default)
        ),
        TourPackage(
            "paket_raja_onam", "Wisata Raja Onam",
            "Kunjungi Puncak Kompe", null, 0.0, 0,
            "", "6" // Puncak Kompe (default)
        ),
        TourPackage(
            "paket_talau_pusako", "Talau Pusako",
            "Kunjungi Puncak Kompe", 150000L, 0.0, 0,
            "", "6" // Puncak Kompe (default)
        ),
        TourPackage(
            "paket_gombang_gagak", "Petualang Pulau Gombang dan Sei Gagak",
            "Kunjungi Air Terjun Sungai Gagak", null, 0.0, 0,
            "", "7" // Air Terjun Sungai Gagak
        )
    )

    // Cadangan offline, disalin persis dari pesona.photos.
    val photos = listOf(
        Photo("6", "Puncak Kompe", "Gugusan pulau di Danau PLTA Koto Panjang", "Destinasi", "Panorama", 0, 0, "https://picsum.photos/seed/f-kompe/800/600", "6"),
        Photo("7", "Air Terjun Sungai Gagak", "Wisata alam air terjun", "Destinasi", "Air Terjun", 0, 0, "https://picsum.photos/seed/f-gagak/800/600", "7"),
        Photo("8", "Lembah Aman", "Wisata air dan alam", "Destinasi", "Alam", 0, 0, "https://picsum.photos/seed/f-lembah/800/600", "8"),
        Photo("9", "Dermaga Tepian Mahligai", "Dermaga di tepi danau", "Destinasi", "Danau", 0, 0, "https://picsum.photos/seed/f-mahligai/800/600", "9"),
        Photo("10", "Kolam Patin Kampung Patin", "Edukasi budidaya ikan patin", "Destinasi", "Edukasi", 0, 0, "https://picsum.photos/seed/f-kolam/800/600", "10"),
        Photo("11", "Salai Patin", "Ikan patin asap khas Koto Mesjid", "Kuliner Patin", "Salai", 0, 0, "https://picsum.photos/seed/f-salai/800/600", "11"),
        Photo("12", "Oleh-Oleh Olahan Patin", "Camilan olahan ikan patin", "Kuliner Patin", "Oleh-Oleh", 0, 0, "https://picsum.photos/seed/f-oleh/800/600", "13"),
        Photo("13", "Homestay Kampung Patin", "Penginapan di desa wisata", "Homestay", "Menginap", 0, 0, "https://picsum.photos/seed/f-homestay/800/600", "14"),
        Photo("14", "Manyambuik Dunsanak", "Atraksi budaya Kampung Patin", "Budaya Desa", "Budaya", 0, 0, "https://picsum.photos/seed/f-budaya/800/600", null)
    )

    val cultureDictionary = listOf(
        "Tiada Hari Tanpa Ikan" to "Filosofi desa Koto Mesjid di mana hampir seluruh warganya memiliki kolam ikan dan mengonsumsi ikan setiap hari.",
        "Tiada Rumah Tanpa Kolam" to "Slogan desa yang menunjukkan bahwa setiap kepala keluarga memiliki setidaknya satu kolam ikan patin.",
        "Patin Salai" to "Olahan ikan patin yang diawetkan melalui proses pengasapan tradisional.",
        "Pokdarwis" to "Kelompok Sadar Wisata, organisasi masyarakat yang mengelola desa wisata.",
        "Puncak Kompe" to "Destinasi wisata yang menyajikan pemandangan gugusan pulau di danau buatan, sering disebut Raja Ampat Riau.",
        "Dermaga Tepian Mahligai" to "Dermaga di tepi danau PLTA Koto Panjang, bagian dari kawasan ekowisata Tepian Mahligai.",
        "Gulai Kuning" to "Masakan khas Riau dengan kuah berbumbu rempah warna kuning, sangat cocok untuk ikan patin.",
        "Keramba" to "Keranjang atau kotak jaring yang ditempatkan di sungai atau danau untuk memelihara ikan.",
        "Desa Mandiri" to "Status desa wisata yang sudah mampu mengelola potensi pariwisatanya secara berkelanjutan.",
        "Kampung Patin" to "Julukan untuk Desa Koto Mesjid sebagai sentra penghasil ikan patin terbesar di wilayah tersebut."
    )
}
