package id.ac.upb.asetpinjam.api.aset;

import id.ac.upb.asetpinjam.model.JenisAset;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * Badan permintaan untuk membuat aset. Atribut yang dipakai bergantung pada jenis:
 * RUANG: kapasitas; LAPTOP: spesifikasi, nomorInventaris; ALAT_LAB: laboratorium, tingkatRisiko.
 *
 * <p>Minggu 13: validasi dasar Jakarta pada field wajib semua jenis (jenis, kode, nama);
 * atribut yang bergantung pada jenis tetap nullable dan divalidasi oleh AsetFactory sesuai jenisnya.
 */
public record AsetRequest(
        @NotNull(message = "jenis wajib diisi") JenisAset jenis,
        @NotBlank(message = "kode tidak boleh kosong") String kode,
        @NotBlank(message = "nama tidak boleh kosong") String nama,
        Integer kapasitas,
        String spesifikasi,
        String nomorInventaris,
        String laboratorium,
        String tingkatRisiko) {
}
