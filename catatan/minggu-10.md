# Catatan Minggu 10: Design Pattern dan Testing

## Yang saya kerjakan
Saya menerapkan dua *design pattern* pada basis kode Aset-Pinjam serta memperluas cakupan unit test mandiri:
1. Mengimplementasikan metode statis `buat` pada kelas `AsetFactory` (`core/src/main/java/id/ac/upb/asetpinjam/factory/AsetFactory.java`) sebagai pola Factory untuk menginstansiasi `Ruang`, `Laptop`, dan `AlatLab` lengkap dengan validasi tipe, jumlah atribut, angka kapasitas, dan enum `TingkatRisiko`.
2. Mengimplementasikan pola Strategy pada kelas `LayananDenda` (`core/src/main/java/id/ac/upb/asetpinjam/denda/LayananDenda.java`) dengan menyuntikkan dependensi `AturanDenda` via konstruktor (menolak `null`) dan mendelegasikan perhitungan di metode `hitung`.
3. Menambahkan 8 unit test baru pada `core/src/test/java/id/ac/upb/asetpinjam/mahasiswa/PatternDanAsumsiTest.java` (sehingga total terdapat 13 tes mandiri di folder `mahasiswa/` bersama `BatasBentrokTest` dan `JadwalExceptionAsumsiTest`) serta menyusun laporan singkat di `docs/laporan-minggu-10.md` mengacu pada `docs/templates/laporan.md`.

## Keputusan desain
1. **Validasi Ketat di `AsetFactory.buat`**:
   Setiap kegagalan parsing atribut (misalnya `atribut` bernilai `null`, jumlah elemen tidak cocok dengan jenis aset, angka kapasitas bukan bilangan bulat, atau nama `TingkatRisiko` tidak dikenal) langsung ditolak dengan `IllegalArgumentException` berpesan jelas agar kesalahan input tidak berubah menjadi `NullPointerException` atau `ArrayIndexOutOfBoundsException`. Untuk nilai `TingkatRisiko`, input dirapikan dengan `.trim().toUpperCase(Locale.ROOT)` agar toleran terhadap perbedaan kapitalisasi.
2. **Prioritas Unit Test Mandiri**:
   Tes yang saya anggap paling penting untuk ditulis di folder `mahasiswa/` adalah:
   - **Uji batas & asumsi domain** (`BatasBentrokTest`, `JadwalExceptionAsumsiTest`, dan `dendaProgresifSesuaiRumusTieredAsumsiA08`) karena bagian tersebut tidak diuji oleh tes dosen dan hanya dijamin kebenarannya oleh tes kita sendiri.
   - **Uji kasus batas (*edge cases*) dan input tidak valid** (`factoryMenolakAtributKosongSalahJumlahAtauAngkaNonPositif`, `layananDendaMenolakHariNegatifPadaStrategiBawaan`, dan `jadwalAjukanMenolakBentrokDanKuotaTanpaMengubahDaftar`) karena kegagalan di dunia nyata sering muncul dari input tidak terduga dan potensi kerusakan state objek.
   - **Uji kolaborasi kontrak & pola desain** (`layananDendaMendukungPenggantianStrategiSecaraDinamis`, `katalogAsetOverloadingPencarianKataDanJenis`, `asetHanyaBisaDipinjamSaatTersediaDanTidakRusakBerat`) untuk memastikan integrasi antar-komponen tetap selaras.

## Kendala
Menjaga konsistensi validasi pada `AsetFactory` saat berhadapan dengan parameter variadik `String... atribut` (seperti array `null`, elemen kosong, dan `NumberFormatException`) agar semua kegagalan input menghasilkan `IllegalArgumentException` sesuai kontrak. Hal ini diatasi dengan memecah logika pembuatan per jenis aset ke metode pembantu privat (`buatRuang`, `buatLaptop`, `buatAlatLab`) yang memiliki pengecekan prasyarat terstruktur.

## Penggunaan AI
- Alat yang dipakai: AI coding assistant (Antigravity).
- Bagian yang dibantu AI: Implementasi `AsetFactory.buat`, `LayananDenda`, penulisan 8 unit test di `PatternDanAsumsiTest.java`, penyusunan `docs/laporan-minggu-10.md`, serta penyusunan catatan ini.
- Prompt utama: "analisis terlebih dahulu dan kerjakan tugas minggu-10.md".
- Yang saya ubah atau tolak dari saran AI, dan alasannya: Memastikan `AsetFactory` juga menolak array variadik `atribut` yang `null` maupun string `TingkatRisiko` kosong dengan `IllegalArgumentException`, serta memastikan `LayananDenda.hitung` langsung mendelegasikan pemanggilan ke `aturan.hitung(...)` sehingga strategi kustom/lambda tetap bekerja fleksibel tanpa asumsi tambahan yang membatasi.
- Satu hal yang saya pahami lebih baik sekarang: Bagaimana pola Factory menyembunyikan detail konstruksi kelas konkret dari pemanggil, sementara pola Strategy (*Dependency Injection* melalui konstruktor) membuat kelas layanan seperti `LayananDenda` mudah diuji dan diperluas tanpa mengubah kode internalnya, serta bagaimana menulis unit test sendiri memberikan jaminan nyata terhadap asumsi bisnis yang kita buat.

