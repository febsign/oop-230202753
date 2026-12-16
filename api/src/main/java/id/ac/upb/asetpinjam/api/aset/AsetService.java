package id.ac.upb.asetpinjam.api.aset;

import id.ac.upb.asetpinjam.api.common.Halaman;
import id.ac.upb.asetpinjam.factory.AsetFactory;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.JenisAset;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 * Minggu 12-13: logika aplikasi di antara controller dan repository.
 * Menggunakan AsetFactory dari modul core untuk membuat objek aset.
 */
@Service
public class AsetService {

    private final AsetRepository repository;

    public AsetService(AsetRepository repository) {
        this.repository = repository;
    }

    /**
     * Membuat aset dari permintaan menggunakan {@link AsetFactory} lalu menyimpannya.
     * Kode yang sudah ada melempar {@link AsetSudahAdaException}.
     */
    public AsetResponse buat(AsetRequest permintaan) {
        if (permintaan == null) {
            throw new IllegalArgumentException("Permintaan aset tidak boleh null");
        }
        String[] atribut = petakanAtribut(permintaan);
        Aset aset = AsetFactory.buat(permintaan.jenis(), permintaan.kode(), permintaan.nama(), atribut);
        if (repository.cariByKode(aset.getKode()).isPresent()) {
            throw new AsetSudahAdaException(aset.getKode());
        }
        repository.simpan(aset);
        return AsetResponse.dari(aset);
    }

    /** Mengambil satu aset berdasarkan kode; tidak ditemukan melempar {@link AsetTidakDitemukanException}. */
    public AsetResponse cari(String kode) {
        Aset aset = repository.cariByKode(kode)
                .orElseThrow(() -> new AsetTidakDitemukanException(kode));
        return AsetResponse.dari(aset);
    }

    /** Mengambil seluruh daftar aset terurut dari repository. */
    public List<AsetResponse> semua() {
        return repository.semua().stream()
                .map(AsetResponse::dari)
                .toList();
    }

    /** Mengambil daftar aset berhalaman menggunakan pembungkus generik {@link Halaman}. */
    public Halaman<AsetResponse> daftarBerhalaman(int halaman, int ukuran) {
        return Halaman.dari(repository.semua(), halaman, ukuran)
                .petakan(AsetResponse::dari);
    }

    /** Menghapus aset berdasarkan kode; tidak ditemukan melempar {@link AsetTidakDitemukanException}. */
    public void hapus(String kode) {
        if (!repository.hapus(kode)) {
            throw new AsetTidakDitemukanException(kode);
        }
    }

    private static String[] petakanAtribut(AsetRequest permintaan) {
        JenisAset jenis = permintaan.jenis();
        if (jenis == null) {
            return new String[0];
        }
        return switch (jenis) {
            case RUANG -> permintaan.kapasitas() == null
                    ? new String[0]
                    : new String[] {String.valueOf(permintaan.kapasitas())};
            case LAPTOP -> new String[] {permintaan.spesifikasi(), permintaan.nomorInventaris()};
            case ALAT_LAB -> new String[] {permintaan.laboratorium(), permintaan.tingkatRisiko()};
        };
    }
}
