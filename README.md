# Radio iBuku

Aplikasi podcast native untuk Android, ditulis dengan Kotlin dan Jetpack Compose (Material 3). Feed [Redaksi Membaca](https://radio.ibuku.web.id) sudah terpasang bawaan, dan podcast lain bisa ditambahkan lewat pencarian Apple Podcasts atau alamat RSS sendiri.

## Screenshot

<img src="https://radio.ibuku.web.id/screenshots/radio-1-home.jpg" alt="Beranda Radio iBuku dengan podcast unggulan Redaksi Membaca" width="260"> <img src="https://radio.ibuku.web.id/screenshots/radio-2-explore.jpg" alt="Jelajahi dan langganan podcast di Radio iBuku" width="260"> <img src="https://radio.ibuku.web.id/screenshots/radio-3-library.jpg" alt="Perpustakaan langganan, playlist, dan unduhan Radio iBuku" width="260"> <img src="https://radio.ibuku.web.id/screenshots/radio-4-settings.jpg" alt="Pengaturan tema, warna aksen, dan bahasa Radio iBuku" width="260">

## Unduh

APK resmi ada di halaman [Releases](https://github.com/nadliw45/radio-ibuku/releases). Unduh versi terbaru, buka file-nya di HP Android, lalu izinkan install dari sumber tersebut bila diminta.

- Package: `id.web.ibuku.radio`
- Android 7.0 (API 24) ke atas, target Android 15 (API 35)
- Tanpa akun, tanpa iklan, tanpa pelacakan

Catatan: package ini berbeda dari Radio iBuku versi WebView 1.x, jadi keduanya bisa terpasang berdampingan. Langganan dan unduhan versi lama tidak ikut berpindah. Update antarversi 2.0.x bisa install menimpa dan data tetap aman.

## Fitur

- Feed Redaksi Membaca bawaan, pencarian podcast lewat Apple Podcasts, langganan RSS sendiri
- Pemutaran latar dengan Media3 ExoPlayer dan MediaSession: notifikasi, layar kunci, headset, lanjut otomatis ke episode berikutnya
- Pemutar layar penuh gaya Apple Music: latar sampul blur ambient, sampul besar yang mengecil saat jeda, scrubber tipis, tombol transport besar, dan bisa digeser ke bawah untuk menutup
- Unduh episode untuk didengar offline, playlist, dan antrean putar
- Timer tidur, kecepatan putar, posisi terakhir, tandai sudah didengar
- Tema Sistem, Terang, dan Gelap dengan 8 palet aksen
- Bahasa Indonesia dan English
- Ikon launcher merah dengan gelombang putih lima bar, sama seperti ikon di header aplikasi

## Teknologi

- Kotlin 2.0.21, Jetpack Compose, Material 3
- Android Gradle Plugin 8.7.3, Gradle 8.9, JDK 17
- Media3 ExoPlayer dan MediaSession 1.5.1
- Coil 2.7.0 untuk sampul dan cache gambar

## Build dari source

Buka folder ini di Android Studio, atau build dari terminal dengan Gradle 8.9 dan JDK 17:

```bash
gradle :app:assembleRelease
```

Hasilnya APK release belum tertandatangani di `app/build/outputs/apk/release/`. Tandatangani dengan keystore milikmu sendiri sebelum dibagikan. Keystore resmi Radio iBuku tidak disertakan di repo ini, jadi APK hasil build sendiri tidak bisa menimpa install resmi.

## Tautan

- Situs dan feed: https://radio.ibuku.web.id
- Perpustakaan iBuku: https://ibuku.web.id
- Blog iBuku: https://blog.ibuku.web.id
