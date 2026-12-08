# Catatan Minggu 11: Persistensi Data: DAO dan JDBC

## Yang saya kerjakan
Saya mengimplementasikan lapisan akses data berbasis JDBC untuk PostgreSQL pada dua kelas DAO:
1. `JdbcAsetDAO` (`core/src/main/java/id/ac/upb/asetpinjam/dao/JdbcAsetDAO.java`): mengimplementasikan metode `simpan`, `cariByKode`, `semua`, `perbarui`, dan `hapus` memakai `PreparedStatement`, *try-with-resources*, pembungkusan `SQLException` ke `DataAksesException`, serta pemetaan baris database ke objek subkelas melalui `AsetFactory.buat`.
2. `JdbcPeminjamanDAO` (`core/src/main/java/id/ac/upb/asetpinjam/dao/JdbcPeminjamanDAO.java`): mengimplementasikan `simpan`, `cariById` (menggunakan `JOIN peminjam` dan `AsetDAO.cariByKode`), serta `perbaruiStatus`.
3. Menambahkan asumsi desain **A-11** di `docs/asumsi.md`, unit test JDBC mock di `core/src/test/java/id/ac/upb/asetpinjam/mahasiswa/JdbcDaoUnitTest.java`, dan laporan singkat di `docs/laporan-minggu-11.md`.

## Keputusan desain
1. **Pemetaan Hierarki Aset (A-11)**:
   Saya mempertahankan skema bawaan `sql/schema.sql` menggunakan strategi **Single Table Inheritance** (satu tabel `aset` dengan kolom diskriminator `jenis` dan kolom atribut khusus tiap subkelas yang nullable). Saat `simpan`, kolom milik subkelas lain diisi `NULL` eksplisit via `ps.setNull`, dan saat membaca baris (`cariByKode`/`semua`), objek dibangun melalui `AsetFactory.buat` kemudian `status` dan `kondisi` dipulihkan.
2. **Pengambilan Relasi Peminjam di `JdbcPeminjamanDAO`**:
   Pada `cariById`, data `Peminjam` diambil langsung menggunakan `JOIN peminjam pm ON p.peminjam_id = pm.id` dalam satu kueri agar tidak memicu kueri terpisah, sementara objek `Aset` dimuat lewat `asetDao.cariByKode(asetKode)` setelah blok `Connection`/`ResultSet` peminjaman selesai ditutup agar tidak menahan dua koneksi sekaligus.

## Kendala
Di mesin lokal belum tersedia Docker maupun PostgreSQL terpasang sehingga `Minggu11DaoTest` (yang memakai `@EnabledIfEnvironmentVariable(named = "DB_URL")`) terlewati di lokal. Untuk memastikan logika JDBC tetap teruji sebelum di-push ke CI GitHub Actions (yang menyediakan service PostgreSQL 16), saya menulis `JdbcDaoUnitTest` menggunakan `java.lang.reflect.Proxy` guna memverifikasi parameter `PreparedStatement`, penutupan resource *try-with-resources*, pemetaan `AsetFactory`, dan pembungkusan `DataAksesException`.

## Penggunaan AI
- Alat yang dipakai: AI coding assistant (Antigravity).
- Bagian yang dibantu AI: Implementasi `JdbcAsetDAO` dan `JdbcPeminjamanDAO`, penulisan uji proxy JDBC di `JdbcDaoUnitTest.java`, penyusunan entri A-11 di `docs/asumsi.md`, laporan singkat `docs/laporan-minggu-11.md`, serta catatan ini.
- Prompt utama: "analisis dan kerjakan tugas minggu-11.md".
- Yang saya ubah atau tolak dari saran AI, dan alasannya: Memastikan pemanggilan `asetDao.cariByKode(asetKode)` di `JdbcPeminjamanDAO.cariById` dilakukan setelah blok *try-with-resources* koneksi pertama ditutup agar tidak memegang dua koneksi JDBC secara bersamaan.
- Satu hal yang saya pahami lebih baik sekarang: Pentingnya memisahkan SQL ke dalam lapisan DAO dengan `PreparedStatement` (untuk mencegah SQL Injection seperti `"X'; DROP TABLE aset;--"`) dan mengelola lifecycle koneksi melalui *try-with-resources* agar tidak terjadi kebocoran koneksi.

