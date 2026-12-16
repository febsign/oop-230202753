# Laporan Singkat Minggu 14: Integrasi Individu

1. **Tujuan dan ruang lingkup**: Menghubungkan REST API, service, repository/DAO, PostgreSQL, dan Docker menjadi satu sistem yang dapat dijalankan dari kondisi awal.

2. **Desain**: `PeminjamanController` hanya menerima HTTP request dan memanggil `PeminjamanService`. Service memakai `AsetRepository`, `PeminjamanDAO`, `JadwalPeminjaman`, dan `LayananDenda`; SQL tetap berada di `JdbcAsetDAO` serta `JdbcPeminjamanDAO`. `DatabaseConfig` membuat DAO yang memakai `Koneksi::baru`, sedangkan `JdbcAsetRepository` mengadaptasi AsetDAO ke lapisan API.

3. **Hasil**: API menyediakan CRUD aset yang sudah ada, endpoint `/api/peminjaman`, status proses peminjaman, dan dokumentasi OpenAPI. Docker Compose memulai PostgreSQL terlebih dahulu dengan healthcheck, lalu membangun dan menjalankan API.

4. **Keputusan dan asumsi**: Keputusan integrasi, pembulatan keterlambatan, dan batas durasi dicatat di `docs/asumsi.md` sebagai A-14 dan A-15.

5. **Kendala dan solusi**:
   - **Bean penyimpanan ganda**: repository in-memory dan JDBC berpotensi dipilih bersamaan. Penyimpanan in-memory hanya dipakai unit test dan dilepas dari anotasi Spring; JDBC menjadi satu-satunya repository aset Spring.
   - **Peminjam belum ada saat menyimpan peminjaman**: `JdbcPeminjamanDAO.simpan` melakukan upsert peminjam sebelum insert peminjaman.
   - **Status aset saat serah terima/pengembalian**: pinjam mengubah aset menjadi `DIPINJAM`, sedangkan kembali mengubahnya menjadi `TERSEDIA` melalui metode perbarui repository.

6. **Refleksi**: Bila mengulang, integrasi testcontainer PostgreSQL akan ditambahkan lebih awal agar perbedaan SQL lokal dan Docker dapat ditemukan otomatis, bukan hanya pada demo.
