package id.ac.upb.asetpinjam.api.common;

import java.util.List;
import java.util.function.Function;

/**
 * Minggu 13: pembungkus generik hasil paginasi data.
 * Memisahkan metadata halaman (nomor halaman, ukuran, total elemen, total halaman)
 * dari tipe konten konkret {@code T}.
 */
public record Halaman<T>(
        List<T> isi,
        int halaman,
        int ukuran,
        long totalElemen,
        int totalHalaman) {

    public Halaman {
        if (isi == null) {
            throw new IllegalArgumentException("Isi halaman tidak boleh null");
        }
        if (halaman < 0) {
            throw new IllegalArgumentException("Nomor halaman tidak boleh negatif");
        }
        if (ukuran <= 0) {
            throw new IllegalArgumentException("Ukuran halaman harus lebih dari 0");
        }
        isi = List.copyOf(isi);
    }

    /** Memotong daftar lengkap menjadi satu halaman {@link Halaman}. */
    public static <T> Halaman<T> dari(List<T> semuaData, int halaman, int ukuran) {
        if (semuaData == null) {
            throw new IllegalArgumentException("Daftar data tidak boleh null");
        }
        if (halaman < 0) {
            throw new IllegalArgumentException("Nomor halaman tidak boleh negatif");
        }
        if (ukuran <= 0) {
            throw new IllegalArgumentException("Ukuran halaman harus lebih dari 0");
        }
        long total = semuaData.size();
        int totalHalaman = (int) Math.ceil((double) total / ukuran);
        int awal = Math.min(halaman * ukuran, semuaData.size());
        int akhir = Math.min(awal + ukuran, semuaData.size());
        return new Halaman<>(semuaData.subList(awal, akhir), halaman, ukuran, total, totalHalaman);
    }

    /** Mengubah setiap elemen halaman dari tipe {@code T} ke {@code R} menggunakan lambda/Function. */
    public <R> Halaman<R> petakan(Function<T, R> pemeta) {
        if (pemeta == null) {
            throw new IllegalArgumentException("Fungsi pemeta tidak boleh null");
        }
        List<R> hasil = isi.stream().map(pemeta).toList();
        return new Halaman<>(hasil, halaman, ukuran, totalElemen, totalHalaman);
    }
}

