# Laporan Singkat Minggu 13: REST API Lanjutan dan Modern OOP

1. **Tujuan dan ruang lingkup**:
   Pada minggu ke-13, saya melengkapi REST API Aset-Pinjam dengan validasi input berbasis Jakarta Bean Validation, penanganan error terpusat dalam format `KesalahanApi`, endpoint laporan berbasis Java Stream API, dokumentasi OpenAPI (`/v3/api-docs`), serta penerapan kelas generik `Halaman<T>`.

2. **Desain**:
   - **Validasi Input (`AsetRequest` + `AsetController`)**: Anotasi `@NotNull` pada `jenis` serta `@NotBlank` pada `kode` dan `nama`, diaktifkan dengan `@Valid` pada `AsetController.buat`.
   - **Global Exception Handling (`GlobalExceptionHandler`)**: Memetakan `AsetTidakDitemukanException` (404), `AsetSudahAdaException` (409), `MethodArgumentNotValidException` (400 dengan peta kesalahan per field), dan `IllegalArgumentException` (400 dengan `pesan`) secara seragam ke `KesalahanApi`.
   - **Stream API (`LaporanController.asetPerJenis`)**: Mengagregasi jumlah aset per jenis menggunakan `stream().collect(Collectors.groupingBy(..., Collectors.counting()))`.
   - **Generics (`Halaman<T>`)**: Pembungkus generik hasil paginasi data lengkap dengan metode factory generik `Halaman.dari(...)` dan metode transformasi `petakan(Function<T, R>)` untuk memisahkan metadata halaman dari tipe entitas/DTO.

3. **Hasil**:
   Seluruh tes minggu 1–13 (termasuk `Minggu13LanjutanApiTest` dan `HalamanDanValidasiTambahanTest`) berjalan dan lolos dengan `BUILD SUCCESS` melalui `.\scripts\uji.ps1 -Minggu 13`.

4. **Keputusan dan asumsi**:
   - **A-13 (`docs/asumsi.md`)**: Anotasi Bean Validation hanya ditempatkan pada atribut wajib umum (`jenis`, `kode`, `nama`), sedangkan atribut khusus per jenis dibiarkan nullable pada `AsetRequest` dan divalidasi oleh `AsetFactory` beserta konstruktor subkelas (`IllegalArgumentException` $\rightarrow$ HTTP 400).

5. **Kendala dan solusi**:
   - **Konflik validasi lintas jenis aset pada satu DTO `AsetRequest`**: Menaruh `@NotNull`/`@NotBlank` pada atribut khusus jenis seperti `kapasitas` atau `spesifikasi` akan menggagalkan jenis aset lain. Solusinya adalah membatasi Bean Validation pada field bersama dan membiarkan `AsetFactory` menegakkan aturan domain per jenis.

6. **Refleksi**:
   Jika mengulang dari awal, saya akan memanfaatkan *validation groups* atau hierarki DTO terpisah per jenis (`@JsonTypeInfo`) bila jumlah atribut khusus makin bertambah agar kontrak skema OpenAPI per jenis aset semakin ekspresif.

