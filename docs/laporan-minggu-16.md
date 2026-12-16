# Laporan Minggu 16: Ujian Akhir Semester

1. **Tujuan dan ruang lingkup**: Menyiapkan bukti demo sistem lengkap dari Docker Compose hingga alur peminjaman, pengembalian, dan denda.

2. **Desain demo**: `scripts/demo-minggu-16.ps1` memanggil API aset dan peminjaman melalui REST. Sistem memproses status melalui `PeminjamanService` dan `Peminjaman.ubahStatus`, menyimpan status lewat DAO, serta menghitung denda melalui `LayananDenda`.

3. **Hasil yang dapat dibuktikan**: API menyediakan OpenAPI, aset dapat dikelola, dan siklus peminjaman mencakup DIAJUKAN, DISETUJUI, DIPINJAM, TERLAMBAT, dan DIKEMBALIKAN. Tes Maven mingguan tetap hijau.

4. **Keputusan dan asumsi**: Tidak ada keputusan aturan baru. Denda dan durasi tetap mengikuti asumsi serta varian NIM yang sudah dicatat pada minggu sebelumnya.

5. **Kendala dan solusi**:
   - **Docker tidak tersedia pada lingkungan kerja**: Compose belum dijalankan di sesi ini, jadi script demo disiapkan tanpa klaim eksekusi sukses; pengguna menjalankannya pada mesin dengan Docker.
   - **Demo mudah melewati batas 5 menit**: urutan dibatasi pada endpoint inti dan Output JSON ringkas.
   - **Verifikasi lisan**: catatan dan dokumentasi dibuat agar penjelasan dapat mengikuti lapisan controller, service, DAO, model, dan denda.

6. **Refleksi**: Rekaman sebaiknya menunjukkan satu alur utama dan satu bukti kegagalan aturan, bukan sekadar menampilkan banyak endpoint.
