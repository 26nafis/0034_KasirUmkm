# Checklist Finalisasi, Review SRS, dan Persiapan Demo Akhir (27–29 Desember 2026)

## 1. Review Kesesuaian SRS (`SRS_KasirUMKM_v1.1.docx`)
- [x] **Bab 1–2 (Ruang Lingkup & Use Case):** Aktor Owner & Kasir, batasan hak akses, dan arsitektur Android + REST API + MySQL selaras dengan implementasi.
- [x] **Bab 3 (Kebutuhan Fungsional FR-01 s.d. FR-51):** Seluruh fitur utama (Autentikasi, Pegawai, Kategori, Supplier, Produk & Foto, Stok, Pelanggan, Transaksi Atomik, Struk & Riwayat, Laporan & Pengeluaran, Profil) terhubung ke backend.
- [x] **Bab 4–5 (Antarmuka & NFR):** Tema Material Design 3 konsisten (palet retail Biru–Merah–Kuning), timeout jaringan, redaksi token di log, `network_security_config.xml`, dan `allowBackup="false"`.
- [x] **Bab 6 (ERD, Kamus Data, RB-01 s.d. RB-07):** 9 tabel MySQL, aturan anti-stok-negatif, pengecualian `DIBATALKAN`, filter 7 hari (`hari ini + 6 hari sebelumnya`), dan rumus Laba Bersih terverifikasi pada unit test.

## 2. Persiapan Rilis & Demo Akhir
- [x] Nama aplikasi pada `strings.xml` diperbarui menjadi **KasirUMKM**.
- [x] Aturan ProGuard/R8 (`keepRules/rules.keep`) dilengkapi untuk menjaga DTO Retrofit/Gson saat build rilis.
- [x] Versi aplikasi dinaikkan ke `versionCode = 2` dan `versionName = "1.1.0"`.
- [x] Seluruh unit test (`ExampleUnitTest`, `KasirUmkmBusinessRulesTest`, `KasirUmkmStoreAndReportTest`, `KasirUmkmApiContractTest`, `KasirUmkmSecurityAndRegressionTest`) lulus.
- [x] Tidak ada file sensitif (`.env`, password produksi, token) yang tersimpan di repositori Git.

## 3. Urutan Skenario Demo Akhir
1. Jalankan MySQL & backend (`npm start` di folder `backend`), pastikan `/api/health` merespons `ok: true`.
2. Aktifkan `adb reverse tcp:3000 tcp:3000` untuk emulator/perangkat Android.
3. Login sebagai **Owner** → tunjukkan Dashboard (Omzet, Transaksi, Grafik, Stok Menipis).
4. Kelola Produk (tambah/foto/stok/hapus), Kategori, Supplier, dan buat akun **Kasir**.
5. Lakukan transaksi di halaman **Kasir** → cek pengurangan stok, **Detail Struk**, dan **Riwayat Transaksi**.
6. Buka **Laporan Penjualan** → tunjukkan filter periode, **Pengeluaran**, **Laba Bersih**, dan **Ekspor CSV**.
7. Buka **Profil & Pengaturan** → ganti foto profil, simpan, kembali ke tab **Lainnya**, lalu **Keluar** dan uji login sebagai **Kasir**.
