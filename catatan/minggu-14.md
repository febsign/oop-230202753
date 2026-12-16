# Catatan Minggu 14: Integrasi Individu

## Yang saya kerjakan
Saya menghubungkan lapisan REST API, service, repository/DAO, PostgreSQL, dan konfigurasi Docker. Implementasi mencakup adapter JDBC untuk aset, endpoint ajukan/setujui/pinjam/kembalikan peminjaman, wiring DAO melalui Spring, PostgreSQL sebagai runtime, serta dokumentasi arsitektur dan pelaporan integrasi.

## Keputusan desain
1. **Repository JDBC sebagai adapter**: `JdbcAsetRepository` mengadaptasi `AsetDAO` ke kontrak `AsetRepository` agar `AsetService` tidak bergantung pada detail JDBC atau penyimpanan in-memory.
2. **Peminjaman dipusatkan di service**: `PeminjamanService` memuat jadwal melalui `PeminjamanDAO`, memakai `JadwalPeminjaman` untuk bentrok/kuota, dan memanggil metode status domain `Peminjaman.ubahStatus` sebelum persistensi.
3. **Runtime database**: Docker Compose menyalakan PostgreSQL dengan healthcheck, menunggu database sehat, lalu menjalankan API pada jaringan internal Compose.

## Kendala
Mengelola dua lapisan persistence yang saling berelasi (aset dan peminjaman) serta koneksi PostgreSQL dari modul core dan Spring adalah kendala utama. Solusinya adalah menempatkan JDBC supply-koneksi di `DatabaseConfig`, menjaga SQL di DAO, dan membatasi controller pada validasi request serta pemanggilan service. Selain itu, proses status aset memerlukan operasi perbarui terpisah dari insert agar kolom aset tidak ditulis ulang sebagai entri baru.

## Penggunaan AI
- Alat yang dipakai: GitHub Copilot / coding assistant.
- Bagian yang dibantu AI: adapter JDBC aset, konfigurasi Spring, model/endpoint peminjaman, Docker Compose, handler error, catatan, dan laporan minggu 14.
- Prompt utama: "analisis dan kerjakan minggu-14.md".
- Yang saya ubah atau tolak dari saran AI, dan alasannya: Saya tetap mempertahankan logika bentrok, kuota, dan status pada lapisan domain/DAO yang sudah tersedia, tidak memindahkannya ke controller atau SQL di controller.
- Satu hal yang saya pahami lebih baik sekarang: Integrasi individu membutuhkan kontrak kecil antar lapisan, wiring dependensi eksplisit, dan konfigurasi environment yang sama antara Maven lokal, container, dan PostgreSQL.
