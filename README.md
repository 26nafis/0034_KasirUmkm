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

## 4. Progress Mingguan (Weekly Progress)

Riwayat berikut disusun berdasarkan 60 commit Git aktual proyek KasirUMKM.

### Week 1 (19–22 November 2026)

Minggu pertama berfokus pada pembentukan fondasi aplikasi Android dan persiapan komunikasi dengan backend. Struktur Gradle, Material Design, navigasi, Retrofit, model API, serta model data utama mulai disiapkan agar pengembangan fitur berikutnya memiliki dasar yang konsisten.

- **2026-11-19** — `d0ab49e` — Inisialisasi KasirUMKM dan fondasi proyek
- **2026-11-19** — `0c2a4c9` — Fondasi konfigurasi Android dan Gradle
- **2026-11-19** — `1ee9623` — Konfigurasi Material Design 3
- **2026-11-19** — `a7ec925` — Konfigurasi Navigation Compose
- **2026-11-20** — `5cb242c` — Konfigurasi Retrofit dan OkHttp
- **2026-11-20** — `46159e5` — Konfigurasi Gson dan model API
- **2026-11-20** — `2aeceff` — Pemisahan paket aplikasi
- **2026-11-21** — `cb7b866` — Model data pengguna dan peran
- **2026-11-21** — `0c1d076` — Model data produk
- **2026-11-21** — `d08526a` — Model data transaksi
- **2026-11-21** — `c196fce` — Model data pelanggan
- **2026-11-22** — `61117fd` — Model data kategori
- **2026-11-22** — `b9326ea` — Model data supplier
- **2026-11-22** — `a88194e` — Model data stok

### Week 2 (23–25 November 2026)

Minggu kedua berfokus pada autentikasi dan pengelolaan akses berdasarkan peran. Login, sesi Owner dan Kasir, dashboard, akun pegawai, kategori, serta supplier mulai diimplementasikan untuk membentuk alur operasional utama aplikasi.

- **2026-11-23** — `7c259aa` — Model data pengeluaran
- **2026-11-23** — `65abd01` — Layar autentikasi
- **2026-11-23** — `69e2e7e` — Validasi form login
- **2026-11-23** — `7d9c36e` — Sesi Owner dan Kasir
- **2026-11-24** — `6d879dc` — Navigasi setelah login
- **2026-11-24** — `18c1cb9` — Dashboard Owner
- **2026-11-24** — `95b860e` — Dashboard Kasir
- **2026-11-24** — `f2c12c9` — Kelola pegawai dan akun Kasir
- **2026-11-25** — `fdd23ca` — Kelola kategori
- **2026-11-25** — `29dde5e` — Validasi kategori
- **2026-11-25** — `da3ddfd` — Kelola supplier

### Week 3 (26–28 November 2026)

Minggu ketiga berfokus pada pengelolaan produk dan persediaan. Fitur produk, form, pencarian, filter, foto produk, penambahan stok, riwayat pergerakan stok, serta validasi agar stok tidak menjadi negatif dikembangkan pada tahap ini.

- **2026-11-26** — `2d96978` — Validasi supplier
- **2026-11-26** — `83352ba` — Kelola produk
- **2026-11-26** — `d0832a2` — Form produk
- **2026-11-26** — `95d7ca0` — Pencarian produk
- **2026-11-27** — `f72c44f` — Filter produk
- **2026-11-27** — `e068957` — Foto produk
- **2026-11-27** — `3fe8854` — Kelola stok
- **2026-11-27** — `3e04648` — Riwayat pergerakan stok
- **2026-11-28** — `213e582` — Validasi anti stok negatif
- **2026-11-28** — `96d1d9d` — Keranjang transaksi
- **2026-11-28** — `4d35c5b` — Validasi checkout

### Week 4 (29 November–2 December 2026)

Minggu keempat berfokus pada proses penjualan dari keranjang hingga riwayat transaksi. Transaksi atomik, idempotensi, struk, detail transaksi, pelanggan opsional, laporan penjualan, pengeluaran, laba bersih, profil, dan foto profil mulai dihubungkan dalam alur aplikasi.

- **2026-11-29** — `1500908` — Transaksi atomik
- **2026-11-29** — `c8b655d` — Idempotensi transaksi
- **2026-11-29** — `998f16f` — Struk transaksi
- **2026-11-29** — `f3f4630` — Detail transaksi
- **2026-11-30** — `c50abad` — Riwayat transaksi
- **2026-11-30** — `a232c5f` — Pelanggan opsional
- **2026-11-30** — `0548a48` — Laporan penjualan
- **2026-12-01** — `5891227` — Filter periode laporan
- **2026-12-01** — `2703b2e` — Laporan pengeluaran
- **2026-12-01** — `b8b90a9` — Perhitungan laba bersih
- **2026-12-01** — `7c3708a` — Kelola profil
- **2026-12-02** — `b3571c3` — Foto profil
- **2026-12-02** — `9367a80` — Perbaikan state aplikasi
- **2026-12-02** — `7acdb66` — Penyempurnaan UI transaksi
- **2026-12-02** — `dc93607` — Penyempurnaan UI master data

### Week 5 (3–5 December 2026)

Minggu kelima berfokus pada penyelarasan integrasi aplikasi, penanganan error, otorisasi peran, dokumentasi teknis, dokumentasi SRS, dan perapihan source Android sebelum memasuki tahap pengujian integrasi.

- **2026-12-03** — `a1b472b` — Penyempurnaan navigasi
- **2026-12-03** — `dd1a931` — Penanganan error API
- **2026-12-03** — `4d80d42` — Validasi otorisasi peran
- **2026-12-04** — `056cc14` — Penyelarasan model dengan backend
- **2026-12-04** — `b96a100` — Dokumentasi arsitektur
- **2026-12-04** — `4b83eef` — Dokumentasi instalasi
- **2026-12-04** — `68c7611` — Dokumentasi roadmap
- **2026-12-05** — `5b8df45` — Dokumentasi SRS
- **2026-12-05** — `7c7d6f3` — Perapihan akhir dan pemulihan source KasirUMKM

### Week 6 (9–15 December 2026)

Minggu keenam berfokus pada perbaikan otorisasi API kategori, perluasan kontrak `ApiService`, integrasi layar Kategori, Supplier, Profil, dan Pelanggan ke backend REST API, perhitungan laba bersih, serta aktivasi ekspor laporan CSV.

- **2026-12-09** — Perbaikan header `Authorization` pada `GET api/categories` dan penambahan endpoint Kategori, Supplier, Pelanggan, dan Profil pada `ApiService.kt`
- **2026-12-09** — Penyesuaian pemanggilan kategori terotorisasi dan `ExposedDropdownMenuAnchorType` pada `ProductFormScreen.kt`
- **2026-12-10** — Integrasi `CategoryScreen.kt` ke backend REST API (daftar, cari, tambah, dan konfirmasi hapus)
- **2026-12-11** — Integrasi `SupplierScreen.kt` ke backend REST API (daftar, cari, tambah, dan konfirmasi hapus)
- **2026-12-11** — Integrasi `ProfileScreen.kt` ke endpoint profil, photo picker, serta validasi form ganti password
- **2026-12-12** — Integrasi `CustomerScreen.kt` ke endpoint daftar dan pencarian pelanggan
- **2026-12-13** — Integrasi `AddCustomerScreen.kt` ke endpoint simpan pelanggan baru
- **2026-12-14** — Penyambungan parameter `token` & `user` pada `AppNavigation.kt` serta pembaruan ikon `AutoMirrored`
- **2026-12-14** — Penambahan kartu Pengeluaran dan Laba Bersih (`Omzet Valid − Pengeluaran`) pada `SalesReportScreen.kt`
- **2026-12-15** — Aktivasi fitur ekspor laporan penjualan ke berkas CSV pada `SalesReportScreen.kt`

### Week 7 (16–23 December 2026)

Minggu ketujuh berfokus pada penguatan penanganan error jaringan, pengelolaan hapus akun Kasir, penyimpanan struk lokal, penyelarasan filter 7 hari (RB-05), pembersihan repositori, penambahan unit test, serta validasi penuh build Gradle.

- **2026-12-16** — Penambahan proteksi `runCatching` dan penanganan error jaringan pada `ExpenseStockScreens.kt`
- **2026-12-17** — Penambahan tombol hapus akun Kasir dengan konfirmasi dan pembaruan ikon pada `EmployeeScreen.kt`
- **2026-12-18** — Aktivasi aksi simpan/cetak ulang struk lokal pada `TransactionDetailScreen.kt`
- **2026-12-19** — Aktivasi aksi simpan struk lokal dan pembaruan ikon pada `ReceiptScreen.kt`
- **2026-12-20** — Penyelarasan filter 7 hari (RB-05) dan pembaruan ikon `AutoMirrored` pada `MoreScreen.kt`
- **2026-12-20** — Pembersihan `package-lock.json` yang tidak terpakai dari repositori Android
- **2026-12-21** — Pembersihan duplikasi folder `androidTest/com/example/a2kasirumkm`
- **2026-12-22** — Penambahan unit test aturan bisnis `KasirUmkmBusinessRulesTest.kt`
- **2026-12-22** — Penambahan unit test store & generator CSV `KasirUmkmStoreAndReportTest.kt`
- **2026-12-23** — Validasi penuh `assembleDebug` & `testDebugUnitTest` serta pembaruan progres `README.md`

### Week 8 (24–29 December 2026 — Finalisasi, Keamanan & Rilis v1.1.0)

Minggu kedelapan berfokus pada uji regresi end-to-end, finalisasi keamanan konfigurasi, review kesesuaian SRS, serta persiapan rilis dan demo akhir aplikasi KasirUMKM v1.1.0.

- **2026-12-24** — Penambahan `network_security_config.xml` (HTTPS default, cleartext hanya localhost/emulator) dan penguatan `AndroidManifest.xml` (`allowBackup="false"`)
- **2026-12-25** — Penambahan timeout OkHttp, redaksi header `Authorization` di `ApiClient.kt` (NFR-12), dan pembersihan `authToken` saat logout di `App.kt`
- **2026-12-26** — Penyempurnaan filter periode `from/to` di `TransactionScreen.kt`, integrasi `DELETE api/products/{id}` di `ProductScreens.kt`, penghapusan deprecation `Locale`, serta uji kontrak API (`KasirUmkmApiContractTest.kt`)
- **2026-12-27** — Penambahan `KasirUmkmSecurityAndRegressionTest.kt` dan laporan uji regresi `docs/REGRESSION_TEST_REPORT.md`
- **2026-12-28** — Penambahan checklist review SRS & demo akhir `docs/RELEASE_CHECKLIST.md`, R8 keep rules untuk DTO Retrofit/Gson, dan pembaruan nama aplikasi `KasirUMKM` di `strings.xml`
- **2026-12-29** — Rilis final `versionCode = 2` / `versionName = "1.1.0"`, validasi akhir `assembleDebug` & seluruh suite `testDebugUnitTest`, serta finalisasi `README.md`

### Status Rilis

- **Versi:** `1.1.0` (`versionCode = 2`) — Siap demo akhir & rilis.
- **Laporan Regresi:** [docs/REGRESSION_TEST_REPORT.md](docs/REGRESSION_TEST_REPORT.md)
- **Checklist SRS & Demo:** [docs/RELEASE_CHECKLIST.md](docs/RELEASE_CHECKLIST.md)

## Keamanan

Gunakan HTTPS untuk produksi. Simpan kredensial hanya pada konfigurasi lokal yang diabaikan Git. Periksa `git diff`, daftar file staged, dan riwayat commit sebelum push.
