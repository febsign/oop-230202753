# Catatan Minggu 16: Ujian Akhir Semester

## Yang saya kerjakan
Saya menyiapkan artefak demo sistem lengkap dan hardening alur status peminjaman. Implementasi menambahkan endpoint tandai terlambat serta runbook dan skrip PowerShell untuk mendemonstrasikan alur aset sampai pengembalian dan denda dalam waktu sekitar lima menit.

## Keputusan desain
1. **Demo dijalankan melalui Docker Compose**: PostgreSQL dan API dihidupkan dari nol, sehingga bukti demo mencakup persistensi dan jaringan antarcontainer.
2. **Skrip demo memakai HTTP**: `scripts/demo-minggu-16.ps1` hanya memanggil REST API, sehingga lapisan controller → service → DAO/database tetap teruji dari luar.
3. **Denda tetap memakai strategi**: Pengembalian API menerima jumlah hari terlambat atau menghitungnya secara otomatis dan menyerahkan perhitungan ke `LayananDenda`.

## Kendala
Docker Engine tidak tersedia pada sesi kerja ini, sehingga konfigurasi Compose tidak dieksekusi secara lokal meskipun `Dockerfile`, Compose, CI PostgreSQL, dan build Maven sudah diperiksa. Solusinya adalah menyiapkan skrip dan checklist demo yang dapat dijalankan ulang pada mesin dengan Docker.

## Penggunaan AI
- Alat yang dipakai: GitHub Copilot / coding assistant.
- Bagian yang dibantu AI: endpoint status terlambat, skrip demo, runbook demo, catatan, dan laporan Minggu 16.
- Prompt utama: "analisis dan kerjakan minggu-16.md".
- Yang saya ubah atau tolak dari saran AI, dan alasannya: Saya tidak mengklaim Docker telah berhasil dijalankan pada mesin yang tidak memiliki Docker CLI. Demo otomatis dan bukti video tetap harus dijalankan serta diunggah oleh mahasiswa.
- Satu hal yang saya pahami lebih baik sekarang: Demo UAS harus membuktikan integrasi dari nol, status lifecycle yang sah, strategi denda, dan kemampuan menjelaskan setiap lapisan secara lisan.
