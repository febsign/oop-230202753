package id.ac.upb.asetpinjam.api.peminjaman;

import id.ac.upb.asetpinjam.api.aset.AsetRepository;
import id.ac.upb.asetpinjam.config.Varian;
import id.ac.upb.asetpinjam.dao.PeminjamanDAO;
import id.ac.upb.asetpinjam.denda.DendaProgresif;
import id.ac.upb.asetpinjam.denda.LayananDenda;
import id.ac.upb.asetpinjam.jadwal.JadwalPeminjaman;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.Peminjam;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.StatusAset;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;

/**
 * Melaksanakan proses peminjaman lintas repository/DAO, jadwal, dan strategi denda.
 * SQL dan mapping database tidak digunakan di controller.
 */
@Service
public class PeminjamanService {

    private final AsetRepository asetRepository;
    private final PeminjamanDAO peminjamanDAO;

    public PeminjamanService(AsetRepository asetRepository, PeminjamanDAO peminjamanDAO) {
        if (asetRepository == null) {
            throw new IllegalArgumentException("AsetRepository tidak boleh null");
        }
        if (peminjamanDAO == null) {
            throw new IllegalArgumentException("PeminjamanDAO tidak boleh null");
        }
        this.asetRepository = asetRepository;
        this.peminjamanDAO = peminjamanDAO;
    }

    public PeminjamanResponse ajukan(PeminjamanRequest permintaan) {
        if (permintaan == null) {
            throw new IllegalArgumentException("Permintaan peminjaman tidak boleh null");
        }
        Aset aset = asetRepository.cariByKode(permintaan.asetKode())
                .orElseThrow(() -> new PeminjamanTidakDitemukanException(permintaan.asetKode()));
        if (!aset.bisaDipinjam()) {
            throw new IllegalArgumentException("Aset tidak tersedia untuk dipinjam: " + aset.getKode());
        }
        if (permintaan.mulai() == null || permintaan.selesai() == null
                || !permintaan.selesai().isAfter(permintaan.mulai())) {
            throw new IllegalArgumentException("waktu selesai harus setelah waktu mulai");
        }

        JadwalPeminjaman jadwal = jadwalDariDatabase();
        String namaPeminjam = permintaan.peminjamNama() == null || permintaan.peminjamNama().isBlank()
                ? "Peminjam " + permintaan.peminjamId()
                : permintaan.peminjamNama().trim();
        Peminjaman baru = new Peminjaman(
                UUID.randomUUID().toString(),
                new Peminjam(permintaan.peminjamId(), namaPeminjam),
                aset,
                permintaan.mulai(),
                permintaan.selesai());

        if (aset.getJenis() == id.ac.upb.asetpinjam.model.JenisAset.RUANG) {
            long jam = Duration.between(permintaan.mulai(), permintaan.selesai()).toHours();
            int batasJam = Varian.aktif().batasDurasiJam;
            if (Duration.between(permintaan.mulai(), permintaan.selesai()).compareTo(Duration.ofHours(batasJam)) > 0) {
                throw new IllegalArgumentException("Durasi peminjaman ruang melebihi batas " + batasJam + " jam");
            }
        }

        jadwal.ajukan(baru);
        peminjamanDAO.simpan(baru);
        return PeminjamanResponse.dari(baru);
    }

    public PeminjamanResponse cari(String id) {
        Peminjaman p = peminjamanDAO.cariById(id)
                .orElseThrow(() -> new PeminjamanTidakDitemukanException(id));
        return PeminjamanResponse.dari(p);
    }

    public List<PeminjamanResponse> semua() {
        return peminjamanDAO.semua().stream().map(PeminjamanResponse::dari).toList();
    }

    public PeminjamanResponse setujui(String id) {
        Peminjaman p = muat(id);
        p.ubahStatus(StatusPeminjaman.DISETUJUI);
        peminjamanDAO.perbaruiStatus(id, p.getStatus());
        return PeminjamanResponse.dari(p);
    }

    public PeminjamanResponse pinjam(String id) {
        Peminjaman p = muat(id);
        p.ubahStatus(StatusPeminjaman.DIPINJAM);
        peminjamanDAO.perbaruiStatus(id, p.getStatus());
        Aset aset = p.getAset();
        aset.setStatus(StatusAset.DIPINJAM);
        asetRepository.perbarui(aset);
        return PeminjamanResponse.dari(p);
    }

    public PeminjamanResponse terlambat(String id) {
        Peminjaman p = muat(id);
        p.ubahStatus(StatusPeminjaman.TERLAMBAT);
        peminjamanDAO.perbaruiStatus(id, p.getStatus());
        return PeminjamanResponse.dari(p);
    }

    public PengembalianResponse kembalikan(String id, Integer hariTerlambat) {
        Peminjaman p = muat(id);
        p.ubahStatus(StatusPeminjaman.DIKEMBALIKAN);
        peminjamanDAO.perbaruiStatus(id, p.getStatus());

        Aset aset = p.getAset();
        aset.setStatus(StatusAset.TERSEDIA);
        asetRepository.perbarui(aset);

        int hari = hariTerlambat == null ? hitungHariTerlambat(p) : hariTerlambat;
        if (hari < 0) {
            throw new IllegalArgumentException("Hari terlambat tidak boleh negatif");
        }
        long denda = new LayananDenda(new DendaProgresif()).hitung(aset, hari);
        return new PengembalianResponse(id, p.getStatus(), denda);
    }

    private Peminjaman muat(String id) {
        if (id == null || id.isBlank()) {
            throw new PeminjamanTidakDitemukanException(id);
        }
        return peminjamanDAO.cariById(id)
                .orElseThrow(() -> new PeminjamanTidakDitemukanException(id));
    }

    private JadwalPeminjaman jadwalDariDatabase() {
        JadwalPeminjaman jadwal = new JadwalPeminjaman(Varian.aktif().kuotaLaptop);
        peminjamanDAO.semua().forEach(jadwal::tambah);
        return jadwal;
    }

    private int hitungHariTerlambat(Peminjaman p) {
        Duration terlambat = Duration.between(p.getSelesai(), LocalDateTime.now());
        if (terlambat.isNegative()) {
            return 0;
        }
        long hari = terlambat.toDays();
        if (terlambat.minus(Duration.ofDays(hari)).isZero()) {
            return (int) hari;
        }
        return (int) (hari + 1);
    }
}
