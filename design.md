# design.md: Design System Pesona Desa Wisata Koto Mesjid

> Dibaca bersama `system.md`. **Warna dan font di dokumen ini TIDAK BOLEH diubah.**
> Sumber: Grand Design (palet, tipografi, 8 layar) + kode Stitch (token Material 3, radius, spasi).
> Implementasi: Android XML Views, tema `Theme.MaterialComponents.Light.NoActionBar`, hanya mode terang.

---

## 1. Prinsip Visual

1. **Alam & air**: hijau hutan + hijau kebiruan danau; banyak foto lanskap dan ikan patin.
2. **Ramah & hangat**: sudut sangat membulat (kartu 28dp, tombol pill), bayangan lembut.
3. **Jelas & ringkas**: satu aksi utama per layar, hierarki lewat ukuran font Syne vs Inter.
4. **Konsisten**: layar baru (Daftar, Detail, Kategori, dll.) dibuat dari komponen yang sama dengan layar grand design.
5. Judul/branding memakai **Syne**, isi/label memakai **Inter**.

Tagline: *Jelajahi · Nikmati · Lestarikan*

---

## 2. Warna (FIX)

### 2.1 Palet merek (dari grand design)
| Peran | Hex | Pemakaian |
|---|---|---|
| **Primary** | `#2E7D32` | Toolbar/hero, tombol utama, tab/nav aktif, indikator |
| **Secondary** | `#00897B` | Aksen air/danau, lencana sekunder, ikon kategori "Wisata Air" |
| **Neutral** | `#1F2937` | Teks utama gelap, judul, ikon netral |

Turunan nuansa (dihitung dari palet, dipakai untuk hover/lencana/latar lembut):
| Token | Hex |
|---|---|
| primary_900 | `#1B5E20` |
| primary_strong (aksen teks/pressed, dari Stitch `primary`) | `#0D631B` |
| primary_500 | `#43A047` |
| primary_300 | `#81C784` |
| primary_100 | `#C8E6C9` |
| primary_50 | `#E8F5E9` |
| secondary_700 | `#00695C` |
| secondary_100 | `#B2DFDB` |
| neutral_700 | `#374151` |
| neutral_500 | `#6B7280` |
| neutral_300 | `#D1D5DB` |
| neutral_100 | `#F3F4F6` |

### 2.2 Token permukaan & status (dari Stitch)
| Token | Hex | Pemakaian |
|---|---|---|
| surface / background | `#F8F9FF` | Latar halaman |
| surface_container_lowest | `#FFFFFF` | Kartu, kolom input |
| surface_container_low | `#EFF4FF` | Baris info dalam kartu, chip nonaktif |
| surface_container | `#E6EEFF` | Pemisah/permukaan sekunder |
| surface_container_high | `#DEE9FC` | Chip nonaktif tertekan |
| on_surface | `#121C2A` | Teks isi |
| on_surface_variant | `#40493D` | Teks sekunder/label |
| outline | `#707A6C` | Garis tepi kolom input |
| outline_variant | `#BFCABA` | Garis pemisah tipis |
| secondary_container | `#91F78E` | Lencana terverifikasi, highlight |
| on_secondary_container | `#00731E` | Teks pada secondary_container |
| on_primary_container | `#CBFFC2` | Teks sekunder di atas hijau |
| on_primary | `#FFFFFF` | Teks/ikon di atas hijau |
| error | `#BA1A1A` | Logout, validasi error |
| error_container | `#FFDAD6` | Latar tombol keluar |
| on_error_container | `#93000A` | Teks di atas error_container |
| star | `#F9A825` | Ikon bintang rating (ASUMSI, tidak ada di desain; satu-satunya warna di luar palet) |
| scrim | `#66000000` | Overlay gambar (gradient bawah foto) |

### 2.3 Warna Tutorial (modul P9, disesuaikan tema)
`tutorial_blue #64B5F6` → ganti menjadi **`tutorial_green_dark #2E7D32`**, `tutorial_green #AED581` → **`#81C784`**, `tutorial_teal #4DB6AC` → **`#00897B`**. Tiga halaman tutorial memakai ketiga warna ini berturut-turut. Teks di atasnya putih. Titik DotsIndicator: `dotsColor=#66FFFFFF`, `selectedDotColor=#FFFFFF`, `progressMode=false`.

### 2.4 `res/values/colors.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <!-- Brand (FIX) -->
    <color name="primary">#2E7D32</color>
    <color name="secondary">#00897B</color>
    <color name="neutral">#1F2937</color>

    <color name="primary_900">#1B5E20</color>
    <color name="primary_strong">#0D631B</color>
    <color name="primary_500">#43A047</color>
    <color name="primary_300">#81C784</color>
    <color name="primary_100">#C8E6C9</color>
    <color name="primary_50">#E8F5E9</color>
    <color name="secondary_700">#00695C</color>
    <color name="secondary_100">#B2DFDB</color>
    <color name="neutral_700">#374151</color>
    <color name="neutral_500">#6B7280</color>
    <color name="neutral_300">#D1D5DB</color>
    <color name="neutral_100">#F3F4F6</color>

    <!-- Surface & text -->
    <color name="surface">#F8F9FF</color>
    <color name="surface_lowest">#FFFFFF</color>
    <color name="surface_low">#EFF4FF</color>
    <color name="surface_container">#E6EEFF</color>
    <color name="surface_high">#DEE9FC</color>
    <color name="on_surface">#121C2A</color>
    <color name="on_surface_variant">#40493D</color>
    <color name="outline">#707A6C</color>
    <color name="outline_variant">#BFCABA</color>
    <color name="on_primary">#FFFFFF</color>
    <color name="on_primary_container">#CBFFC2</color>
    <color name="secondary_container">#91F78E</color>
    <color name="on_secondary_container">#00731E</color>

    <!-- Status -->
    <color name="error">#BA1A1A</color>
    <color name="error_container">#FFDAD6</color>
    <color name="on_error_container">#93000A</color>
    <color name="star">#F9A825</color>
    <color name="scrim">#66000000</color>
    <color name="white">#FFFFFF</color>
    <color name="black">#000000</color>

    <!-- Tutorial (P9) -->
    <color name="tutorial_blue">#2E7D32</color>
    <color name="tutorial_green">#81C784</color>
    <color name="tutorial_teal">#00897B</color>
    <color name="abu_gelap">#5F6368</color>
    <color name="dot_selected">#FFFFFF</color>
</resources>
```
> Nama `tutorial_blue` dipertahankan agar cocok dengan kode modul; nilainya sudah tema hijau.

### 2.5 Selector warna
`res/color/nav_item_color.xml`: aktif `@color/primary`, nonaktif `@color/neutral_500`.
`res/color/tab_icon_selector.xml`: `state_selected=true` → `@color/primary`, default → `@color/neutral_500`.
`res/color/chip_bg_selector.xml`: `state_checked=true` → `@color/primary`, default → `@color/surface_low`.
`res/color/chip_text_selector.xml`: checked → `@color/on_primary`, default → `@color/on_surface_variant`.

---

## 3. Tipografi (FIX)

| Font | Peran | Bobot |
|---|---|---|
| **Syne** | Judul layar, nama aplikasi, nama pengguna, judul kartu/seksi, angka harga besar | Semibold (600), Bold (700), ExtraBold (800) untuk splash |
| **Inter** | Isi, label, tombol, input, nav, caption | Regular (400), Medium (500), Semibold (600), Bold (700) |

### 3.1 Cara memasang font
Gunakan **Downloadable Fonts** (Android Studio: klik kanan `res` → New → Android Resource File → type *Font*, atau di XML Design → pilih font → *More Fonts* → Inter & Syne), atau tambahkan berkas `.ttf` ke `res/font/` bila tersedia. Nama berkas:
`inter_regular.ttf`, `inter_medium.ttf`, `inter_semibold.ttf`, `inter_bold.ttf`, `syne_semibold.ttf`, `syne_bold.ttf`, `syne_extrabold.ttf`.
Buat `res/font/inter.xml` dan `res/font/syne.xml` (font-family dengan `android:fontStyle`/`android:fontWeight`) agar `textStyle` bekerja. Jika font tidak bisa diunduh saat build, fallback ke `sans-serif`, tetapi jangan mengganti jenis font secara permanen.

### 3.2 Skala teks (dari token Stitch)
| Style | Font | Ukuran/Line | Bobot | Letter-spacing | Dipakai |
|---|---|---|---|---|---|
| `Display` | Syne | 40sp/48 | 700–800 | -0.02em | Splash nama app |
| `HeadlineLg` | Syne | 32sp/40 | 700 | -0.01em | Judul besar tablet (tidak wajib) |
| `HeadlineLgMobile` | Syne | 26sp/34 | 700 | -0.01em | Sapaan "Halo, Wisatawan!", judul Login |
| `HeadlineMd` | Syne | 22sp/28 | 600–700 | 0 | Nama pengguna, judul Detail |
| `HeadlineSm` | Syne | 18sp/24 | 600–700 | 0 | Judul kartu/seksi, judul Toolbar |
| `BodyLg` | Inter | 16sp/24 | 400 | 0.01em | Teks isi, isi kolom input |
| `BodyMd` | Inter | 14sp/20 | 400 | 0.015em | Deskripsi kartu |
| `BodySm` | Inter | 12sp/16 | 400 | 0.02em | Caption, versi |
| `LabelLg` | Inter | 14sp/20 | 600 | 0.01em | Tombol, nilai baris info |
| `LabelMd` | Inter | 12sp/16 | 500 | 0.03em | Chip, label bawah nav |
| `LabelSm` | Inter | 11sp/14 | 500 | 0.04em | Lencana, label kecil huruf kapital |

### 3.3 `res/values/styles.xml` (TextAppearance)
```xml
<style name="TextAppearance.Pesona.Display" parent="TextAppearance.MaterialComponents.Headline4">
    <item name="android:fontFamily">@font/syne</item>
    <item name="android:textSize">40sp</item>
    <item name="android:textStyle">bold</item>
    <item name="android:letterSpacing">-0.02</item>
    <item name="android:textColor">@color/on_surface</item>
</style>
<style name="TextAppearance.Pesona.HeadlineMobile" parent="TextAppearance.MaterialComponents.Headline5">
    <item name="android:fontFamily">@font/syne</item>
    <item name="android:textSize">26sp</item>
    <item name="android:textStyle">bold</item>
    <item name="android:textColor">@color/on_surface</item>
</style>
<style name="TextAppearance.Pesona.HeadlineMd" parent="TextAppearance.MaterialComponents.Headline6">
    <item name="android:fontFamily">@font/syne</item>
    <item name="android:textSize">22sp</item>
    <item name="android:textStyle">bold</item>
</style>
<style name="TextAppearance.Pesona.HeadlineSm" parent="TextAppearance.MaterialComponents.Subtitle1">
    <item name="android:fontFamily">@font/syne</item>
    <item name="android:textSize">18sp</item>
    <item name="android:textStyle">bold</item>
</style>
<style name="TextAppearance.Pesona.BodyLg" parent="TextAppearance.MaterialComponents.Body1">
    <item name="android:fontFamily">@font/inter</item>
    <item name="android:textSize">16sp</item>
    <item name="android:textColor">@color/on_surface</item>
</style>
<style name="TextAppearance.Pesona.BodyMd" parent="TextAppearance.MaterialComponents.Body2">
    <item name="android:fontFamily">@font/inter</item>
    <item name="android:textSize">14sp</item>
    <item name="android:textColor">@color/on_surface_variant</item>
</style>
<style name="TextAppearance.Pesona.BodySm" parent="TextAppearance.MaterialComponents.Caption">
    <item name="android:fontFamily">@font/inter</item>
    <item name="android:textSize">12sp</item>
    <item name="android:textColor">@color/on_surface_variant</item>
</style>
<style name="TextAppearance.Pesona.LabelLg" parent="TextAppearance.MaterialComponents.Button">
    <item name="android:fontFamily">@font/inter</item>
    <item name="android:textSize">14sp</item>
    <item name="android:textStyle">bold</item>
    <item name="android:textAllCaps">false</item>
</style>
<style name="TextAppearance.Pesona.LabelMd" parent="TextAppearance.MaterialComponents.Caption">
    <item name="android:fontFamily">@font/inter</item>
    <item name="android:textSize">12sp</item>
</style>
<style name="TextAppearance.Pesona.LabelSm" parent="TextAppearance.MaterialComponents.Overline">
    <item name="android:fontFamily">@font/inter</item>
    <item name="android:textSize">11sp</item>
    <item name="android:textStyle">bold</item>
    <item name="android:letterSpacing">0.04</item>
</style>
```
Aturan: **setiap `TextView` memakai `android:textAppearance="@style/TextAppearance.Pesona.*"`**. Jangan menulis `textSize`/`fontFamily` langsung di layout kecuali override tunggal yang beralasan.

---

## 4. Tema (`res/values/themes.xml`)
```xml
<style name="Base.Theme.PesonaKotoMesjid" parent="Theme.MaterialComponents.Light.NoActionBar">
    <item name="colorPrimary">@color/primary</item>
    <item name="colorPrimaryVariant">@color/primary_900</item>
    <item name="colorOnPrimary">@color/on_primary</item>
    <item name="colorSecondary">@color/secondary</item>
    <item name="colorSecondaryVariant">@color/secondary_700</item>
    <item name="colorOnSecondary">@color/white</item>
    <item name="android:colorBackground">@color/surface</item>
    <item name="colorSurface">@color/surface_lowest</item>
    <item name="colorOnSurface">@color/on_surface</item>
    <item name="colorError">@color/error</item>
    <item name="android:statusBarColor">@color/primary</item>
    <item name="android:windowLightStatusBar">false</item>
    <item name="android:textColorPrimary">@color/on_surface</item>
    <item name="android:fontFamily">@font/inter</item>
    <item name="textInputStyle">@style/Widget.Pesona.TextInputLayout</item>
    <item name="materialButtonStyle">@style/Widget.Pesona.Button</item>
    <item name="bottomNavigationStyle">@style/Widget.Pesona.BottomNav</item>
    <item name="chipStyle">@style/Widget.Pesona.Chip</item>
    <item name="tabStyle">@style/Widget.Pesona.Tab</item>
    <item name="materialCardViewStyle">@style/Widget.Pesona.Card</item>
</style>
<style name="Theme.PesonaKotoMesjid" parent="Base.Theme.PesonaKotoMesjid" />
```
Splash/Hero berlatar hijau: status bar putih-ikon (`windowLightStatusBar=false`). Layar dengan latar terang penuh tanpa hero (mis. Gallery) tetap memakai Toolbar hijau sehingga status bar hijau konsisten.

---

## 5. Bentuk, Spasi, Elevasi

### 5.1 Radius
| Elemen | Radius |
|---|---|
| Kartu besar / panel (Informasi Akun, kartu populer, kartu peta) | **28dp** |
| Kartu item (galeri, paket wisata) | 20dp |
| Baris info dalam kartu, kolom input | 16dp |
| Chip, tombol, lencana, kolom pencarian | **pill (50%)** |
| Hero bawah melengkung (Profile) | 36dp (sudut bawah) |
| Gambar dalam kartu | ikut kartu (clip) |
| Avatar | bulat |
| Ikon launcher | squircle ±22% |

Kolom `EditText` biasa (modul P9): `bg_rounded_container` radius 16dp, stroke 1dp `@color/outline_variant`, solid `@color/surface_lowest`, padding 14dp. (Modul memakai 8dp sebagai contoh; **desain memakai 16dp**.)

### 5.2 Spasi (kelipatan 4dp)
`space_xs 4dp`, `space_sm 8dp`, `space_md 16dp`, `space_lg 24dp`, `space_xl 32dp`; margin layar horizontal **16dp**; gutter 12dp; jarak antar kartu 16dp; padding dalam kartu 16dp; tinggi Toolbar `?attr/actionBarSize` (56dp; header Stitch 64dp boleh dipakai pada Toolbar tab dengan `minHeight=64dp`).

### 5.3 Elevasi
Kartu: `cardElevation=2dp` + `strokeWidth=0` (lembut). Kartu yang mengambang di atas hero: `4dp`. Tombol melayang peta: `6dp`. Bottom nav: `8dp`. Hindari bayangan tebal.

---

## 6. Ikonografi
Material Symbols *Outlined* (Vector Asset), ukuran 24dp (18dp di dalam lencana bulat 32dp), warna mengikuti konteks (`primary` di latar terang, `on_primary` di hijau).

| Fungsi | Nama ikon |
|---|---|
| Nav Home / Maps / Gallery / Profile | `cottage` (rumah desa), `map`, `photo_library`, `person` (nama berkas `ic_home`, `ic_map`, `ic_gallery`, `ic_person`) |
| Back, Search, Tune, Mic | `arrow_back`, `search`, `tune`, `mic` |
| Kategori | `landscape` (Destinasi), `restaurant` (Kuliner), `cabin` (Homestay), `local_mall` (Oleh-Oleh) |
| Maps | `my_location`, `add`, `remove`, `layers`, `directions`, `near_me`, `explore`, `bookmark_border` |
| Kuliner & air | `set_meal`, `phishing`, `water_drop`, `water`, `deck`, `outdoor_grill`, `inventory_2` |
| Status | `verified`, `star`, `favorite`, `favorite_border`, `visibility`, `trending_up`, `check_circle` |
| Aksi | `chat` (WhatsApp), `share`, `download`, `content_copy`, `edit`, `logout`, `translate`, `bookmark`, `support_agent`, `info`, `open_in_new`, `arrow_forward`, `chevron_right`, `fullscreen`, `close`, `add_a_photo`, `filter_vintage`, `photo_camera`, `location_on`, `lock`, `mail`, `visibility_off` |
| Budaya | `menu_book`, `explore` |

Nama file mengikuti `ic_<nama>`. Jangan memakai emoji sebagai ikon.

---

## 7. Drawable Kustom

### 7.1 `bg_rounded_container.xml` (P9, versi desain)
```xml
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="rectangle">
    <solid android:color="@color/surface_lowest" />
    <stroke android:width="1dp" android:color="@color/outline_variant" />
    <corners android:radius="16dp" />
    <padding android:left="14dp" android:top="14dp" android:right="14dp" android:bottom="14dp" />
</shape>
```
### 7.2 `bg_search_pill.xml`
Sama, `corners radius=999dp`, solid `@color/surface_lowest`, tanpa stroke (dipakai di header hijau).
### 7.3 `bg_header_wave.xml` (P9, model setengah lingkaran, dipakai Home & Profile)
```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="100dp" android:height="100dp"
    android:viewportWidth="100" android:viewportHeight="100">
    <path android:fillColor="@color/primary"
          android:pathData="M0,0 L100,0 L100,75 C75,90 25,90 0,75 Z" />
</vector>
```
`View` pemakainya: `layout_width=0dp`, `layout_height=240dp` (**≥ 220dp**, wajib untuk model ini), `android:background="@drawable/bg_header_wave"`, Toolbar `transparent`. Model wave (`...L100,40 C75,55 25,20 0,40 Z`, tinggi 100dp) boleh dipakai sebagai pemisah di Tutorial.
### 7.4 `bg_badge_popular.xml`
Pill, solid `@color/secondary_container`, teks `@color/on_secondary_container` (LabelSm kapital "POPULER").
### 7.5 `bg_image_scrim.xml`
Gradient vertikal transparan → `@color/scrim` untuk teks di atas foto.
### 7.6 `bg_icon_circle.xml`
Oval, solid `@color/primary_50`, ikon `@color/primary`; ukuran 48dp (kategori) / 32dp (kartu).

---

## 8. Spesifikasi Komponen

### 8.1 Toolbar
- Latar `@color/primary`, judul **Syne Bold 18sp putih**, ikon putih. Subjudul (jika ada) Inter 12sp `on_primary_container`.
- Tab (Home/Maps/Gallery/Profile): label kecil "PESONA KOTO MESJID" (LabelSm, kapital) di atas judul layar ("Beranda", "Lokasi", "Galeri Wisata", "Profil Akun") + ikon search + avatar kecil bulat. Boleh disederhanakan menjadi judul + ikon.
- Activity non-tab: ikon `ic_arrow_back` putih; `finish()` saat diklik.
- Home: Toolbar `transparent` di atas hero hijau.

### 8.2 Bottom Navigation
`BottomNavigationView` 4 item, latar `@color/surface_lowest`, ikon aktif `primary` dengan indikator pill `primary_50`, nonaktif `neutral_500`, label LabelMd (`labelVisibilityMode=labeled`). Elevasi 8dp, garis atas 1dp `outline_variant`. Tinggi 64–72dp. Insets bawah = 0.

### 8.3 Tombol (`MaterialButton`)
| Varian | Latar | Teks | Bentuk | Dipakai |
|---|---|---|---|---|
| **Primary** | `primary` | `on_primary` LabelLg | pill, tinggi 52dp, `cornerRadius=26dp` | Masuk, Simpan, Mulai |
| **Secondary/Tonal** | `primary_50` | `primary_strong` | pill | Hubungi Admin, Detail |
| **Outlined** | transparan, `strokeColor=outline_variant`, `strokeWidth=1dp` | `on_surface` | pill | Google, Apple, Rute |
| **Text** | transparan | `primary_strong` | — | Lupa Password?, Daftar Sekarang, Lihat Semua |
| **Danger tonal** | `error_container` | `on_error_container` | pill | Keluar dari Akun |
| **Icon circle** | `surface_lowest`, bayangan kecil | ikon `primary` | bulat 36–44dp | Salin, kontrol peta |
Ikon tombol: `app:icon`, `iconGravity=textStart` (kiri) atau `end` untuk panah; `iconPadding=8dp`. Efek tekan: ripple `primary_100`. Tombol WhatsApp memakai ikon `chat` (bukan logo merek).

### 8.4 Kolom input (`TextInputLayout` OutlinedBox)
`boxCornerRadius*=16dp`, `boxStrokeColor=@color/primary` saat fokus, `boxStrokeWidth=1dp`/fokus 2dp, `hintTextColor=primary`, ikon awal mail/lock `on_surface_variant`, ikon akhir `password_toggle`. Error: `errorEnabled=true`, warna `error`, pesan Indonesia singkat ("Email tidak valid"). Counter untuk Nama (40). Tinggi ≥ 56dp.
```xml
<style name="Widget.Pesona.TextInputLayout" parent="Widget.MaterialComponents.TextInputLayout.OutlinedBox">
    <item name="boxCornerRadiusTopStart">16dp</item>
    <item name="boxCornerRadiusTopEnd">16dp</item>
    <item name="boxCornerRadiusBottomStart">16dp</item>
    <item name="boxCornerRadiusBottomEnd">16dp</item>
    <item name="boxStrokeColor">@color/primary</item>
    <item name="hintTextColor">@color/primary</item>
    <item name="startIconTint">@color/on_surface_variant</item>
</style>
```

### 8.5 Chip & ChipGroup
`Widget.MaterialComponents.Chip.Filter` dengan: latar `chip_bg_selector`, teks `chip_text_selector` LabelMd, `checkedIconVisible=true` (centang putih), `chipCornerRadius=999dp`, tinggi 36dp, `chipStrokeWidth=0`. Baris chip: `HorizontalScrollView` + `ChipGroup` (`singleLine=true`, `singleSelection=true`, `selectionRequired=true`), jarak `8dp`, padding horizontal 16dp. Chip pertama "Semua" `checked` di awal.

### 8.6 Kartu (`MaterialCardView`)
- Kartu konten: `cardCornerRadius=28dp`, `cardElevation=2dp`, latar `surface_lowest`, padding isi 16dp, `app:rippleColor=primary_100` bila `clickable`.
- Kartu foto (galeri/paket): radius 20dp; gambar atas 140–160dp `centerCrop`; lencana kiri atas; ikon fullscreen/favorit kanan atas (bulat 32dp, latar putih 85%); teks di bawah.
- Kartu Informasi Akun: baris dalam `surface_low` radius 16dp, padding 12dp, label LabelSm `on_surface_variant`, nilai LabelLg/BodyMd `on_surface`.
- Kartu info Peta: radius 28dp, margin 16dp dari tepi bawah (di atas bottom nav), bayangan 6dp.

### 8.7 Tab (`TabLayout`) (P10)
Latar `surface_lowest`, `tabMode=fixed`, `tabGravity=fill`, `tabTextColor=@color/neutral_500`, `tabSelectedTextColor=@color/primary`, `tabIndicatorColor=@color/primary`, `tabIndicatorHeight=3dp`, `tabIndicatorFullWidth=false`, `tabIconTint=@color/tab_icon_selector`, `tabRippleColor=@color/primary_100`, teks LabelLg. Badge: latar `error`, teks putih (`badge.backgroundColor`, `badge.badgeTextColor`), `badge.number = jumlah ulasan`.

### 8.8 Dialog, Snackbar, Toast
- `MaterialAlertDialogBuilder`: sudut 28dp, judul Syne, tombol positif `primary_strong`, tombol berbahaya (Logout) boleh `error`. Judul + pesan Indonesia ("Keluar dari akun? Anda perlu masuk lagi untuk melanjutkan.").
- `Snackbar`: latar `neutral` (`#1F2937`), teks putih, aksi `primary_300`, durasi SHORT/LONG; selalu `setAnchorView(bottomNav)` bila ada bottom nav.
- Toast hanya dipakai untuk debug/umpan balik sepele; hindari untuk info penting.

### 8.9 State standar
| State | Tampilan |
|---|---|
| **Loading** | `ProgressBar` indeterminate warna `primary`, di tengah, teks "Menyiapkan pesona desa..."; gambar: placeholder `surface_container` |
| **Empty** | Ikon besar 64dp `primary_300`, judul HeadlineSm, deskripsi BodyMd, opsional tombol Tonal. Contoh: "Foto Belum Tersedia / Kategori ini sedang dalam pembaruan dokumentasi oleh pengelola desa." |
| **Error** | Ikon `info` warna `error`, pesan jelas, tombol "Coba Lagi" |
| **Gambar gagal** | Glide `.placeholder(R.drawable.bg_image_placeholder).error(R.drawable.bg_image_placeholder)` |

### 8.10 Lencana & label
- "Populer": pill `secondary_container`/`on_secondary_container`, ikon `trending_up` 14dp.
- Kategori di kartu: teks LabelSm `primary_strong` + ikon kecil.
- Tag foto (Populer, Spot Favorit, Kuliner Khas, Homestay, Edukasi, Panorama): pill di kiri atas gambar, latar `primary` 90% teks putih, Panorama/air boleh `secondary`.
- Terverifikasi: lingkaran 28dp `secondary_container`, ikon `verified` terisi.

### 8.11 List (P7 ListView)
Baris `ListView` custom: padding 16dp, foto bulat/rounded 48–56dp, judul LabelLg, subjudul BodySm, divider `outline_variant` 1dp berinset 16dp. `ReviewAdapter`: avatar 40dp, nama + tanggal, bintang (ikon `star` `star` warna), komentar BodyMd.

### 8.12 Gambar
`scaleType=centerCrop`, rasio kartu foto ≈ 4:3, Glide `.centerCrop().transition(withCrossFade())`. Teks di atas foto selalu di atas `bg_image_scrim`.

### 8.13 Gerak
Durasi 200–300ms, interpolator standar Material. Tekan tombol: scale 0.98. Transisi Activity default. Tidak ada animasi berlebihan; Splash boleh fade-in logo 400ms.

---

## 9. Blueprint Layar

Konvensi: `[ ]` = komponen, **tebal** = wajib dari grand design. Lebar referensi 360–412dp.

### 9.1 Splash (`activity_splash_screen`)
Latar **`primary` `#2E7D32`** (gradient halus ke `primary_900` di bawah, opsional). Dari atas ke bawah: pil kecil "DESA WISATA MANDIRI" (ikon `eco`, latar putih 15%), **logo kotak membulat 120dp** di tengah, **"Pesona Koto Mesjid"** (Syne ExtraBold 32–40sp putih), **"Digital Tourism Village"** (Inter 16sp `on_primary_container`), chip lokasi "Kampung Patin • Kampar, Riau" (ikon `phishing`), indikator putaran kecil, teks **"Selamat datang di Kampar!"**/"Menyiapkan pesona desa...", footer "v1.0.0 • Kemenparekraf ADWI". Pola gelombang air sangat halus (alpha 5–8%) di latar (opsional).

### 9.2 Tutorial (3 halaman, `activity_tutorial` + `fragment_tutorial1..3`)
`ConstraintLayout` per Fragment, latar berbeda (`tutorial_blue/green/teal`), logo/ilustrasi vector 120dp di atas (margin atas ~120dp seperti modul), judul Syne Bold 22sp putih, deskripsi Inter 16sp putih 90%. Tombol **Lewati** (Text, putih) kanan atas pada halaman 1–2; tombol **Mulai** (Primary versi putih: latar putih, teks hijau) di bawah halaman 3. `DotsIndicator` tengah bawah (`layout_marginBottom=100dp` modul → pakai 48dp jika tombol ada).

### 9.3 Login (`activity_login`) (`NestedScrollView` agar aman saat keyboard)
1. Latar atas hijau melengkung (`bg_header_wave` ±220dp) berisi: pil lokasi "Desa wisata Koto mesjid · Kampung Patin, Kampar" (ikon `eco`/`location_on`), **"Selamat Datang di Koto Mesjid"** (Syne Bold 26sp putih), subjudul Inter 14sp `on_primary_container`: "Surga danau kepulauan, keramba asri & keramahan nagari".
2. Kartu putih (radius 28dp, naik -48dp menimpa hero): judul **"Masuk Akun"** (Syne 22sp), subjudul "Jelajahi keindahan desa wisata & kuliner patin.", field **Email / Username**, field **Kata Sandi / Password** (toggle), baris [CheckBox "Ingat saya"] ⟷ [Text "Lupa Password?"], tombol Primary **"Masuk →"**, pemisah garis + "atau masuk dengan", dua tombol Outlined sejajar **Google** | **Apple**, teks "Belum punya akun? **Daftar Sekarang**" (link hijau tebal).
3. Footer kecil di bawah kartu: ikon `verified` "Wisata Resmi Desa" · ikon `lock` "Aman & Terenkripsi" (BodySm).

### 9.4 Daftar (`activity_register`)
Toolbar hijau + back, kartu putih berisi 5 field (Nama, Email, WhatsApp, Password, Konfirmasi), tombol Primary "Daftar", link "Sudah punya akun? **Masuk**". Gaya identik Login.

### 9.5 Beranda (`fragment_home`)
- **Hero hijau melengkung 240dp+**: Toolbar transparan (judul "Beranda", ikon search, ikon Info). Lencana pill "Desa Wisata ADWI" (ikon `verified`) dan pil lokasi "Kampar, Riau" (ikon `water_drop`). **"Halo, {nama}!"** (Syne Bold 26sp putih). Deskripsi Inter 14sp `on_primary_container` (maks 2 baris): "Jelajahi keunikan Kampung Patin Koto Mesjid, surga eco-tourism & kuliner khas nusantara." **Kolom pencarian pill putih** (ikon search kiri, hint "Cari destinasi, homestay, kuliner...", ikon `tune` kanan), tumpang tindih tepi bawah hero.
- **Kategori** (`GridLayout 4 kolom`): lingkaran 56dp `primary_50` + ikon `primary` + label LabelMd: Destinasi, Kuliner, Homestay, Oleh-Oleh.
- **Seksi "#PaketWisata Spesial"** (Syne 18sp) + "Lihat Semua ›" (Text). Carousel horizontal kartu lebar ±280dp: gambar 150dp (lencana **Populer** kiri atas + ikon `favorite_border` kanan atas), baris rating (`star` + "4.9" + "(120 ulasan)"), judul Syne 16–18sp, deskripsi 2 baris, "Mulai dari" + **"Rp 25.000"** (Syne bold `primary_strong`), tombol Tonal "Hubungi Admin" (ikon `chat`).
- **Seksi "Destinasi & Kuliner Populer"** + subjudul "Cita rasa autentik patin & kearifan lokal warga" + chip Semua/Destinasi/Kuliner. Kartu vertikal besar: gambar 180dp, pil kategori+lokasi ("Kuliner Khas • Dusun II Koto Mesjid, Kampar"), rating "4.9 / 5.0", judul, deskripsi, dua lencana kecil (ikon `outdoor_grill` "Pengasapan Asli", `inventory_2` "Vacuum Pack Siap Bawa"), baris harga "Paket Oleh-Oleh **Rp 65.000**/kg" + tombol Tonal "Hubungi Admin".
- **Kartu "Kamus Budaya Kampar"**: baris `MaterialCardView` `primary_50`, ikon `menu_book` bulat, judul + "Pelajari filosofi *"Tiada Hari Tanpa Ikan"*", ikon `explore` kanan.
- Padding bawah 16dp + ruang untuk bottom nav.

### 9.6 Detail Tempat (`activity_place_detail`)
Toolbar `transparent`→hijau saat scroll (atau hijau penuh), gambar sampul 240dp dengan scrim, lencana kategori; kartu ringkasan melayang (-24dp): nama (Syne 22sp), lokasi, rating, "Mulai dari Rp …". `TabLayout` (Info · Fasilitas · Ulasan[badge]) + `ViewPager2`. Bar aksi tetap bawah: [Rute / Directions (Outlined)] [Hubungi Admin (Primary)].
Tab Info: deskripsi (BodyLg), baris jam buka (ikon `schedule`), lencana. Tab Fasilitas: grid 2 kolom item ikon+label dalam chip `surface_low`. Tab Ulasan: ListView custom adapter.

### 9.7 Maps (`fragment_maps`)
Peta penuh. Di atas peta: **kolom pencarian pill putih** (ikon search, hint "Cari lokasi...", ikon `mic`, ikon `apps` menu) margin 16dp; di bawahnya **baris chip** (Semua, Wisata [`photo_camera`], Patin Center [`set_meal`], Homestay [`cottage`]). Marker bulat 40dp berlatar putih bertepi hijau + ikon kategori; marker terpilih membesar dan berlatar `primary`. Kanan tengah: tumpukan tombol bulat putih (`explore`, `layers`, `add`, `remove`), kanan bawah `my_location`. **Kartu info bawah** (radius 28dp): lencana "Populer", judul "Puncak Kompe (Raja Ampat Riau)", sub "Spot Foto & Danau • 1,2 km dari Anda", rating "4.9 (480 ulasan) • Buka hari ini" (status buka teks `primary_strong`), ikon `bookmark_border` kanan atas, dua tombol: **Primary "Rute / Directions"** (ikon `directions`) & **Tonal "Detail"** (ikon `info`).

**Gaya peta Google Maps** (`res/raw/map_style.json`, ikuti palet): air `#B2DFDB`, taman/hutan `#C8E6C9`, latar daratan `#F8F9FF`, jalan `#FFFFFF` dengan garis `#D1D5DB`, label teks `#374151`, ikon POI bawaan (toko, bisnis) disembunyikan agar marker desa menonjol. Marker memakai bitmap dari vector ikon kategori (bulat putih bertepi `primary`; terpilih berlatar `primary`).

### 9.8 Galeri (`fragment_gallery`)
Toolbar: "Galeri Wisata" (ikon search, share). Sub-header: "PESONA KAMPAR" (LabelSm), "Galeri Wisata" (Syne 22sp), pil "**142 Foto Visual**" (ikon `photo_camera`) dan pil "Desa Wisata Koto Mesjid" (ikon `verified`). Baris chip filter (Semua, Destinasi, Kuliner Patin, Homestay, Budaya Desa). **Grid 2 kolom**: kartu 20dp, gambar 4:3 `centerCrop`, tag kiri atas (Populer/Spot Favorit/Kuliner Khas/Homestay/Edukasi/Panorama), ikon `fullscreen` kanan atas (bulat putih), judul (Syne 14–16sp), subjudul 1 baris (BodySm), baris bawah: ikon `location_on`/kategori + nama lokasi, ikon `favorite` + angka; mata `visibility` + angka. Di bawah grid: **kartu CTA** `primary_50` "Punya Foto Keren? Bagikan momen Anda di Desa Koto Mesjid" + tombol Tonal "Unggah →" (ikon `add_a_photo`). Empty state sesuai 8.9.
`PhotoDetailActivity`: latar `neutral` gelap, gambar penuh, judul "Detail Gambar" kecil, ikon `close`, deskripsi "Koleksi pesona alam dan kehangatan Kampung Patin Desa Koto Mesjid.", tombol **Bagikan Foto** (Primary) dan **Unduh** (Outlined putih).

### 9.9 Profil (`fragment_profile`)
- **Hero hijau** (`primary`, sudut bawah 36dp) : tombol edit bulat putih 20% kiri atas; **avatar 96dp** putih border 4dp + lencana `verified`; nama **Syne Bold 22sp putih**; sub ikon `nature_people` + "Wisatawan Terverifikasi • Riau" (`on_primary_container`).
- **Kartu "Informasi Akun"** (radius 28dp, naik -32dp): header ikon `badge` bulat + judul Syne 18sp + pil "Aktif"; 4 baris info `surface_low` (Username [salin], Password •••••••• [Ubah], Email Terdaftar [`check_circle`], Nomor WhatsApp [`chat`]).
- **Tombol Primary lebar** "Hubungi Layanan Desa" (ikon `support_agent`, sub "Layanan & Reservasi Wisata", badge kecil "WhatsApp" + `open_in_new`).
- **"AKTIVITAS & PREFERENSI"** (LabelSm kapital): baris kartu dengan ikon bulat `primary_50`: `bookmark` "Destinasi Disimpan — Wisata, Kuliner & Homestay Favorit", `support_agent` "Pusat Bantuan Desa — Pokdarwis • Koto Mesjid, Kampar", `translate` "Bahasa Aplikasi — Bahasa Indonesia (ID)" + pil "ID"; masing-masing `chevron/arrow_forward_ios`.
- **Tombol Danger tonal** "Keluar dari Akun" (ikon `logout`).
- Footer BodySm: "Pesona Koto Mesjid v1.0.0 • Desa Wisata Ramah Lingkungan".

### 9.10 Kategori, Edit Profil, Disimpan, Bantuan, Kamus Budaya, WebView
Semua: Toolbar hijau + back, latar `surface`, isi memakai komponen Bagian 8 (kartu 28dp, tombol pill, chip). Kamus Budaya: `ListView` baris judul Syne + deskripsi Inter. WebView: Toolbar hide/show saat scroll, indikator loading tipis `primary` di atas.

---

## 10. Logo & Ikon Aplikasi
- Logo: lencana hijau membulat berisi gunung (Puncak Kompe), gelombang danau (Danau Mahligai), dan ikan patin; teks **"Pesona"** (hijau tua, tebal) dan **"Koto Mesjid"** (hijau, Syne-like). Makna: Alam & Keindahan, Potensi Lokal, Masyarakat, Pariwisata Berkelanjutan.
- Launcher adaptive icon: latar `#2E7D32`, foreground logo (safe zone 66%). Nama launcher: "Pesona Koto Mesjid".
- Listing (opsional): kategori "Travel & Local".

---

## 11. Aksesibilitas
- Kontras: teks putih di `#2E7D32` ≈ 5,1:1 (lulus AA); teks `on_surface_variant` di `surface_low` lulus AA; jangan teks hijau muda di latar putih untuk teks kecil.
- Target sentuh ≥ 48dp (ikon bulat 36dp diberi padding/`minWidth` 48dp).
- `contentDescription` untuk gambar/ikon aksi ("Salin username", "Bagikan foto"); gambar dekoratif `importantForAccessibility="no"`.
- Ukuran teks memakai `sp`; layout tidak rusak pada font scale 1,3.
- Urutan fokus mengikuti urutan visual; error input dibaca lewat `errorEnabled`.

---

## 12. Do & Don't
**Do:** pakai token warna & TextAppearance; kartu 28dp; tombol pill; satu aksi utama per layar; state loading/empty/error; teks Indonesia ramah.
**Don't:** hex langsung di layout; font selain Syne/Inter; sudut tajam (< 12dp) pada kartu; bayangan tebal; gradasi ungu/biru (palet modul bawaan Android Studio *tidak* dipakai); gambar tanpa placeholder; teks panjang tanpa `ellipsize`; ikon mixed-style (campur filled & outlined tanpa alasan).

---

## 13. Pemetaan Warna Bawaan Modul → Desain
Modul memakai warna contoh (ungu bawaan tema, `#0097A7` toolbar, `#00796B` tombol, `#C2185B` dll.). **Semua digantikan** token di atas:
| Modul | Desain |
|---|---|
| `?attr/colorPrimary` (ungu) / `#0097A7` / `#00796B` | `@color/primary` |
| `#6750A4` indikator Tab | `@color/primary` |
| Tombol warna acak per pertemuan | Primary / Tonal sesuai Bagian 8.3 |
| `tutorial_*` biru/hijau/teal | Bagian 2.3 |
| `dot_selected #211C1C` | `#FFFFFF` di atas latar hijau |

---

## 14. Daftar Aset yang Diperlukan
1. Logo (PNG/SVG) → launcher & splash/login.
2. Ikon vector Material Symbols (Bagian 6).
3. Font Inter & Syne (Bagian 3.1).
4. Foto: 8–10 gambar destinasi/kuliner/homestay (Stitch/mcp atau `picsum.photos`).
5. Avatar default (vector bulat `ic_avatar_placeholder`).
