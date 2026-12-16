# Laporan Minggu 15: Ulasan Kode Sejawat dan Dokumentasi

1. **Tujuan dan ruang lingkup**: Membuat sistem mudah dijalankan dan dipahami oleh pengguna/pengembang, serta menyiapkan bukti ulasan sejawat sesuai rubrik dosen.

2. **Desain dokumentasi**: README diperluas dengan setup `.env`, Docker Compose, API base URL, OpenAPI, kontrak endpoint utama, dan perintah tes. JavaDoc menjelaskan tanggung jawab controller, service, dan repository integrasi. Template PR tetap menjadi checklist CI, catatan AI, asumsi, dan keamanan.

3. **Hasil**: Dokumen OpenAPI tersedia pada `/v3/api-docs`, Swagger UI pada `/swagger-ui.html`, dan runbook Docker tersedia pada README.

4. **Keputusan dan asumsi**: Tidak ada aturan bisnis baru yang ditambahkan pada minggu ini. Perubahan minggu 15 berfokus pada dokumentasi dan proses review.

5. **Kendala dan solusi**:
   - **PR rekan belum ditentukan**: tautan ulasan diisi hanya setelah dosen menetapkan PR untuk dinilai, agar bukti bukan klaim palsu.
   - **Dokumentasi runtime mudah basi**: README mencantumkan endpoint aktual dan Docker Compose sebagai sumber jalur eksekusi, bukan instruksi manual terpisah yang rawan ketidaksesuaian.
   - **JavaDoc terlalu luas**: dokumentasi hanya ditaruh pada kelas public yang mengendalikan arsitektur, sementara detail implementasi tetap di kode dan dokumen asumsi.

6. **Refleksi**: Tautan PR, commit respons, dan catatan review sebaiknya dicantumkan segera setelah ulasan agar riwayat penilaian dapat ditelusuri tanpa rekonstruksi akhir minggu.
