# Asumsi dan Keputusan Desain

Isi bagian ini sendiri. Satu entri per keputusan. Dinilai dari kejelasan alasan dan konsistensi dengan kode dan tes Anda,
bukan dari jawaban "benar".

Format tiap entri:

```
## A-NN: judul singkat
- Pertanyaan: ...
- Keputusan: ...
- Alasan: ...
- Dampak ke kode: ... (kelas/metode)
- Tes yang membuktikan: ... (nama tes di folder mahasiswa/)
```

## Aturan ambigu dari docs/aturan-bisnis.md

Salin setiap pertanyaan ambigu (nomor 1 sampai 7) ke sini dan jawab. Contoh:

## A-01: batas waktu bentrok
- Pertanyaan: 09:00-11:00 dan 11:00-13:00 pada aset yang sama bentrok atau tidak?
- Keputusan: Tidak bentrok. Peminjaman baru diperbolehkan mulai tepat pada saat peminjaman sebelumnya selesai pada aset yang sama.
- Alasan: Rentang waktu peminjaman dimodelkan sebagai interval setengah terbuka $[t_{mulai}, t_{selesai})$. Waktu selesai menunjukkan batas akhir penggunaan dan saat aset dikembalikan/dikosongkan, sehingga aset langsung siap digunakan untuk sesi peminjaman berikutnya tanpa ada irisan waktu pemakaian simultan. Model ini memaksimalkan utilisasi aset kampus tanpa menimbulkan konflik jadwal riil.
- Dampak ke kode: Pada `id.ac.upb.asetpinjam.jadwal.JadwalPeminjaman.bentrok(Peminjaman)`, pengecekan tumpang tindih waktu menggunakan logika `p1.getMulai().isBefore(p2.getSelesai()) && p2.getMulai().isBefore(p1.getSelesai())`. Jika `p1.getSelesai().equals(p2.getMulai())`, kondisi tersebut menghasilkan `false` sehingga tidak dinyatakan bentrok.
- Tes yang membuktikan: `id.ac.upb.asetpinjam.mahasiswa.BatasBentrokTest.selesaiSamaDenganMulai` dan `id.ac.upb.asetpinjam.mahasiswa.BatasBentrokTest.mulaiSamaDenganSelesaiKebalikan`.

## Asumsi lain

Tambahkan di sini keputusan lain yang Anda ambil: rumus denda progresif, perubahan skema database, format error API, dan seterusnya.

## A-08: Rumus Denda Progresif (Minggu 5)
- Pertanyaan: Bagaimana rumus denda progresif untuk keterlambatan pengembalian aset?
- Keputusan: Menggunakan skema tarif berjenjang (tiered penalty). Keterlambatan hari ke-1 sampai ke-7 menggunakan tarif flat normal. Mulai hari ke-8 dan seterusnya, setiap hari keterlambatan setelah hari ke-7 dikenakan tambahan biaya penalti sebesar 50% dari tarif harian flat aset:
  `Denda = dendaFlat + (hariTerlambat - 7) * (tarifHarian / 2)`
- Alasan: Memberikan masa toleransi satu minggu pertama dengan tarif standar, namun memberikan disinsentif tambahan yang semakin memberatkan jika aset tertahan lebih dari satu minggu. Rumus ini memenuhi seluruh prasyarat: bernilai 0 pada hari ke-0, tidak pernah lebih murah dari tarif flat, monoton naik (tidak pernah turun saat hari bertambah), dan pada hari ke-30 nilainya signifikan lebih tinggi daripada tarif flat.
- Dampak ke kode: `id.ac.upb.asetpinjam.denda.DendaProgresif.hitung(Aset, int)`.
- Tes yang membuktikan: `id.ac.upb.asetpinjam.Minggu05AbstraksiTest.dendaProgresifMemenuhiSyaratMinimal`.

## A-09: Perhitungan Status DIAJUKAN dalam Kuota Laptop (Minggu 9)
- Pertanyaan: Apakah peminjaman laptop yang masih berstatus DIAJUKAN dihitung dalam kuota laptop peminjam?
- Keputusan: Status DIAJUKAN tidak dihitung dalam kuota laptop peminjam. Hanya peminjaman berstatus DISETUJUI atau DIPINJAM yang memotong kuota.
- Alasan: Status DIAJUKAN adalah permohonan awal yang belum tentu disetujui oleh admin/petugas. Jika permohonan yang belum disetujui langsung memotong kuota, peminjam dapat dirugikan oleh antrean pengajuan yang berpotensi ditolak. Sesuai aturan bisnis, kuota membatasi aset yang aktif dipegang atau telah disetujui untuk diserahterimakan.
- Dampak ke kode: Pada `id.ac.upb.asetpinjam.jadwal.JadwalPeminjaman.ajukan`, pengecekan kuota laptop memfilter peminjaman yang berstatus `DISETUJUI` atau `DIPINJAM`.
- Tes yang membuktikan: `id.ac.upb.asetpinjam.mahasiswa.JadwalExceptionAsumsiTest.diajukanTidakDihitungDalamKuotaLaptop`.

## A-10: Pengaruh Status DITOLAK dan DIBATALKAN pada Jadwal Bentrok (Minggu 9)
- Pertanyaan: Apakah peminjaman dengan status DITOLAK atau DIBATALKAN masih menempati jadwal dan menyebabkan bentrok?
- Keputusan: Peminjaman berstatus DITOLAK atau DIBATALKAN tidak menempati jadwal dan tidak dianggap bentrok untuk pengajuan baru.
- Alasan: Ketika suatu pengajuan ditolak atau dibatalkan, hak penggunaan aset pada rentang waktu tersebut telah gugur. Menganggap slot tersebut tetap bentrok akan menghalangi peminjam lain untuk menggunakan aset yang sebenarnya menganggur.
- Dampak ke kode: Pada `id.ac.upb.asetpinjam.jadwal.JadwalPeminjaman.bentrok`, data peminjaman dengan status `DITOLAK` dan `DIBATALKAN` dikecualikan dari pengecekan tumpang tindih waktu.
- Tes yang membuktikan: `id.ac.upb.asetpinjam.mahasiswa.JadwalExceptionAsumsiTest.peminjamanDitolakAtauDibatalkanTidakMenempatiJadwal` dan `peminjamanDibatalkanTidakMenempatiJadwal`.

## A-11: Pemetaan Hierarki Aset ke Satu Tabel dan Query Peminjam (Minggu 11)
- Pertanyaan: Bagaimana memetakan hierarki kelas `Aset` (`Ruang`, `Laptop`, `AlatLab`) ke tabel SQL dan bagaimana memuat data `Peminjam` di `JdbcPeminjamanDAO`?
- Keputusan: Menggunakan strategi **Single Table Inheritance** (*Table-Per-Hierarchy*) sesuai skema `sql/schema.sql` pada tabel `aset` dengan kolom diskriminator `jenis` serta kolom khusus yang bersifat nullable per subkelas (`kapasitas`, `spesifikasi`, `nomor_inventaris`, `laboratorium`, `tingkat_risiko`). Untuk `JdbcPeminjamanDAO.cariById`, data `Peminjam` dimuat dalam satu kueri menggunakan `JOIN` terhadap tabel `peminjam`, sedangkan `Aset` dimuat melalui `AsetDAO.cariByKode`.
- Alasan: Dengan jumlah subkelas yang tetap dan atribut spesifik yang sedikit, Single Table Inheritance menjaga kueri `SELECT` dan `INSERT` tetap sederhana tanpa perlu `JOIN` antartabel subkelas, serta selaras langsung dengan `AsetFactory.buat`. Memuat `Peminjam` lewat `JOIN` menghindari kueri tambahan terpisah (*N+1*) sekaligus tetap menghormati batas abstraksi `AsetDAO`.
- Dampak ke kode: `id.ac.upb.asetpinjam.dao.JdbcAsetDAO` (`simpan`, `cariByKode`, `semua`) dan `id.ac.upb.asetpinjam.dao.JdbcPeminjamanDAO.cariById`.
- Tes yang membuktikan: `id.ac.upb.asetpinjam.Minggu11DaoTest` dan `id.ac.upb.asetpinjam.mahasiswa.JdbcDaoUnitTest`.

## A-12: Pemetaan AsetRequest ke Atribut AsetFactory dan Penanganan Null (Minggu 12)
- Pertanyaan: Bagaimana memetakan record `AsetRequest` (yang field khususnya bisa bernilai `null` tergantung `jenis`) ke parameter variadik `String... atribut` pada `AsetFactory.buat`?
- Keputusan: Pemetaan dilakukan di `AsetService.petakanAtribut(AsetRequest)` berdasarkan nilai `jenis`:
  - Jika `jenis == null`, dikembalikan array kosong `new String[0]` sehingga `AsetFactory.buat` langsung melempar `IllegalArgumentException`.
  - Untuk `RUANG`: jika `kapasitas == null`, dikembalikan `new String[0]` agar ditolak eksplisit dengan `IllegalArgumentException` (bukan dikonversi menjadi string `"null"`); jika tidak null, dipetakan ke `String.valueOf(kapasitas)`.
  - Untuk `LAPTOP`: dipetakan ke `[spesifikasi, nomorInventaris]` (nilai `null` tetap diteruskan dan ditolak oleh validasi konstruktor `Laptop`).
  - Untuk `ALAT_LAB`: dipetakan ke `[laboratorium, tingkatRisiko]` (nilai `null` tetap diteruskan dan ditolak oleh `AsetFactory` / `AlatLab`).
- Alasan: Mencegah konversi `String.valueOf((Object) null)` menjadi string `"null"` pada `kapasitas` serta memusatkan seluruh instansiasi dan validasi objek domain di `AsetFactory` agar controller dan service tetap bersih dari logika konstruksi subkelas.
- Dampak ke kode: `id.ac.upb.asetpinjam.api.aset.AsetService.buat` dan `id.ac.upb.asetpinjam.api.aset.AsetService.petakanAtribut`.
- Tes yang membuktikan: `id.ac.upb.asetpinjam.api.AsetApiTambahanTest`.

## A-13: Anotasi Validasi Jakarta pada Atribut yang Bergantung Jenis (Minggu 13)
- Pertanyaan: Anotasi validasi Jakarta apa yang dipakai pada `AsetRequest` untuk atribut yang hanya berlaku pada jenis aset tertentu (`kapasitas`, `spesifikasi`, `nomorInventaris`, `laboratorium`, `tingkatRisiko`)?
- Keputusan: Anotasi validasi Jakarta (`@NotNull`, `@NotBlank`) hanya dipasang pada field umum yang wajib untuk seluruh jenis aset (`jenis`, `kode`, `nama`). Atribut khusus per jenis dibiarkan nullable tanpa `@NotNull`/`@NotBlank` di `AsetRequest`, dan validasi kelengkapan serta aturan domainnya tetap ditangani oleh `AsetFactory` dan konstruktor subkelas (`Ruang`, `Laptop`, `AlatLab`) yang melempar `IllegalArgumentException` (dipetakan menjadi HTTP `400` dengan `pesan` di `GlobalExceptionHandler`).
- Alasan: Jika `@NotNull` atau `@NotBlank` dipasang pada atribut khusus seperti `kapasitas` atau `spesifikasi`, pengajuan `LAPTOP` akan ditolak karena `kapasitas` null, dan pengajuan `RUANG` akan ditolak karena `spesifikasi` null. Memisahkan validasi struktur dasar (Bean Validation) dan validasi aturan domain per subkelas (`AsetFactory`) menjaga kontrak DTO tetap tunggal sekaligus memastikan pesan error tetap seragam dalam bentuk `KesalahanApi`.
- Dampak ke kode: `id.ac.upb.asetpinjam.api.aset.AsetRequest`, `id.ac.upb.asetpinjam.api.aset.AsetController.buat`, dan `id.ac.upb.asetpinjam.api.error.GlobalExceptionHandler`.
- Tes yang membuktikan: `id.ac.upb.asetpinjam.api.Minggu13LanjutanApiTest` dan `id.ac.upb.asetpinjam.api.HalamanDanValidasiTambahanTest`.

## A-14: Integrasi JDBC dan API Peminjaman (Minggu 14)
- Pertanyaan: Bagaimana aset dan peminjaman dipertahankan, serta bagaimana proses status diproses di sistem lengkap?
- Keputusan: `JdbcAsetRepository` menjadi adapter dari `AsetDAO` ke kontrak `AsetRepository`; Spring menyediakan `JdbcAsetDAO` dan `JdbcPeminjamanDAO` dengan `Koneksi::baru`. `PeminjamanService` memuat jadwal dari `PeminjamanDAO`, menggunakan `JadwalPeminjaman.ajukan`, dan memperbarui status melalui perpindahan status domain. Pengembalian memakai denda progresif dan mengembalikan aset menjadi `TERSEDIA`.
- Alasan: Controller tidak mengandung SQL atau logika domain, sedangkan service tetap dapat menggunakan model, DAO, jadwal, dan strategi denda yang telah diuji.
- Dampak ke kode: `DatabaseConfig`, `JdbcAsetRepository`, `PeminjamanRequest`, `PeminjamanService`, dan `PeminjamanController`.
- Tes yang membuktikan: tes API terbuka minggu 1-13, serta tes kompilasi/integrasi Docker yang dijalankan pada minggu 14.

## A-15: Perhitungan Keterlambatan dan Durasi Ruang (Minggu 14)
- Pertanyaan: Bagaimana keterlambatan waktu dan durasi pengajuan ruang diperlakukan?
- Keputusan: Pengajuan ruang ditolak jika durasinya melebihi `Varian.batasDurasiJam`. Pada pengembalian tanpa parameter hari, keterlambatan dibulatkan ke atas menjadi hari penuh (`ceil`) agar sistem mengenal hari bulat sebagaimana kontrak denda. Parameter `hariTerlambat` dapat diberikan sebagai nilai uji eksplisit.
- Alasan: Pemakaian 25 jam berarti satu hari penuh lebih 1 jam dan harus dikenakan denda minimal dua hari; pembulatan ke atas mencegah pengurangan denda karena keterlambatan di bawah 24 jam.
- Dampak ke kode: `PeminjamanService.hitungHariTerlambat` dan validasi durasi ruang.
- Tes yang membuktikan: tes buatan mahasiswa perlu menambahkan kasus durasi ruang dan pembulatan keterlambatan.

## A-16: Pemakaian Aset yang Sama pada Hari yang Sama (Minggu 14)
- Keputusan: Diperbolehkan hanya pada rentang yang tidak tumpang tindih dan sudah melewati pengecekan bentrok aset.

## A-17: Kondisi Aset Saat Pengembalian (Minggu 14)
- Keputusan: API pengembalian tidak mengubah kondisi fisik secara otomatis; kondisi tetap harus diperbarui oleh petugas melalui endpoint/layanan aset. Bila tidak ada saksi, pengembalian tidak menambah tuduhan kerusakan dan aset hanya berubah menjadi tersedia.

## A-18: Aset Disetujui tetapi Dinyatakan Rusak (Minggu 14)
- Keputusan: Perubahan aset menjadi `RUSAK`/`RUSAK_BERAT` tidak otomatis membatalkan peminjaman; proses serah terima harus menolak peminjaman karena aset tidak tersedia saat `pinjam`, sehingga status tidak dapat dipindah secara sah.

## A-19: Pembatalan Mendadak (Minggu 14)
- Keputusan: Tidak ada sanksi otomatis kurang dari satu jam; pembatalan hanya diperbolehkan dari status `DISETUJUI` dan tetap tidak menambah denda atau slot jadwal.

## A-20: Pengajuan Bisa Dibatalkan dan Status Awal (Minggu 14)
- Keputusan: `DIAJUKAN` tetap dapat berpindah ke `DITOLAK` atau `DISETUJUI`, tetapi tidak langsung ke `DIBATALKAN`; pembatalan baru sah setelah disetujui sesuai aturan status yang pasti.

## A-21: Pengukuran Pelanggaran Jadwal (Minggu 14)
- Keputusan: Peminjaman yang sudah melewati waktu selesai tanpa pengembalian dapat dipindahkan ke `TERLAMBAT` secara eksplisit, sedangkan pengembalian otomatis memindahkan status ke `DIKEMBALIKAN` dan menghitung denda berdasarkan hari terlambat.

