# Catatan Minggu 13: REST API Lanjutan dan Modern OOP

## Yang saya kerjakan
Saya melengkapi modul `api` dengan validasi deklaratif, penanganan kesalahan seragam, agregasi laporan berbasis Stream API, dan kelas generik yang bermakna:
1. Menambahkan anotasi validasi Jakarta (`@NotNull` pada `jenis`, `@NotBlank` pada `kode` dan `nama`) di `AsetRequest.java` serta mengaktifkannya dengan `@Valid` pada `AsetController.buat`.
2. Memperbarui `AsetService.buat` agar memeriksa duplikasi kode aset dan melempar `AsetSudahAdaException`.
3. Melengkapi `GlobalExceptionHandler.java` untuk memetakan `AsetTidakDitemukanException` (404), `AsetSudahAdaException` (409), `MethodArgumentNotValidException` (400 dengan peta field pada `kesalahan`), dan `IllegalArgumentException` (400) ke payload seragam `KesalahanApi`.
4. Mengimplementasikan `LaporanController.asetPerJenis` (`GET /api/laporan/aset-per-jenis`) memakai `Collectors.groupingBy` dan `Collectors.counting()`.
5. Membuat kelas generik `Halaman<T>` (`api/src/main/java/id/ac/upb/asetpinjam/api/common/Halaman.java`) beserta metode `daftarBerhalaman` di `AsetService`, mendokumentasikan **A-13** di `docs/asumsi.md`, menambahkan tes `HalamanDanValidasiTambahanTest.java`, dan menyusun laporan singkat di `docs/laporan-minggu-13.md`.

## Keputusan desain
1. **Validasi Atribut Bergantung Jenis (A-13)**:
   Anotasi Bean Validation hanya dipasang pada field umum yang wajib di semua jenis aset (`jenis`, `kode`, `nama`). Atribut khusus (`kapasitas`, `spesifikasi`, `nomorInventaris`, `laboratorium`, `tingkatRisiko`) dibiarkan nullable pada `AsetRequest` agar tidak memblokir jenis aset lain, sementara aturan domain per jenis tetap ditegakkan oleh `AsetFactory` (`IllegalArgumentException` $\rightarrow$ HTTP 400).
2. **Kelas Generik `Halaman<T>`**:
   Saya membuat `Halaman<T>` sebagai pembungkus hasil paginasi generik dengan parameter tipe `T` (`isi`, `halaman`, `ukuran`, `totalElemen`, `totalHalaman`), dilengkapi metode statis `<T> Halaman<T> dari(List<T>, int, int)` dan metode `<R> Halaman<R> petakan(Function<T, R>)`. Alasannya: struktur paginasi bersifat independen terhadap entitas bisnis (`Aset`, `AsetResponse`, `Peminjaman`, dsb.), sehingga penggunaan generics menghilangkan duplikasi kode pembungkus halaman serta menyediakan transformasi tipe yang *type-safe* dari entitas ke DTO menggunakan lambda (`AsetResponse::dari`).

## Kendala
Menjaga konsistensi bentuk respons kesalahan JSON `KesalahanApi` antara error validasi `@Valid` (`MethodArgumentNotValidException`, yang harus mengisi map `kesalahan` per field) dan pelanggaran aturan domain (`IllegalArgumentException`, yang mengisi `pesan`). Masalah ini diselesaikan dengan memisahkan `@ExceptionHandler` untuk kedua tipe exception tersebut pada `GlobalExceptionHandler` sambil memastikan keduanya tetap mengembalikan record `KesalahanApi` lengkap dengan `status`, `pesan`, dan `kesalahan`.

## Penggunaan AI
- Alat yang dipakai: AI coding assistant (Antigravity).
- Bagian yang dibantu AI: Penambahan anotasi `@NotNull`/`@NotBlank` dan `@Valid`, implementasi `GlobalExceptionHandler`, `LaporanController.asetPerJenis`, pengecekan duplikasi `AsetSudahAdaException` di `AsetService`, pembuatan kelas generik `Halaman<T>`, penulisan **A-13** di `docs/asumsi.md`, tes tambahan, dan catatan ini.
- Prompt utama: "analisis dan kerjakan minggu-13.md".
- Yang saya ubah atau tolak dari saran AI, dan alasannya: Memilih tidak menaruh `@Positive` pada `kapasitas` di `AsetRequest` agar pelanggaran aturan domain seperti `kapasitas: -5` tetap ditangani oleh `Ruang`/`AsetFactory` lewat `IllegalArgumentException` dan benar-benar menguji handler `IllegalArgumentException -> 400`.
- Satu hal yang saya pahami lebih baik sekarang: Bagaimana kombinasi Jakarta Validation, `@RestControllerAdvice`, Stream API, dan Generics membuat lapisan REST API jauh lebih deklaratif, *type-safe*, dan konsisten dalam melaporkan kesalahan ke klien.

