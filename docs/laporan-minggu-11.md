# Laporan Singkat Minggu 11: Persistensi Data (DAO dan JDBC)

1. **Tujuan dan ruang lingkup**:
   Pada minggu ke-11, saya mengimplementasikan lapisan persistensi data berbasis JDBC untuk PostgreSQL yang terpisah dari logika bisnis menggunakan pola **Data Access Object (DAO)**. Implementasi mencakup kelas `JdbcAsetDAO` (CRUD aset) dan `JdbcPeminjamanDAO` (simpan, cari berdasarkan ID, serta pembaruan status peminjaman).

2. **Desain**:
   - **JdbcAsetDAO**: Menggunakan `PreparedStatement` untuk seluruh kueri `INSERT`, `SELECT`, `UPDATE`, dan `DELETE` pada tabel `aset`, dibungkus dengan blok *try-with-resources* pada `Connection`, `PreparedStatement`, dan `ResultSet`. Setiap `SQLException` (termasuk pelanggaran primary key pada `simpan`) dibungkus menjadi `DataAksesException`. Rekonstruksi objek subkelas `Aset` dari `ResultSet` didelegasikan ke `AsetFactory.buat(...)` lalu status dan kondisi diset ulang.
   - **JdbcPeminjamanDAO**: Menggunakan `PreparedStatement` pada tabel `peminjaman` dan menggabungkan (*JOIN*) tabel `peminjam` saat `cariById` untuk memuat objek `Peminjam`, lalu memuat objek `Aset` melalui `AsetDAO.cariByKode` dan mengembalikan status peminjaman lewat `setStatusDariPenyimpanan`.

3. **Hasil**:
   - Seluruh implementasi dikompilasi dan diuji dengan unit test mock JDBC di `JdbcDaoUnitTest` serta seluruh rangkaian tes minggu 1–10 dengan status `BUILD SUCCESS`.
   - `Minggu11DaoTest` dijalankan otomatis terhadap PostgreSQL 16 di lingkungan GitHub Actions CI ketika variabel lingkungan `DB_URL` tersedia.

4. **Keputusan dan asumsi**:
   - **A-11 (`docs/asumsi.md`)**: Menggunakan skema **Single Table Inheritance** (*Table-Per-Hierarchy*) pada tabel `aset` dengan kolom diskriminator `jenis` dan kolom atribut subkelas yang nullable, serta `JOIN peminjam` pada `JdbcPeminjamanDAO.cariById`.

5. **Kendala dan solusi**:
   - **Pengelolaan koneksi saat memuat relasi pada `JdbcPeminjamanDAO.cariById`**: Memanggil `asetDao.cariByKode(...)` di dalam blok koneksi `ResultSet` yang masih terbuka berisiko menahan dua koneksi JDBC secara bersamaan. Solusinya adalah membaca seluruh kolom baris peminjaman terlebih dahulu, menutup koneksi/statement, baru memanggil `asetDao.cariByKode(asetKode)`.
   - **Keamanan dari SQL Injection dan kebocoran resource**: Semua parameter input dikirim melalui placeholder `?` di `PreparedStatement` serta seluruh objek JDBC dikelola lewat *try-with-resources*.

6. **Refleksi**:
   Jika mengulang dari awal, saya akan menyiapkan utilitas pemetaan `ResultSet` dan abstraksi eksekusi JDBC yang lebih ringkas serta menguji integrasi langsung dengan kontainer PostgreSQL lokal sejak awal agar pengujian database penuh dapat langsung diverifikasi sebelum push ke CI.

