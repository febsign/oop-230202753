# Catatan Minggu 12: REST API Dasar dengan Spring Boot

## Yang saya kerjakan
Saya membangun lapisan REST API dasar untuk pengelolaan aset pada modul `api` dengan memisahkan tanggung jawab antara controller, service, dan repository:
1. `AsetController` (`api/src/main/java/id/ac/upb/asetpinjam/api/aset/AsetController.java`): mengimplementasikan endpoint `POST /api/aset` (status `201`), `GET /api/aset` (status `200`), `GET /api/aset/{kode}` (status `200` atau `404`), dan `DELETE /api/aset/{kode}` (status `204` atau `404`) tanpa logika bisnis di dalam controller.
2. `AsetService` (`api/src/main/java/id/ac/upb/asetpinjam/api/aset/AsetService.java`): mengimplementasikan operasi `buat`, `cari`, `semua`, dan `hapus`, dengan membuat instance `Aset` melalui `AsetFactory.buat` dari modul `core`, menyimpannya ke `AsetRepository` (`InMemoryAsetRepository`), serta mengonversi ke `AsetResponse`.
3. `GlobalExceptionHandler` (`api/src/main/java/id/ac/upb/asetpinjam/api/error/GlobalExceptionHandler.java`): menambahkan handler untuk `AsetTidakDitemukanException` (HTTP `404`) dan `IllegalArgumentException` (HTTP `400`) dalam format `KesalahanApi`.
4. Menambahkan dokumentasi keputusan **A-12** di `docs/asumsi.md` dan tes tambahan `AsetApiTambahanTest` untuk memverifikasi jenis `LAPTOP`, `ALAT_LAB`, dan atribut `null`.

## Keputusan desain
1. **Pemetaan `AsetRequest` ke Atribut `AsetFactory` (A-12)**:
   `AsetRequest` memiliki field opsional sesuai jenis aset. Untuk `RUANG`, apabila `kapasitas` bernilai `null`, saya mengembalikan array kosong `new String[0]` (bukan `String.valueOf(null)` yang menghasilkan `"null"`) agar `AsetFactory.buat` menolak dengan pesan atribut tidak lengkap. Untuk `LAPTOP` (`[spesifikasi, nomorInventaris]`) dan `ALAT_LAB` (`[laboratorium, tingkatRisiko]`), nilai `null` diteruskan ke `AsetFactory` dan konstruktor subkelas untuk menghasilkan `IllegalArgumentException`.
2. **Penanganan Error di `GlobalExceptionHandler`**:
   Menggunakan `@RestControllerAdvice` untuk memetakan `AsetTidakDitemukanException` ke HTTP `404` dan `IllegalArgumentException` ke HTTP `400` dengan payload `KesalahanApi`, sehingga controller tetap ringkas tanpa blok `try-catch` berulang.

## Kendala
Menjaga agar pembuatan `Aset` tidak menduplikasi logika konstruksi subkelas di lapisan `api` sekaligus menangani `Integer kapasitas` yang bisa bernilai `null` pada JSON request. Kendala ini diatasi dengan menulis metode pembantu `petakanAtribut(AsetRequest)` di `AsetService` yang tetap menyerahkan seluruh validasi dan instansiasi ke `AsetFactory.buat`.

## Penggunaan AI
- Alat yang dipakai: AI coding assistant (Antigravity).
- Bagian yang dibantu AI: Implementasi `AsetController`, `AsetService`, pemetaan error awal pada `GlobalExceptionHandler`, penulisan entri A-12 di `docs/asumsi.md`, pembuatan `AsetApiTambahanTest.java`, dan penyusunan catatan ini.
- Prompt utama: "analisis dan kerjakan tugas minggu-12.md".
- Yang saya ubah atau tolak dari saran AI, dan alasannya: Memastikan `kapasitas == null` dipetakan menjadi `new String[0]` alih-alih `String.valueOf(kapasitas)` agar pesan error `AsetFactory` tetap jelas dan tidak menafsirkan `null` sebagai string `"null"`.
- Satu hal yang saya pahami lebih baik sekarang: Bagaimana arsitektur berlapis (*Controller -> Service -> Repository*) menjaga pemisahan tanggung jawab (*Separation of Concerns*), serta bagaimana modul `api` dapat langsung memakai ulang `AsetFactory` dan model domain dari modul `core` tanpa menulis ulang aturan bisnis.

