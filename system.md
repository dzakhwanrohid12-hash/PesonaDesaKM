# system.md: Pesona Desa Wisata Koto Mesjid (PRD + Instruksi Agen)

> Dokumen ini adalah **sumber kebenaran** untuk AI agent Android Studio.
> Baca juga `design.md` (warna, font, komponen, blueprint layar) sebelum menulis kode apa pun.
> Jika dua dokumen bertentangan: **warna & font = `design.md` menang**, **perilaku & arsitektur = `system.md` menang**.

---

## 0. Aturan Emas untuk Agen (WAJIB dibaca dulu)

1. **Kerjakan berurutan per Milestone (Bagian 11).** Setelah tiap milestone: Sync Gradle, Build, jalankan, cek "Acceptance". Jangan lanjut kalau build merah.
2. **Ini aplikasi pembelajaran berbasis modul kuliah (Pertemuan 4, 5, 6, 7, 9, 10).** Gunakan **hanya teknik yang diajarkan modul** (Bagian 5). Dilarang memakai Jetpack Compose, Navigation Component, Hilt/Dagger, Room, Paging, DataBinding, `findViewById`, Kotlin synthetics.
3. **Tampilan = XML + ViewBinding.** Semua layar memakai `ViewBinding`. Di Fragment: `_binding` dibuat di `onCreateView`, dikosongkan di `onDestroyView`. Di RecyclerView: satu binding per item (ViewHolder).
4. **Warna dan font tidak boleh diubah** (lihat `design.md`). Jangan menulis hex langsung di layout; selalu `@color/...`. Jangan menulis string UI langsung di layout/Kotlin untuk teks tetap; pakai `strings.xml` (Bahasa Indonesia).
5. **Jangan membuat library/dependency di luar daftar Bagian 3.2** tanpa alasan tertulis di komentar PR/commit.
6. **Database (Supabase) belum diajarkan.** Fase 1 memakai data lokal. Semua akses data lewat interface Repository (Bagian 8) agar Supabase bisa dipasang di Fase 2 tanpa mengubah UI.
7. Jangan menyimpan password asli di SharedPreferences (aturan modul Pertemuan 6).
8. Setiap Activity wajib terdaftar di `AndroidManifest.xml`. Setiap perubahan dependency diikuti Sync.
9. Gaya kode: Kotlin, nama kelas `PascalCase`, id view `camelCase` berprefiks (`btnLogin`, `etEmail`, `tvTitle`, `rvProducts`, `imgCover`, `cardInfo`), nama file layout `snake_case` (`activity_login`, `fragment_home`, `item_place`).
10. Jika ada hal yang tidak jelas, **ambil keputusan paling sederhana yang konsisten dengan modul + design.md**, tulis sebagai komentar `// ASUMSI:` dan lanjut. Jangan berhenti untuk bertanya hal kecil.

---

## 1. Ringkasan Produk

**Nama aplikasi:** Pesona Koto Mesjid (label launcher: *Pesona Koto Mesjid*)
**Tagline:** Platform Panduan Wisata Digital, Eksplorasi Peta Interaktif & Galeri Kuliner Desa Koto Mesjid
**Slogan desa:** "Tiada Rumah Tanpa Kolam"
**Platform:** Android (Kotlin, XML Views)

### Latar belakang
Desa Wisata Koto Mesjid (Kecamatan XIII Koto Kampar, Kabupaten Kampar, Riau) dikenal sebagai "Kampung Patin", sentra perikanan ikan patin, dengan potensi wisata alam seperti Puncak Kompe (gugusan pulau mirip Raja Ampat) dan Danau/Tepian Mahligai.

### Masalah
Wisatawan luar daerah kesulitan mendapat informasi lokasi terpusat: rute destinasi, titik kuliner khas olahan patin, dan homestay lokal. Informasi tersebar, acak, dan belum terdigitalisasi di satu platform mobile.

### Solusi
Aplikasi direktori dan panduan wisata yang merangkum seluruh potensi wisata dalam satu genggaman: katalog destinasi/kuliner/homestay/oleh-oleh, peta interaktif, galeri foto, dan profil pengguna.

### Persona
| Persona | Kebutuhan |
|---|---|
| Wisatawan luar daerah | Cari destinasi, lihat rute, hubungi admin desa, simpan favorit |
| Pengelola desa (Pokdarwis) | Informasi desa tampil rapi, dihubungi lewat WhatsApp (Fase 2: kelola konten via Supabase) |

---

## 2. Tujuan & Non-Tujuan

**Tujuan (Fase 1, wajib):** 6 alur utama dari grand design berjalan penuh di data lokal: Splash → Login/Register → Home → Maps → Gallery → Profile, ditambah layar pendukung (Detail, Tutorial, Edit Profil, dsb.).

**Tujuan (Fase 2, setelah modul Supabase):** autentikasi, data, dan foto dari Supabase.

**Non-tujuan:** pembayaran/booking online, chat realtime, notifikasi push, dark mode, multi-bahasa penuh (hanya opsi "Bahasa Indonesia" yang aktif; English hanya tampil sebagai pilihan nonaktif/"Segera hadir").

---

## 3. Tech Stack & Konvensi

### 3.1 Platform
- Bahasa: Kotlin. UI: XML Views + **ViewBinding** (`buildFeatures { viewBinding = true }`).
- `minSdk 24`, `targetSdk` & `compileSdk` = versi terbaru yang terpasang di Android Studio pengguna.
- Tema dasar: `Theme.MaterialComponents.Light.NoActionBar` (sesuai style modul: `Widget.MaterialComponents.*`). Toolbar dipasang manual (`setSupportActionBar`). Hanya mode terang (`AppCompatDelegate.MODE_NIGHT_NO` di `Application`/tema).
- Single module `app`. Package utama: `com.example.pesonakotomesjid` (ASUMSI: ganti jika project pengguna memakai nama lain; jangan membuat project baru, lanjutkan project yang ada).

### 3.2 Dependency (build.gradle.kts, Module: app)
```kotlin
dependencies {
    implementation("androidx.gridlayout:gridlayout:1.0.0")                // P9 GridLayout
    implementation("androidx.viewpager2:viewpager2:1.1.0")                // P9 Tutorial, P10 Tab
    implementation("com.tbuonomo:dotsindicator:5.1.0")                    // P9 DotsIndicator
    implementation("androidx.recyclerview:recyclerview:1.3.2")            // P10 RecyclerView
    implementation("com.github.bumptech.glide:glide:4.16.0")              // P7/P10 gambar dari URL
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:<versi terbaru>") // lifecycleScope (Splash)
    implementation("com.google.android.gms:play-services-maps:19.0.0")    // Google Maps SDK (lihat 7.7)
    implementation("com.google.android.gms:play-services-location:21.3.0") // Lokasi pengguna (opsional, jarak & my_location)
    // material, appcompat, constraintlayout, coordinatorlayout, core-ktx sudah bawaan template
}
```
Repository di `settings.gradle.kts`: `google()`, `mavenCentral()` (DotsIndicator & Glide tersedia di sana).

### 3.3 Struktur package (ikuti pola modul: halaman dikelompokkan per fitur)
```
com.example.pesonakotomesjid
├─ SplashScreenActivity.kt
├─ BaseActivity.kt                      // host BottomNavigationView + FrameLayout fragment_container
├─ auth/        LoginActivity, RegisterActivity
├─ tutorial/    TutorialActivity, TutorialFragmentAdapter, Tutorial1Fragment, Tutorial2Fragment, Tutorial3Fragment
├─ home/        HomeFragment, CategoryActivity, PackageAdapter, PlaceCardAdapter
├─ detail/      PlaceDetailActivity, DetailTabsAdapter, InfoTabFragment, FacilityTabFragment, ReviewTabFragment, ReviewAdapter
├─ maps/        MapsFragment
├─ gallery/     GalleryFragment, PhotoAdapter, PhotoDetailActivity
├─ profile/     ProfileFragment, EditProfileActivity, SavedPlacesActivity, SavedPlaceAdapter, HelpActivity
├─ culture/     CultureActivity (ListView + SimpleAdapter), WebViewActivity
├─ data/
│  ├─ model/    Place, TourPackage, Photo, Review, UserProfile
│  ├─ repo/     PlaceRepository, PhotoRepository, AuthRepository, ProfileRepository (interface)
│  └─ local/    LocalPlaceRepository, LocalPhotoRepository, LocalAuthRepository, DummyData
└─ util/        Prefs (SharedPreferences wrapper), CurrencyFormat, IntentHelper
```
Layout: `activity_*.xml`, `fragment_*.xml`, `item_*.xml`. Menu: `res/menu/`. Drawable: `res/drawable/`. Font: `res/font/`.

---

## 4. Navigasi & Alur Aplikasi

```
SplashScreenActivity (delay 2 dtk)
 ├─ isLogin = true  ─────────────────────────────► BaseActivity
 ├─ isLogin = false, tutorial_seen = false ──────► TutorialActivity ──(Mulai/Lewati)──► LoginActivity
 └─ isLogin = false, tutorial_seen = true  ──────► LoginActivity ──(sukses)──► BaseActivity
                                                      └─► RegisterActivity ─(sukses)─► LoginActivity

BaseActivity (BottomNavigationView 4 tab, replaceFragment TANPA addToBackStack)
 ├─ Home    → HomeFragment    → CategoryActivity / PlaceDetailActivity / CultureActivity / TutorialActivity
 ├─ Maps    → MapsFragment    → PlaceDetailActivity (tombol Detail)
 ├─ Gallery → GalleryFragment → PhotoDetailActivity
 └─ Profile → ProfileFragment → EditProfileActivity / SavedPlacesActivity / HelpActivity / Logout→LoginActivity
```

Aturan navigasi:
- Pindah antar-**Activity** pakai `Intent` + `finish()` sesuai modul. Pindah antar-**tab** pakai `replaceFragment()` seperti Pertemuan 7. Tombol back dari tab mana pun langsung keluar aplikasi.
- Logout: `clear()` SharedPreferences `user_pref` (kecuali `tutorial_seen`), lalu `Intent` ke `LoginActivity` dengan `FLAG_ACTIVITY_NEW_TASK or FLAG_ACTIVITY_CLEAR_TASK`.
- Bottom nav di `BaseActivity`: ubah padding bawah insets menjadi `0` (supaya tidak ada jarak kosong, catatan Pertemuan 7).
- Activity non-tab (Detail, Edit Profil, dsb.) memakai `Toolbar` + ikon `ic_arrow_back` yang memanggil `finish()`.

---

## 5. Peta Penerapan Modul → Fitur (checklist wajib)

Setiap baris harus benar-benar muncul di kode. Agen harus menandai di akhir pekerjaan.

| Modul | Materi | Diterapkan di |
|---|---|---|
| **P4** | ViewBinding | Semua Activity/Fragment/Adapter |
| P4 | Intent explicit + `putExtra` | Home → `PlaceDetailActivity` (`EXTRA_PLACE_ID`), Gallery → `PhotoDetailActivity`, Category → Detail |
| P4 | Intent implicit (`ACTION_VIEW`, `ACTION_SEND`, `ACTION_DIAL`) dibungkus `try/catch ActivityNotFoundException` | "Hubungi Admin"/WhatsApp (`https://wa.me/...`), "Rute / Directions" (`geo:` / Google Maps), Bagikan Foto/Destinasi (`ACTION_SEND` + `createChooser`), telepon desa (`ACTION_DIAL`) |
| P4 | Activity Result API (`registerForActivityResult`) | `ProfileFragment` meluncurkan `EditProfileActivity`; hasilnya (`setResult(RESULT_OK)` + nama baru) memperbarui profil |
| P4 | Snackbar | Favorit ditambah/dihapus (aksi "BATAL"), "Fitur segera hadir", salin username, validasi ringan |
| P4 | `MaterialAlertDialogBuilder` | Konfirmasi Logout, pilih Bahasa, Ubah Password, Lupa Password, Konfirmasi hapus favorit |
| P4 | `MaterialCardView` | Kartu paket wisata, kartu info akun, kartu destinasi/kuliner, kartu Peta (bottom card), kartu CTA unggah foto |
| P4 | Lifecycle | `SplashScreenActivity`, `PlaceDetailActivity`, `ProfileFragment`: log `Log.d("LIFECYCLE", ...)` di `onCreate/onStart/onResume/onPause/onStop/onDestroy`; `onResume` memuat ulang data profil/favorit |
| **P5** | `Toolbar` + `setSupportActionBar` + tombol back | Semua Activity non-tab; Toolbar Home/Maps/Gallery/Profile |
| P5 | Option Menu (`showAsAction` ifRoom/never) | Home: ikon Info (tutorial) `ifRoom`, "Tentang Aplikasi" `never`; Detail: Bagikan `ifRoom`, Favorit `ifRoom`; Gallery: Cari/Bagikan |
| P5 | `CoordinatorLayout` + `AppBarLayout` + scroll toolbar (`scroll\|enterAlways`) + `NestedScrollView` | `fragment_home`, `activity_category`, `activity_edit_profile`, `fragment_profile` |
| P5 | `WebView` (+ `WebViewClient`, `javaScriptEnabled`, hide/show toolbar saat scroll) | `WebViewActivity`: membuka halaman "Kamus Budaya Kampar" / "Pusat Bantuan Desa" / "Tentang Desa" (URL berupa konstanta di `DummyData`) |
| P5 | Izin `INTERNET` | Manifest |
| **P6** | Login/Logout + `AlertDialog` | `LoginActivity`, `RegisterActivity`, `ProfileFragment` |
| P6 | `SharedPreferences` (`user_pref`: `isLogin`, `username`, `tutorial_seen`, `remember_me`, `lang`, favorit) | `Prefs` wrapper dipakai semua layar |
| P6 | Splash + `lifecycleScope.launch { delay(2000) }` + cek `isLogin` | `SplashScreenActivity` |
| P6 | Fragment + `FragmentManager` + `replace()` | Semua tab di `BaseActivity` |
| **P7** | `BottomNavigationView` 4 menu + `replaceFragment()` | `BaseActivity` |
| P7 | Fragment sebagai halaman utama + Toolbar + binding | 4 fragment tab |
| P7 | `ListView` + `SimpleAdapter` (`simple_list_item_2`) | `CultureActivity` (Kamus Budaya: istilah + penjelasan), opsi Bahasa memakai `ArrayAdapter` |
| P7 | **Custom Adapter** (`ArrayAdapter` + `getView()` + Glide) | `ReviewAdapter` (avatar, nama, komentar, bintang) dan `SavedPlaceAdapter` (foto, nama, lokasi) memakai `ListView` |
| P7 | Glide | Semua gambar dari URL |
| **P9** | `TextInputLayout` (OutlinedBox) + `TextInputEditText`, `helperText`, `endIconMode=password_toggle/clear_text`, `counterEnabled`, `errorEnabled` | Login, Register, Edit Profil, Ubah Password |
| P9 | `MaterialButton` dengan `app:icon`, `cornerRadius`, `strokeColor` | Tombol Masuk, Google/Apple (outlined), Rute, Hubungi Admin |
| P9 | `Chip` + `ChipGroup` (`singleSelection`) + `setOnCheckedStateChangeListener` | Filter Maps, filter Gallery, filter Beranda/Kategori |
| P9 | Background `drawable` (`shape` rounded) + `bg_header_wave` Vector | `bg_rounded_container` untuk kolom pencarian/EditText; header melengkung di Home & Profile |
| P9 | `GridLayout` (`androidx.gridlayout`, `columnCount`, `layout_columnWeight`, `layout_gravity=fill_horizontal`) | Menu kategori Beranda (4 kolom: Destinasi, Kuliner, Homestay, Oleh-Oleh) dan menu cepat Profil |
| P9 | `ViewPager2` + `FragmentStateAdapter` + 3 Fragment + `DotsIndicator` (`attachTo` setelah adapter) | Tutorial/Onboarding (3 halaman) + tombol Lewati/Mulai + `tutorial_seen` |
| P9 | Tombol info Toolbar membuka tutorial (`MenuProvider`, bukan cara deprecated) | Home toolbar |
| **P10** | `TabLayout` + `ViewPager2` + `TabLayoutMediator` + `FragmentStateAdapter` (`when(position)`) | `PlaceDetailActivity`: tab **Info · Fasilitas · Ulasan** |
| P10 | Ikon & **badge** pada tab (`getOrCreateBadge`, `badge.number`) | Tab Ulasan menampilkan badge jumlah ulasan |
| P10 | Atribut TabLayout (`tabIndicatorFullWidth=false`, `tabSelectedTextColor`, `tabTextColor`, `tabIndicatorColor`, `tabIndicatorHeight`, `tabMode`) | Semua TabLayout, warna sesuai `design.md` |
| P10 | `RecyclerView` + ViewHolder + `RecyclerView.Adapter` + `GridLayoutManager(2)` / `LinearLayoutManager` (vertikal & horizontal) + lambda `onItemClick` | Galeri (grid 2 kolom), paket wisata Home (horizontal), daftar destinasi/kuliner (vertikal), kategori |

**Tidak boleh ada dua cara berbeda untuk hal yang sama** (contoh: semua dialog `MaterialAlertDialogBuilder`; semua pemuat gambar Glide).

---

## 6. Spesifikasi Data Seed (Fase 1)

Semua di `DummyData.kt`. Gambar boleh dari URL `https://picsum.photos/seed/<kata>/800/600` (pola modul P10) atau gambar yang diunduh dari Stitch (lihat 12.3). Koordinat di bawah adalah **perkiraan untuk dummy**, tandai `// TODO verifikasi koordinat`.

### Kategori `PlaceCategory`
`DESTINASI`, `KULINER`, `HOMESTAY`, `OLEH_OLEH`

### Model
```kotlin
data class Place(
    val id: String, val name: String, val category: PlaceCategory,
    val tagline: String, val description: String,
    val priceFrom: Long?, val priceUnit: String?,   // null = gratis/tidak ada
    val rating: Double, val reviewCount: Int,
    val address: String, val latitude: Double, val longitude: Double,
    val imageUrl: String, val badges: List<String>, val facilities: List<String>,
    val openInfo: String, val adminWhatsApp: String, val isPopular: Boolean
)
data class TourPackage(val id: String, val title: String, val subtitle: String,
    val priceFrom: Long, val rating: Double, val reviewCount: Int, val imageUrl: String, val placeId: String)
data class Photo(val id: String, val title: String, val subtitle: String, val category: String, // Destinasi/Kuliner Patin/Homestay/Budaya Desa
    val tag: String, val likes: Int, val views: Int, val imageUrl: String, val placeId: String?)
data class Review(val id: String, val placeId: String, val author: String, val avatarUrl: String,
    val rating: Int, val comment: String, val date: String)
data class UserProfile(val username: String, val displayName: String, val email: String, val phone: String, val avatarUrl: String?)
```

### Data minimal (isi dari grand design)
| id | Nama | Kategori | Catatan |
|---|---|---|---|
| p1 | Ekowisata Tepian Mahligai | DESTINASI | Gazebo terapung, sampan danau, hutan pinus asri; mulai Rp 25.000; rating 4.9 (120 ulasan); populer |
| p2 | Jelajah Puncak Kompe | DESTINASI | Panorama gugusan pulau mini "Raja Ampat-nya Riau"; mulai Rp 50.000; rating 4.8 (95); populer |
| p3 | Sentra Ikan Patin Salai Koto Mesjid | KULINER | Pengasapan tradisional kayu karet; Paket Oleh-Oleh Rp 65.000/kg; badge: Pengasapan Asli, Vacuum Pack Siap Bawa; rating 4.9 |
| p4 | Gulai Patin Salai | KULINER | Ikan asap rempah kuning; Sentra Kuliner |
| p5 | Homestay Rumah Gadang | HOMESTAY | Menginap rumah adat tepi danau |
| p6 | Homestay Danau Asri | HOMESTAY | Bermalam di tepi air; Ekowisata |
| p7 | Kampung 1000 Kolam | DESTINASI | Sentra patin mandiri; edukasi perikanan |
| p8 | Paket Salai Patin Vacuum | OLEH_OLEH | Rp 65.000/kg |
| p9 | Senja Koto Panjang | DESTINASI | Spot foto golden hour danau |

- Minimal **10 foto** galeri (kategori: Destinasi, Kuliner Patin, Homestay, Budaya Desa) dengan judul dari grand design (Puncak Kompe, Tepian Mahligai, Gulai Patin Salai, Homestay Danau Asri, Kampung 1000 Kolam, Senja Koto Panjang). Satu kategori ("Budaya Desa") sengaja dikosongkan untuk menguji **empty state** "Foto Belum Tersedia".
- Minimal **3 paket wisata** ("#PaketWisata Spesial").
- Minimal **5 ulasan** per destinasi populer.
- Minimal **10 istilah** Kamus Budaya Kampar (judul + deskripsi singkat), termasuk filosofi "Tiada Hari Tanpa Ikan" dan "Tiada Rumah Tanpa Kolam".
- Admin WhatsApp (dummy): `6281234567890`.

---

## 7. Spesifikasi Layar

Tata letak visual detail ada di `design.md` Bagian 9. Di sini: **perilaku, id, dan kriteria lulus**.

### 7.1 SplashScreenActivity (`activity_splash_screen`)
- Isi: logo, nama, "Digital Tourism Village", lokasi "Kampung Patin • Kampar, Riau", loading indikator, versi "v1.0.0 • Kemenparekraf ADWI" (teks versi boleh disesuaikan).
- Perilaku: `lifecycleScope.launch { delay(2000) }` lalu arahkan sesuai Bagian 4. Dapat memakai `Theme.SplashScreen` bawaan Android 12+ untuk ikon, tetapi layar kustom tetap tampil.
- Acceptance: tiga skenario (belum login, sudah login, setelah logout) menuju layar yang benar; hanya satu ikon launcher.

### 7.2 TutorialActivity (Onboarding, P9)
- `ViewPager2` (`tutorialViewPager`) + `TutorialFragmentAdapter(activity, listOf(Tutorial1Fragment(), Tutorial2Fragment(), Tutorial3Fragment()))` + `DotsIndicator` (`dotIndicator`), `attachTo()` **setelah** adapter terpasang.
- Isi 3 halaman (latar `tutorial_*` dari `design.md`): (1) "Jelajahi Desa Wisata Koto Mesjid", (2) "Peta & Rute Interaktif", (3) "Galeri & Kuliner Patin". Tiap halaman: logo/ilustrasi (vector `.xml`), judul, deskripsi.
- Halaman 1 & 2: tombol **Lewati** → `requireActivity().finish()` dan menyimpan `tutorial_seen=true`. Halaman 3: tombol **Mulai** (sama).
- Dipanggil dari Splash (sekali) dan dari ikon Info di Home (kapan saja). Jika dibuka dari Home, `finish()` kembali ke Home. Jika dari Splash, lanjut ke `LoginActivity`.
- Acceptance: titik indikator ikut berpindah; Lewati/Mulai menutup dan menyimpan penanda.

### 7.3 LoginActivity & RegisterActivity (P6 + P9)
Login (`activity_login`):
- Kepala: logo + "Desa wisata Koto mesjid" + lokasi, judul "Selamat Datang di Koto Mesjid", subjudul "Surga danau kepulauan, keramba asri & keramahan nagari".
- Kartu form "Masuk Akun": `TextInputLayout` Email/Username (`tilIdentifier`/`etIdentifier`, ikon awal mail), Kata Sandi (`tilPassword`/`etPassword`, ikon awal lock, `endIconMode=password_toggle`), `CheckBox` "Ingat saya" (`cbRemember`), teks "Lupa Password?" (`tvForgot` → dialog), `MaterialButton` "Masuk" (`btnLogin`, ikon arrow_forward `iconGravity=end`), pemisah "atau masuk dengan", dua `MaterialButton` outlined Google & Apple (`btnGoogle`, `btnApple` → Snackbar "Segera hadir di versi berikutnya"), teks "Belum punya akun? Daftar Sekarang" (`tvRegister`), footer "Wisata Resmi Desa" & "Aman & Terenkripsi".
- Validasi: kolom kosong → `til.error`; kata sandi < 6 karakter → error; gagal login → `MaterialAlertDialogBuilder` "Login Gagal / Silahkan coba lagi".
- Sukses: simpan `isLogin=true`, `username`, `remember_me`; `startActivity(BaseActivity)`; `finish()`.
- Fase 1 auth (`LocalAuthRepository`): akun demo `dakhwan` / `dakhwan` + akun hasil Register. Password disimpan hanya sebagai hash SHA-256 di file prefs terpisah `auth_local` (bukan `user_pref`). Pesan jelas bahwa ini sementara sebelum Supabase.

Register (`activity_register`): Toolbar back; field Nama Lengkap (counter 40), Email, Nomor WhatsApp (`inputType=phone`), Password, Konfirmasi Password; tombol "Daftar". Validasi: email valid (`Patterns.EMAIL_ADDRESS`), password sama. Sukses → Snackbar lalu kembali ke Login dengan identifier terisi.

### 7.4 BaseActivity (P7)
- `FrameLayout` `fragment_container` + `BottomNavigationView` `bottom_nav_view` dengan menu `bottom_nav_menu.xml`: `home` (ic_home), `maps` (ic_map), `gallery` (ic_photo_library), `profile` (ic_person). Label: Home, Maps, Gallery, Profile.
- `replaceFragment(HomeFragment())` default; listener `when(it.itemId)` mengembalikan `true`.
- Menu `app:itemIconTint` & `itemTextColor` memakai selector `nav_item_color` (aktif/nonaktif, lihat `design.md`).

### 7.5 HomeFragment / Beranda (`fragment_home`) (P5, P9, P10)
Struktur: `CoordinatorLayout` → `AppBarLayout` (Toolbar transparan di atas header melengkung) → `NestedScrollView` berisi:
1. **Header melengkung** (`bg_header_wave`, model setengah lingkaran, tinggi ≥ 220dp): lencana "Desa Wisata ADWI", lokasi "Kampar, Riau", sapaan **"Halo, {nama}!"** (dari `Prefs`, nilai cadangan "Wisatawan"), deskripsi singkat, kolom pencarian (`bg_rounded_container`, ikon search + tune). Mengetik di pencarian lalu menekan Enter membuka `CategoryActivity` dengan query.
2. **Menu kategori `GridLayout`** (`columnCount=4`): Destinasi, Kuliner, Homestay, Oleh-Oleh. Tiap sel: ikon bundar + label. Klik → `CategoryActivity` (`EXTRA_CATEGORY`).
3. **#PaketWisata Spesial** + "Lihat Semua": `RecyclerView` **horizontal** (`LinearLayoutManager(HORIZONTAL)`) berisi `MaterialCardView` (gambar, lencana "Populer", ikon favorit, rating, judul, deskripsi, "Mulai dari Rp …", tombol "Hubungi Admin" → WhatsApp implicit intent). Klik kartu → `PlaceDetailActivity`.
4. **Destinasi & Kuliner Populer**: `RecyclerView` vertikal (`nestedScrollingEnabled=false`) berisi kartu besar (gambar, kategori+lokasi, rating, nama, deskripsi, badge, harga, tombol "Hubungi Admin"). Chip filter "Semua · Destinasi · Kuliner" di atasnya (`ChipGroup singleSelection`).
5. **Kartu "Kamus Budaya Kampar"** ("Pelajari filosofi *Tiada Hari Tanpa Ikan*") → `CultureActivity`.
- Option Menu (`MenuProvider`, `viewLifecycleOwner`, `Lifecycle.State.RESUMED`): Info (tutorial) `ifRoom`, "Tentang Aplikasi" `never` (dialog).
- Ikon favorit di kartu: toggle disimpan di `Prefs` (set id), Snackbar "Ditambahkan ke favorit — BATAL".
- Acceptance: scroll halaman halus (satu scroll utama), Toolbar menghilang/muncul saat scroll, header melengkung terlihat, semua klik bekerja.

### 7.6 PlaceDetailActivity (`activity_place_detail`) (P4, P5, P10)
- Intent extra `EXTRA_PLACE_ID` (String). Jika tidak ada/tidak ditemukan → Snackbar + `finish()`.
- `CoordinatorLayout`: `AppBarLayout` berisi Toolbar (back, menu Bagikan & Favorit) → gambar sampul → judul, lokasi, rating, harga → `TabLayout` (`tab_layout`) + `ViewPager2` (`view_pager`).
- Tab (via `DetailTabsAdapter`, `getItemCount()=3`, `when(position)`): **Info** (deskripsi, jam buka, lencana), **Fasilitas** (grid chip/ikon), **Ulasan** (`ListView` + `ReviewAdapter`). Ikon di tiap tab; **badge angka** pada tab Ulasan = jumlah ulasan.
- Bar aksi bawah (`MaterialCardView`/panel): tombol "Rute / Directions" (implicit `geo:` intent, fallback `https://www.google.com/maps/dir/?api=1&destination=lat,lng`), tombol "Hubungi Admin" (WhatsApp).
- Lifecycle logging (P4) dan `onResume` memperbarui ikon favorit.

### 7.7 MapsFragment / Digital Maps (`fragment_maps`)
- **Pustaka peta: Google Maps SDK for Android** (`SupportMapFragment`, ditanam di layout lewat `FragmentContainerView` dengan `android:name="com.google.android.gms.maps.SupportMapFragment"`; ambil peta dengan `getMapAsync`). Di dalam Fragment tab, gunakan `childFragmentManager`.
- **API key:** simpan `MAPS_API_KEY` di `local.properties` (jangan di-commit, tambahkan ke `.gitignore`), lalu injeksikan ke manifest lewat `manifestPlaceholders` di `build.gradle.kts` (atau Secrets Gradle Plugin). Manifest: `<meta-data android:name="com.google.android.geo.API_KEY" android:value="${MAPS_API_KEY}" />` di dalam `<application>`. Jika key kosong, tampilkan state error "Peta belum dikonfigurasi" (bukan crash) dan beri komentar `// TODO isi MAPS_API_KEY`.
- Gaya peta: terapkan `MapStyleOptions` kustom (`res/raw/map_style.json`) agar mendekati grand design: air `#B2DFDB` (secondary_100), area hijau/taman `#C8E6C9` (primary_100), jalan putih-abu, label POI dikurangi.
- Kontrol bawaan dimatikan (`uiSettings.isZoomControlsEnabled=false`, `isMyLocationButtonEnabled=false`, `isMapToolbarEnabled=false`); tombol zoom +/−, my_location, dan layers memakai tombol bulat milik layout sendiri (`animateCamera(CameraUpdateFactory.zoomIn()/zoomOut())`). Tombol layers mengganti `mapType` NORMAL ↔ SATELLITE/HYBRID.
- Marker: `googleMap.addMarker(...)` dengan `BitmapDescriptor` dari vector ikon kategori (konversi `Drawable` → `Bitmap` di `util/MapIcons.kt`), `marker.tag = place.id`; `setOnMarkerClickListener` menampilkan kartu info; `setOnMapClickListener` menyembunyikan kartu.
- Lokasi pengguna: izin `ACCESS_FINE/COARSE_LOCATION` diminta saat tombol my_location ditekan (`registerForActivityResult(RequestPermission())`); jika ditolak, peta tetap berfungsi dan jarak disembunyikan. Hitung jarak dengan `Location.distanceBetween`.
- Layout: peta penuh layar; di atasnya (Overlay di `ConstraintLayout`): kolom pencarian (`bg_rounded_container`, ikon search, mic nonaktif), `HorizontalScrollView` + `ChipGroup singleSelection` (Semua, Wisata, Patin Center, Homestay), tombol kontrol melayang (zoom +/−, layers nonaktif, my_location), **kartu info bawah** (`MaterialCardView`) yang muncul saat marker diklik: lencana "Populer", ikon bookmark, nama, kategori & jarak ("1,2 km dari Anda" jika lokasi tersedia, jika tidak tampilkan alamat), rating, status buka, tombol **Rute / Directions** (`btnRoute`) dan **Detail** (`btnDetail` → `PlaceDetailActivity`).
- Marker: satu per `Place`, ikon sesuai kategori (landscape, set_meal, deck, cabin) berwarna sesuai `design.md`. Chip memfilter marker. Pusat awal: rata-rata koordinat tempat, zoom 13.
- `SupportMapFragment` mengelola siklus hidupnya sendiri. Simpan referensi `GoogleMap` hanya di dalam `onViewCreated` hingga `onDestroyView` dan kosongkan di `onDestroyView()` (hindari kebocoran/binding null).
- Acceptance: peta tampil, marker bisa diklik, kartu muncul/hilang, chip memfilter, tombol rute membuka aplikasi peta.

### 7.8 GalleryFragment / Galeri (`fragment_gallery`) (P9, P10)
- Toolbar "Galeri Wisata" (menu: search, share), kepala "Pesona Kampar / Galeri Wisata", lencana "{N} Foto Visual" dan "Desa Wisata Koto Mesjid" (terverifikasi).
- `ChipGroup` filter horizontal: Semua, Destinasi, Kuliner Patin, Homestay, Budaya Desa.
- `RecyclerView` **grid 2 kolom** (`GridLayoutManager(requireContext(), 2)`), item `item_photo.xml` (`MaterialCardView`: gambar, lencana tag di kiri atas, ikon fullscreen, judul, subjudul, ikon lokasi/tag, jumlah favorit, jumlah dilihat). Klik → `PhotoDetailActivity` (`EXTRA_PHOTO_ID`).
- **Empty state** ketika filter menghasilkan 0 item: ikon `filter_vintage`, "Foto Belum Tersedia", "Kategori ini sedang dalam pembaruan dokumentasi oleh pengelola desa."
- **CTA** di akhir daftar: kartu "Punya Foto Keren? Bagikan momen Anda di Desa Koto Mesjid" + tombol "Unggah" → Snackbar "Unggah foto tersedia setelah integrasi Supabase" (Fase 1).
- `PhotoDetailActivity`: gambar penuh, judul, deskripsi singkat, tombol **Bagikan Foto** (`ACTION_SEND`) dan **Unduh** (Fase 1: Snackbar "Segera hadir"), tombol close/back.
- Item grid memakai tinggi gambar tetap (140dp) atau rasio seragam; `ellipsize=end maxLines=2` (pola P10).

### 7.9 ProfileFragment (`fragment_profile`) (P4, P6, P9)
- Header hijau melengkung (`bg_header_wave` atau `rounded-b 36dp`), tombol edit, avatar bulat 96dp berborder putih dengan lencana terverifikasi, nama (Syne bold), "Wisatawan Terverifikasi • Riau".
- **Kartu Informasi Akun** (`MaterialCardView`, tumpang tindih header -32dp): Username (+ ikon salin → clipboard + Snackbar), Password `••••••••` (+ tombol "Ubah" → dialog ubah password), Email Terdaftar (ikon centang), Nomor WhatsApp (+ ikon chat → WhatsApp implicit intent).
- **Tombol utama** "Hubungi Layanan Desa" (WhatsApp; ASUMSI menggantikan label "Cek Tiket Wisata" karena tiket di luar cakupan).
- **Aktivitas & Preferensi** (baris menu `MaterialCardView`): Destinasi Disimpan → `SavedPlacesActivity` (`ListView` + custom adapter), Pusat Bantuan Desa → `HelpActivity`/`WebViewActivity`, Bahasa Aplikasi (dialog pilihan ID/EN; EN nonaktif "Segera hadir").
- **Keluar dari Akun** (merah, `error`) → `MaterialAlertDialogBuilder` → clear prefs → Login.
- Tombol edit membuka `EditProfileActivity` lewat `registerForActivityResult`; hasil `RESULT_OK` memperbarui nama/telepon di layar.
- Versi aplikasi di bawah: "Pesona Koto Mesjid v1.0.0 • Desa Wisata Ramah Lingkungan".
- Data profil dibaca dari `ProfileRepository` (Fase 1: SharedPreferences) di `onResume()`.

### 7.10 Layar pendukung
- **CategoryActivity** (P5, P10): Toolbar judul kategori, `ChipGroup` sort/filter, `RecyclerView` vertikal `item_place_card`. Mendukung query pencarian.
- **EditProfileActivity** (P9): `TextInputLayout` Nama (counter 40), Email (`clear_text`), WhatsApp, tombol Simpan (`MaterialButton`); kembalikan hasil lewat `setResult`.
- **SavedPlacesActivity** (P7): `ListView` + `SavedPlaceAdapter` (custom adapter + Glide), klik → Detail; empty state jika kosong.
- **HelpActivity** (P7): `ListView` + `ArrayAdapter` (FAQ judul), klik → dialog jawaban; tombol "Hubungi Pokdarwis" (`ACTION_DIAL`/WhatsApp).
- **CultureActivity** (P7): `ListView` + `SimpleAdapter` (`title`,`desc`) Kamus Budaya Kampar; item bertanda "Baca selengkapnya" membuka `WebViewActivity`.
- **WebViewActivity** (P5): Toolbar + `WebView`, `WebViewClient()`, `javaScriptEnabled=true`, toolbar hide/show saat scroll via `setOnScrollChangeListener` dan `appBar.setExpanded()`; judul diterima lewat `EXTRA_TITLE`, URL lewat `EXTRA_URL`.

---

## 8. Data Layer & Rencana Supabase

### 8.1 Fase 1 (sekarang): lokal
```kotlin
interface PlaceRepository {
    fun getAll(): List<Place>
    fun getById(id: String): Place?
    fun getByCategory(c: PlaceCategory): List<Place>
    fun search(query: String): List<Place>
    fun getPackages(): List<TourPackage>
    fun getReviews(placeId: String): List<Review>
}
interface PhotoRepository { fun getAll(): List<Photo>; fun getByCategory(c: String): List<Photo>; fun getById(id: String): Photo? }
interface AuthRepository { fun login(id: String, pw: String): Result<UserProfile>; fun register(...): Result<UserProfile>; fun logout() }
interface ProfileRepository { fun get(): UserProfile; fun update(p: UserProfile) }
```
Implementasi `Local*Repository` membaca `DummyData` dan `Prefs`. UI hanya mengenal interface (diakses lewat objek sederhana `ServiceLocator` atau properti `by lazy`; **tanpa framework DI**).

Jika Fase 1 sudah selesai dan operasi data butuh jaringan nantinya, UI memakai `lifecycleScope.launch` + `try/catch` + indikator loading; siapkan state **loading / empty / error** (lihat `design.md` Bagian 8.9) sejak sekarang meski data lokal.

### 8.2 Fase 2 (setelah modul Supabase, JANGAN dikerjakan sekarang)
Ganti implementasi tanpa mengubah UI. Rancangan skema (PostgreSQL):
```sql
create table profiles (
  id uuid primary key references auth.users on delete cascade,
  username text unique not null, full_name text, phone text, avatar_url text,
  created_at timestamptz default now());
create table places (
  id uuid primary key default gen_random_uuid(),
  name text not null, category text not null check (category in ('DESTINASI','KULINER','HOMESTAY','OLEH_OLEH')),
  tagline text, description text, price_from bigint, price_unit text,
  rating numeric(2,1) default 0, review_count int default 0,
  address text, latitude double precision, longitude double precision,
  image_url text, badges text[] default '{}', facilities text[] default '{}',
  open_info text, admin_whatsapp text, is_popular boolean default false,
  created_at timestamptz default now());
create table tour_packages (id uuid primary key default gen_random_uuid(),
  place_id uuid references places on delete set null, title text, subtitle text,
  price_from bigint, rating numeric(2,1), review_count int, image_url text);
create table photos (id uuid primary key default gen_random_uuid(),
  place_id uuid references places on delete set null, title text, subtitle text,
  category text, tag text, likes int default 0, views int default 0, image_url text,
  uploaded_by uuid references profiles, status text default 'approved');
create table reviews (id uuid primary key default gen_random_uuid(),
  place_id uuid references places on delete cascade, user_id uuid references profiles,
  rating int check (rating between 1 and 5), comment text, created_at timestamptz default now());
create table favorites (user_id uuid references profiles on delete cascade,
  place_id uuid references places on delete cascade, primary key (user_id, place_id));
```
- RLS aktif semua tabel. `places`, `tour_packages`, `photos(status='approved')`: baca publik. `profiles`, `favorites`: hanya pemilik. `reviews`: baca publik, tulis oleh pengguna login. Storage bucket `photos` (publik baca; unggah oleh pengguna login ke folder `uid/`).
- Auth: email+password lewat Supabase Auth; Google OAuth opsional. Kunci `SUPABASE_URL` & `SUPABASE_ANON_KEY` di `local.properties` dan `BuildConfig` (**jangan di-commit**).
- Klien: ikuti instruksi modul Supabase ketika diberikan. Sebelum itu, **tidak ada dependency Supabase** di project.

---

## 9. SharedPreferences (`user_pref`)
| Key | Tipe | Keterangan |
|---|---|---|
| `isLogin` | Boolean | status login (cek di Splash) |
| `username` | String | nama pengguna |
| `display_name`, `email`, `phone`, `avatar_url` | String | data profil Fase 1 |
| `remember_me` | Boolean | "Ingat saya" |
| `tutorial_seen` | Boolean | **tidak** dihapus saat logout |
| `lang` | String | `id` |
| `favorites` | StringSet | id tempat favorit |
Logout: hapus semua kecuali `tutorial_seen`. Wrapper `Prefs(context)` memegang semua akses; di Fragment pakai `requireContext()`.

---

## 10. AndroidManifest & Izin
```xml
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />
<!-- Lokasi bersifat opsional untuk "jarak dari Anda" dan tombol my_location -->
<uses-permission android:name="android.permission.ACCESS_COARSE_LOCATION" />
<uses-permission android:name="android.permission.ACCESS_FINE_LOCATION" />

<queries>
    <intent><action android:name="android.intent.action.VIEW" /><data android:scheme="https" /></intent>
    <intent><action android:name="android.intent.action.VIEW" /><data android:scheme="geo" /></intent>
    <intent><action android:name="android.intent.action.DIAL" /></intent>
    <intent><action android:name="android.intent.action.SEND" /><data android:mimeType="text/plain" /></intent>
</queries>
```
- Di dalam `<application>` tambahkan kunci Google Maps (nilai dari `local.properties`, lihat 7.7):
```xml
<meta-data android:name="com.google.android.geo.API_KEY" android:value="${MAPS_API_KEY}" />
```
```kotlin
// build.gradle.kts (Module: app), di dalam android { defaultConfig { ... } }
val props = java.util.Properties().apply {
    rootProject.file("local.properties").takeIf { it.exists() }?.inputStream()?.use { load(it) }
}
manifestPlaceholders["MAPS_API_KEY"] = props.getProperty("MAPS_API_KEY", "")
```
- `SplashScreenActivity` memiliki `MAIN/LAUNCHER`; Activity lain `exported="false"`.
- Semua `startActivity` implicit dibungkus `try/catch (e: ActivityNotFoundException)` lalu Snackbar.
- Tanpa izin lokasi (ditolak): fitur tetap jalan, jarak disembunyikan.
- `android:usesCleartextTraffic` tetap `false`; semua URL HTTPS.

---

## 11. Roadmap Milestone (kerjakan berurutan)

| # | Milestone | Isi | Acceptance (harus lulus sebelum lanjut) |
|---|---|---|---|
| M0 | Fondasi | Dependency, `strings/colors/themes/fonts` dari `design.md`, ikon vector, struktur package, `Prefs`, `DummyData`, interface Repository | Build hijau; app terbuka dengan tema hijau |
| M1 | Splash + Tutorial | `SplashScreenActivity`, `TutorialActivity` (ViewPager2 + DotsIndicator + Lewati/Mulai + `tutorial_seen`) | Skenario Splash benar; titik indikator berpindah |
| M2 | Auth | `LoginActivity`, `RegisterActivity`, validasi, dialog, `isLogin` | Login demo berhasil; app dibuka ulang langsung ke Home; gagal login tampil dialog |
| M3 | BaseActivity + Tab kosong | Bottom Nav 4 tab, `replaceFragment`, Toolbar per tab | Tab berpindah, back keluar aplikasi, tanpa jarak kosong di bawah nav |
| M4 | Home | Header melengkung, pencarian, GridLayout kategori, RecyclerView paket (horizontal) & populer, Kamus Budaya, Option Menu | Semua bagian 7.5 jalan; scroll toolbar jalan |
| M5 | Detail + Kategori | `PlaceDetailActivity` + TabLayout/ViewPager2/badge, `ReviewAdapter` (ListView), `CategoryActivity`, intent implicit | Tab Info/Fasilitas/Ulasan; badge tampil; WhatsApp & Rute terbuka |
| M6 | Gallery | Chip filter, grid 2 kolom, empty state, CTA, `PhotoDetailActivity` | Filter bekerja, empty state muncul di "Budaya Desa" |
| M7 | Maps | Google Maps SDK + API key, gaya peta, marker, chip filter, kartu info, tombol rute, izin lokasi opsional | Marker klik → kartu; rute membuka aplikasi peta |
| M8 | Profile | Header, kartu akun, menu, dialog, `registerForActivityResult` edit profil, favorit, Logout | Logout kembali ke Login dan data bersih; edit profil memperbarui layar |
| M9 | Pendukung & Polish | `CultureActivity` (SimpleAdapter), `HelpActivity`, `WebViewActivity`, `SavedPlacesActivity` (custom adapter), lifecycle log, empty/loading/error state, a11y | Checklist Bagian 5 & 12 terpenuhi |
| M10 | (Nanti) Supabase | Ganti `Local*Repository` | Di luar cakupan sekarang |

Setiap milestone diakhiri dengan ringkasan singkat: file dibuat/diubah, apa yang diuji, hal yang diasumsikan.

---

## 12. Definition of Done

### 12.1 Fungsional
- [ ] Alur Splash → (Tutorial) → Login/Register → Home → Maps → Gallery → Profile berjalan tanpa crash di emulator dan HP.
- [ ] Semua baris tabel Bagian 5 dapat ditunjuk di kode.
- [ ] Rotasi layar tidak membuat crash (data penting tidak hilang; minimal tidak force close).
- [ ] Back dari tab keluar aplikasi; back dari Activity non-tab kembali ke layar sebelumnya.
- [ ] Tidak ada `findViewById`, `startActivityForResult`, `setHasOptionsMenu`, `onCreateOptionsMenu` (cara lama), Kotlin synthetics, atau `LiveData/ViewModel` kecuali dibutuhkan (opsional, jangan menambah kerumitan).

### 12.2 Tampilan
- [ ] Warna & font hanya dari `design.md`; tidak ada hex langsung di layout.
- [ ] Semua layar punya status loading/empty/error yang konsisten bila relevan.
- [ ] Target sentuh ≥ 48dp; `contentDescription` pada ikon/gambar bermakna; kontras teks memenuhi AA.

### 12.3 Aset
- Gambar dari Stitch (`mcp.txt`, project ID `17365675394830887181`) boleh diunduh dengan `curl -L` bila agen punya akses jaringan; simpan ke `res/drawable-nodpi/` atau pakai URL langsung dengan Glide. Jika tidak ada akses, gunakan `picsum.photos` dengan seed (pola modul P10).
- Ikon launcher: logo "Pesona Koto Mesjid" (gunung + danau + ikan patin dalam kotak hijau membulat). Jika berkas logo belum ada, buat adaptive icon placeholder (latar `#2E7D32`, foreground vector ikan/gunung sederhana) dan beri `// TODO ganti logo asli`.

### 12.4 Kualitas
- Fungsi pembantu intent implicit di `IntentHelper` (satu tempat).
- Teks Indonesia konsisten, tidak ada string "lorem ipsum".
- Pesan commit per milestone.

---

## 13. Troubleshooting Cepat (dari modul)
| Gejala | Solusi |
|---|---|
| `ActivityXBinding`/`FragmentXBinding` merah | Cek nama layout, `viewBinding=true`, Sync, Rebuild Project |
| `GridLayout`/`ViewPager2`/`DotsIndicator`/`RecyclerView` merah | Dependency belum ada / belum Sync |
| Gambar kosong | Izin `INTERNET`, Glide belum Sync, tidak ada internet |
| Aplikasi berhenti setelah ganti tab ("binding null") | Binding diakses setelah `onDestroyView()` |
| Titik indikator tidak muncul | `attachTo()` dipanggil sebelum adapter dipasang |
| Tab tidak muncul / crash "Posisi tidak valid" | `.attach()` sebelum adapter / `getItemCount()` ≠ jumlah `when` |
| RecyclerView kosong tanpa error | `layoutManager` atau `adapter` belum dipasang |
| Lengkungan header tidak tampak | Toolbar belum `transparent`; tinggi view < 220dp (model setengah lingkaran) |
| Jarak kosong di bawah Bottom Nav | Insets bottom belum diset `0` |
| Tombol GridLayout tidak sama lebar | Lupa `layout_columnWeight="1"` + `layout_gravity="fill_horizontal"` |
| Peta abu-abu/kosong, Logcat "Authorization failure" | `MAPS_API_KEY` salah/kosong, Maps SDK for Android belum diaktifkan di Google Cloud, atau pembatasan key (package name + SHA-1) tidak cocok |
| `SupportMapFragment` crash di Fragment | Pakai `childFragmentManager`, bukan `supportFragmentManager` |

---

## 14. Asumsi yang Dibuat (boleh diubah pengguna)
1. Peta memakai **Google Maps SDK for Android** (permintaan pengguna). Pengguna harus membuat API key di Google Cloud Console (aktifkan *Maps SDK for Android*, batasi key dengan package name + SHA-1 debug) dan mengisinya di `local.properties`. Modul belum membahas Maps SDK, jadi bagian ini mengikuti dokumentasi resmi Google.
2. 4 tab bawah: Home, Maps, Gallery, Profile (dari grand design), menggantikan Home/Message/More dari modul P7. Pola `replaceFragment` identik.
3. "Cek Tiket Wisata" di desain diganti "Hubungi Layanan Desa" (WhatsApp) agar tidak ada fitur tiket palsu.
4. Login Google/Apple hanya tampilan (Snackbar "Segera hadir") sampai Supabase.
5. Layar Daftar, Tutorial, Detail, Edit Profil, Kategori, Bantuan, Kamus Budaya, WebView ditambahkan agar semua materi modul terpakai, dengan gaya visual mengikuti grand design.
6. Koordinat, harga, dan ulasan adalah data dummy sampai diganti data resmi desa.
7. Hanya mode terang; hanya Bahasa Indonesia.
