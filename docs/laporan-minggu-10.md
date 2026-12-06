# Laporan Singkat Minggu 10: Design Pattern dan Testing

1. **Tujuan dan ruang lingkup**:
   Pada minggu ke-10, saya mengimplementasikan dua pola desain (*design pattern*) utama dalam proyek Aset-Pinjam, yaitu pola **Factory** pada kelas `AsetFactory` untuk sentralisasi pembuatan objek turunan `Aset` dan pola **Strategy** pada kelas `LayananDenda` melalui injeksi dependensi `AturanDenda`. Selain itu, saya menulis rangkaian unit test mandiri di folder `core/src/test/java/id/ac/upb/asetpinjam/mahasiswa/` untuk memverifikasi keandalan kode dan keputusan desain bisnis.

2. **Desain**:
   - **Factory (`AsetFactory.buat`)**: Menyediakan satu pintu pembuatan objek konkret (`Ruang`, `Laptop`, `AlatLab`) berdasarkan `JenisAset` dan parameter variadik `String... atribut`. Validasi input (jenis null, jumlah atribut, angka kapasitas tidak valid, dan nilai enum `TingkatRisiko`) dipusatkan sebelum memanggil konstruktor masing-masing kelas model.
   - **Strategy (`LayananDenda`)**: Menyimpan `AturanDenda` dalam field `private final` yang disuntikkan melalui konstruktor (menolak nilai `null` dengan `IllegalArgumentException`). Metode `hitung(Aset, int)` mendelegasikan perhitungan ke strategi yang disuntikkan (`DendaFlat`, `DendaProgresif`, atau strategi kustom), sehingga aturan denda dapat diganti tanpa memodifikasi `LayananDenda`.

3. **Hasil**:
   Seluruh tes dosen (`Minggu10PatternTest` dan tes minggu-minggu sebelumnya) serta 13 unit test buatan sendiri di folder `mahasiswa/` (`BatasBentrokTest`, `JadwalExceptionAsumsiTest`, dan `PatternDanAsumsiTest`) berjalan hijau dengan `BUILD SUCCESS` melalui perintah `.\scripts\uji.ps1 -Minggu 10`. Perubahan diunggah pada commit dengan prefix `minggu-10:`.

4. **Keputusan dan asumsi**:
   Unit test mandiri mencakup verifikasi asumsi pada `docs/asumsi.md`, antara lain:
   - **A-01** (batas waktu bentrok `selesai == mulai` tidak bentrok) pada `BatasBentrokTest`.
   - **A-08** (rumus denda progresif bertingkat) diuji melalui `LayananDenda(new DendaProgresif())` pada `PatternDanAsumsiTest.dendaProgresifSesuaiRumusTieredAsumsiA08`.
   - **A-09 & A-10** (status `DIAJUKAN` tidak memotong kuota laptop; `DITOLAK`/`DIBATALKAN` melepaskan slot jadwal) pada `JadwalExceptionAsumsiTest`.

5. **Kendala dan solusi**:
   - **Validasi input string pada Factory**: Atribut dari parameter `String...` rawan bernilai `null`, kosong, memiliki spasi berlebih, atau format angka/enum yang salah. Solusinya adalah memeriksa panjang array dan kondisi `null`/`blank` secara eksplisit serta membungkus `NumberFormatException` atau error parsing enum menjadi `IllegalArgumentException` yang informatif.
   - **Manfaat testing yang dirasakan**: Menulis unit test sendiri memaksa saya memikirkan skenario batas (*edge cases*) seperti kapasitas `0`/negatif, jumlah atribut berlebih, hari terlambat negatif, dan konsistensi state ketika exception terjadi, bukan sekadar skenario sukses (*happy path*). Tes otomatis juga memberi rasa aman saat merefaktor atau menambah fitur karena regresi langsung terdeteksi.

6. **Refleksi**:
   Jika mengulang dari awal, saya akan menulis unit test untuk setiap aturan asumsi dan kasus batas secara bersamaan saat mengimplementasikan kelasnya (*test-first* atau *incremental testing*), bukan menunggu hingga minggu ke-10, agar potensi bug pada edge case dapat ditemukan lebih dini.

