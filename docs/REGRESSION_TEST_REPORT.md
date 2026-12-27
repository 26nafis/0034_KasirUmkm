# Laporan Uji Regresi & Keamanan KasirUMKM (24–26 Desember 2026)

Dokumen ini merangkum hasil uji regresi end-to-end serta finalisasi konfigurasi keamanan pada aplikasi Android **KasirUMKM** dan layanan backend **Node.js/Express + MySQL 8**.

## 1. Penguatan Konfigurasi Keamanan
- **Network Security Config (`res/xml/network_security_config.xml`):** Memblokir trafik HTTP cleartext secara global (`cleartextTrafficPermitted="false"`) dan hanya mengizinkan akses lokal/emulator (`127.0.0.1`, `localhost`, `10.0.2.2`).
- **AndroidManifest (`AndroidManifest.xml`):** Mengubah `android:allowBackup="false"` dan menautkan `android:networkSecurityConfig="@xml/network_security_config"`.
- **Logging & Timeout (`ApiClient.kt`):** Menambahkan `redactHeader("Authorization")` pada `HttpLoggingInterceptor` (NFR-12) agar token JWT tidak pernah tercetak ke Logcat, serta timeout 15 detik untuk koneksi, baca, dan tulis.
- **Pembersihan Sesi (`App.kt`):** Memastikan `authToken` dan `user` keduanya di-reset ke `null` saat logout (FR-06).

## 2. Verifikasi Regresi Fungsional
| Modul | Kasus Uji | Status |
| :--- | :--- | :---: |
| Autentikasi & Sesi | Login JWT valid, pesan gagal 401, dan clear token saat logout | Lulus |
| Otorisasi Endpoint | Seluruh endpoint terproteksi di `ApiService` membawa header `Authorization` (`KasirUmkmApiContractTest`) | Lulus |
| Master Data | CRUDS Kategori, Supplier, dan Produk (termasuk hapus produk via `DELETE api/products/{id}`) | Lulus |
| Stok & Foto | Validasi anti-stok-negatif, mutasi `stock_movements`, dan foto profil/produk persisten | Lulus |
| Transaksi & Struk | Checkout atomik dengan `Idempotency-Key`, filter periode `from/to` di `TransactionScreen`, cetak/simpan struk lokal | Lulus |
| Laporan & Laba | Omzet hanya menghitung `SELESAI`, pengecualian `DIBATALKAN`, perhitungan `Laba Bersih`, dan ekspor CSV | Lulus |

## 3. Verifikasi Build & Pengujian Otomatis
- `./gradlew.bat assembleDebug testDebugUnitTest --no-daemon`: **BUILD SUCCESSFUL** (0 error, 0 warning deprecation Kotlin).
- `node --check backend/src/server.js` & `backend/src/db.js`: **OK**.
