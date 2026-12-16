# Catatan Minggu 15: Ulasan Kode Sejawat dan Dokumentasi

## Yang saya kerjakan
Saya melengkapi dokumentasi pengguna dan pengembang untuk sistem yang telah diintegrasikan pada minggu 14. README kini memuat jalur Docker Compose, variabel lingkungan, OpenAPI, kontrak endpoint utama, dan perintah pengujian. JavaDoc juga ditambahkan pada controller/repository/service penting, sedangkan template PR dan rubrik ulasan digunakan untuk menyiapkan bukti respons terhadap review.

## Keputusan desain
1. **Docker Compose sebagai jalur utamanya**: README menjadikan `docker compose up --build` sebagai cara reproduksi sistem lengkap karena PostgreSQL dan API diorkestrasi bersama.
2. **OpenAPI sebagai kontrak HTTP**: Swagger UI dan `/v3/api-docs` dipertahankan sebagai dokumentasi runtime agar endpoint dapat diverifikasi tanpa membaca controller secara langsung.
3. **Bukti review tetap terpisah dari implementasi**: Catatan dan laporan mencatat keputusan menerima atau menolak saran, sedangkan tautan ulasan GitHub menjadi bukti eksternal sesuai instruksi mingguan.

## Kendala
Kegiatan ulasan dua PR rekan bergantung pada daftar PR yang ditentukan dosen, sehingga tautan dan komentar review belum dapat dipalsukan atau diselesaikan tanpa konteks repositori rekan. Solusinya adalah menyiapkan dokumentasi dan checklist yang mengikuti rubrik dosen, kemudian menambahkan tautan konkret setelah PR ditugaskan.

## Penggunaan AI
- Alat yang dipakai: GitHub Copilot / coding assistant.
- Bagian yang dibantu AI: penyusunan README runbook, JavaDoc kelas public, laporan minggu 15, catatan minggu 15, dan format bukti ulasan.
- Prompt utama: "analisis dan kerjakan minggu-15.md".
- Yang saya ubah atau tolak dari saran AI, dan alasannya: Saya tidak membuat klaim bahwa ulasan rekan sudah dilakukan ketika PR dosen belum ditentukan. Saya juga tidak menyalin komentar generik tanpa referensi baris/konsekuensi kode.
- Satu hal yang saya pahami lebih baik sekarang: Dokumentasi mingguan yang baik harus memungkinkan pengguna menjalankan sistem, pengembang memahami lapisan kode, dan reviewer menilai bukti ulasan secara konkret melalui tautan dan baris PR.
