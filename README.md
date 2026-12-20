# Pesona Koto Mesjid

Platform panduan wisata digital untuk **Desa Wisata Koto Mesjid (Kampung Patin)**, Kecamatan XIII Koto Kampar, Kabupaten Kampar, Riau. Aplikasi Android native yang mengumpulkan destinasi, kuliner, oleh-oleh, homestay, dan paket wisata desa dalam satu aplikasi, dengan data terpusat di Supabase.

Proyek UAS mata kuliah **Pemrograman Mobile**, Jurusan Teknologi Informasi, Program Studi Teknik Informatika, Politeknik Caltex Riau, TA. 2026/2027.

## Tim

| Nama | NIM |
|---|---|
| Dzakhwan Rohid Hawarri | 2455301050 |
| Gizza Az-zahra | 2455301075 |

Kelompok 6, Kelas 3 TI B. Dosen / ILB: Puja Hanifah S.S.T., M.MSI. dan Irgi Yoga Pangestu, S.Tr.Kom.

## Fitur

- Splash screen dan tiga halaman pengenalan desa (ViewPager2 dengan animasi geser).
- Register, login, dan logout. Kata sandi disimpan sebagai hash SHA-256 di SharedPreferences.
- Home dengan paket wisata, kategori (Destinasi, Kuliner, Homestay, Oleh-Oleh), serta pencarian tempat.
- Detail tempat dengan tab Info, Fasilitas, dan Ulasan, tombol Rute (Google Maps) dan Hubungi Admin (WhatsApp).
- Ulasan pengunjung dengan operasi CRUD lewat REST API Supabase.
- Favorit tempat dan paket wisata yang disimpan lokal dengan Room.
- Peta interaktif dengan penanda kustom, filter kategori, lokasi pengguna, dan jarak.
- Galeri foto, unduh dan bagikan foto, serta unggah foto lewat Photo Picker ke Supabase Storage.
- Profil pengguna, ubah profil, dan foto profil.
- Pusat Bantuan dan Kamus Budaya Kampar.
- Mode offline: bila server tidak terjangkau, aplikasi menampilkan data cadangan.

## Teknologi

| Komponen | Keterangan |
|---|---|
| Bahasa dan UI | Kotlin, XML Layout, ViewBinding, Material Components 1.14.0 |
| Versi Android | minSdk 29, targetSdk dan compileSdk 37 |
| Build | Android Gradle Plugin 9.4.1, Gradle 9.6.0 |
| Data lokal | Room 2.6.1 (KSP), SharedPreferences |
| Jaringan | Retrofit 2.11.0, Gson, OkHttp 4.12.0 |
| Backend | Supabase (PostgREST dan Storage), skema `pesona` |
| Gambar | Glide 4.16.0 |
| Peta dan lokasi | Google Maps SDK (play-services-maps 19.0.0), play-services-location 21.3.0 |
| Lainnya | DotsIndicator 5.1.0, Photo Picker, MediaStore |

## Struktur proyek

Paket utama: `app/src/main/java/com/example/pesonadesakm/`

```
auth/      LoginActivity, RegisterActivity
intro/     IntroActivity dan halaman pengenalan
home/      HomeFragment, CategoryActivity
detail/    PlaceDetailActivity, tab Info, Fasilitas, Ulasan
maps/      MapsFragment
gallery/   GalleryFragment, PhotoDetailActivity
profile/   ProfileFragment, EditProfileActivity, HelpActivity
culture/   CultureActivity (Kamus Budaya)
data/      api, model, repo, remote, local, entity, dao
util/      InsetUtils, MapIcons, Prefs
```

Dokumen pendukung: `system.md` (gambaran sistem) dan `design.md` (desain).

## Menjalankan proyek

### 1. Prasyarat

- Android Studio versi terbaru yang mendukung AGP 9.4.1, dengan JDK bawaan.
- HP Android 10 (API 29) atau lebih baru, atau emulator.
- Proyek Supabase dan kunci Google Maps (lihat di bawah).

### 2. Buat file `local.properties`

Kunci tidak disimpan di repositori. Buat atau buka `local.properties` di folder root proyek, lalu tambahkan tiga baris berikut (isi dengan nilai milik Anda):

```properties
SUPABASE_URL=https://<project-ref>.supabase.co/rest/v1/
SUPABASE_KEY=<publishable key Supabase>
MAPS_API_KEY=<API key Google Maps SDK for Android>
```

Catatan:
- `SUPABASE_URL` diakhiri `/rest/v1/`. URL Storage dihitung otomatis dari URL ini.
- Pakai kunci **publishable** Supabase, jangan pernah memakai `service_role`.
- Nilai dibaca oleh `app/build.gradle.kts` menjadi `BuildConfig` (Supabase) dan `manifestPlaceholders` (Maps).
- `local.properties` sudah ada di `.gitignore`, jadi tidak akan ikut ter-commit.

### 3. Siapkan Supabase

- Skema `pesona` dengan tabel `places`, `photos`, dan `ulasan`. Skema harus diekspos pada pengaturan API Supabase.
- Bucket Storage publik bernama `photos`.
- Aplikasi mengirim header `Accept-Profile: pesona` dan `Content-Profile: pesona`.
- Tanpa koneksi atau data, aplikasi tetap tampil memakai data cadangan (`DummyData.kt`).

### 4. Build dan jalankan

1. Buka proyek di Android Studio, tunggu Gradle sync selesai.
2. Sambungkan HP (Debugging USB aktif) atau jalankan emulator, lalu klik **Run**.

Untuk membuat APK: **Build → Generate App Bundles or APKs → Generate APKs**. Hasilnya berada di `app/build/outputs/apk/debug/app-debug.apk` dan bisa langsung dipasang di HP Android (izinkan instal dari sumber tidak dikenal).

### 5. Akun contoh

Aplikasi menyediakan akun contoh untuk menguji login:

- Username: `dakhwan`
- Kata sandi: `dakhwan`

Akun lain dapat dibuat lewat halaman Register. Akun disimpan lokal di perangkat.

## Keterbatasan

- Akun dan ulasan belum terhubung ke Supabase Auth. Ulasan belum terikat ke akun pengguna.
- Tombol masuk dengan Google dan Apple serta fitur lupa kata sandi belum tersedia.
- Kata sandi di-hash dengan SHA-256 tanpa salt. Untuk pengembangan lanjutan disarankan memakai salt atau Supabase Auth.
- Beberapa homestay belum memiliki koordinat terverifikasi sehingga tidak ditampilkan di peta.
- Tab Fasilitas menampilkan pesan bila data fasilitas belum tersedia di server.

## Laporan

Laporan akhir lengkap (latar belakang, landasan teori, rancangan, dan hasil implementasi) disusun terpisah dan dikumpulkan bersama proyek ini.
