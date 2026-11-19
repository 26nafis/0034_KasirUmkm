# KasirUMKM

KasirUMKM adalah aplikasi kasir Android untuk membantu UMKM mengelola produk, stok, transaksi penjualan, dan laporan operasional. Pengguna utama adalah **Owner** dan **Kasir**.

## Arsitektur dan tech stack

- **Mobile:** Kotlin, Jetpack Compose, Material Design 3, Navigation Compose.
- **Networking:** Retrofit, Gson, dan OkHttp.
- **Backend:** REST API Node.js + Express.js, JWT Auth, bcrypt, otorisasi OWNER/KASIR, transaksi atomik, dan `idempotency_key`.
- **Database:** MySQL 8 dengan tabel `users`, `categories`, `suppliers`, `customers`, `products`, `transactions`, `transaction_items`, `stock_movements`, dan `expenses`.

## Struktur direktori

```text
.
├── app/
│   ├── src/main/java/com/example/kasirumkm/
│   │   ├── data/              # DTO dan data pendukung
│   │   ├── repositori/        # API client dan state store
│   │   ├── room/              # Model data aplikasi
│   │   ├── ui/navigation/     # Navigasi Compose
│   │   ├── ui/theme/          # Tema Material
│   │   └── view/              # Screen Compose
│   └── src/main/AndroidManifest.xml
├── gradle/
├── app/build.gradle.kts
├── build.gradle.kts
└── settings.gradle.kts
```

## Fitur utama

- [x] Autentikasi dan pembagian peran Owner/Kasir.
- [x] Pegawai/Kasir.
- [x] Kategori dan Supplier.
- [x] Produk, CRUDS, dan foto produk.
- [x] Stok dan riwayat `stock_movements`, termasuk validasi anti-stok-negatif.
- [x] Pelanggan opsional pada transaksi.
- [x] Transaksi penjualan atomik dan pencegahan duplikasi melalui `idempotency_key` pada API target.
- [x] Struk dan riwayat transaksi.
- [x] Laporan penjualan, pengeluaran, dan laba bersih pada cakupan aplikasi yang tersedia.
- [x] Profil dan foto.

## Instalasi dan menjalankan

### Aplikasi Android

1. Buka folder ini di Android Studio.
2. Pastikan Android SDK dan JDK sesuai konfigurasi Gradle tersedia.
3. Sesuaikan base URL API. Untuk emulator Android gunakan `http://10.0.2.2:3000/` ketika backend berjalan di host.
4. Jalankan aplikasi pada emulator atau perangkat Android.

### Backend dan MySQL

Backend dan database dijalankan dari proyek layanan terpisah. Jalankan Node.js/Express, buat database MySQL 8 sesuai skema sembilan tabel pada SRS, lalu arahkan base URL Android ke backend. Jangan commit password, token, connection string, atau file `.env`.

## Roadmap & Progres Mingguan (19 November–29 Desember 2026)

- [x] **19 Nov:** Inisialisasi proyek, struktur folder, konfigurasi Gradle, dan rancangan skema database.
- [x] **20–22 Nov:** Autentikasi JWT serta pemisahan hak akses Owner dan Kasir.
- [x] **23–25 Nov:** Pegawai/Kasir, kategori, dan supplier.
- [x] **26–28 Nov:** Produk, foto produk, stok, riwayat stok, dan validasi anti-stok-negatif.
- [x] **29 Nov–2 Des:** Pelanggan opsional, transaksi atomik, idempotensi, struk, dan riwayat transaksi.
- [x] **3–5 Des:** Laporan, pengeluaran, laba bersih, profil, foto, dan dokumentasi SRS.
- [ ] **6–12 Des:** Pengujian integrasi Android–API–MySQL dan perbaikan bug.
- [ ] **13–19 Des:** Penyempurnaan UI/UX, validasi edge case, dan pengujian perangkat.
- [ ] **20–26 Des:** Finalisasi dokumentasi, keamanan konfigurasi, dan uji regresi.
- [ ] **27–29 Des:** Finalisasi aplikasi, review SRS, dan persiapan rilis.

## Keamanan

Gunakan HTTPS untuk produksi. Simpan kredensial hanya pada konfigurasi lokal yang diabaikan Git. Periksa `git diff`, daftar file staged, dan riwayat commit sebelum push.
