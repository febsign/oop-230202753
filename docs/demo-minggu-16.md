# Demo Minggu 16: Sistem Lengkap

## Durasi
Target rekaman: 5 menit.

## Urutan demo

1. Tunjukkan repository bersih dan commit terakhir di GitHub.
2. Jalankan `Copy-Item .env.example .env` pada PowerShell dan sesuaikan `DB_PASSWORD`.
3. Jalankan `docker compose up --build`.
4. Buka `http://localhost:8080/swagger-ui.html` dan `http://localhost:8080/v3/api-docs`.
5. Jalankan `./scripts/demo-minggu-16.ps1` atau lakukan alur manual.
6. Tunjukkan JSON aset, status `DIAJUKAN`, `DISETUJUI`, `DIPINJAM`, `TERLAMBAT`, dan `DIKEMBALIKAN` beserta nilai denda.
7. Tutup dengan `docker compose down`.

## Alur otomatis

```powershell
.\scripts\demo-minggu-16.ps1
```

Skrip membuat aset ruang, mengajukan peminjaman, menyetujui, menandai pinjam, menandai terlambat, lalu mengembalikan dengan dua hari keterlambatan. Skrip menyembunyikan detail `.env` dan memastikan API siap melalui `/v3/api-docs` sebelum request.

## Checklist rekaman

- [ ] Sistem dinyalakan dari nol melalui Docker Compose.
- [ ] Database dan API terlihat sehat.
- [ ] Minimal satu aset berhasil dibuat.
- [ ] Peminjaman berhasil diajukan dan disetujui.
- [ ] Status serah terima berubah menjadi `DIPINJAM`.
- [ ] Status terlambat ditunjukkan.
- [ ] Pengembalian menghitung denda.
- [ ] OpenAPI dapat dibuka.
- [ ] Penjelasan paling lama 5 menit.

## Bukti yang dikumpulkan

- Tautan video Moodle:
- Tautan commit/branch:
- Tautan OpenAPI ketika demo berjalan:
