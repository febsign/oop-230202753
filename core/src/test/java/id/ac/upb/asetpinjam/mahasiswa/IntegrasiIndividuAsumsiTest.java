package id.ac.upb.asetpinjam.mahasiswa;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import id.ac.upb.asetpinjam.exception.StatusTidakSahException;
import id.ac.upb.asetpinjam.jadwal.JadwalPeminjaman;
import id.ac.upb.asetpinjam.model.Kondisi;
import id.ac.upb.asetpinjam.model.Peminjam;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.Ruang;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("week14")
class IntegrasiIndividuAsumsiTest {

    private final Peminjam peminjam = new Peminjam("P-14", "Peminjam 14");

    @Test
    void asetSamaBolehDipinjamBerurutanPadaHariYangSama() {
        Ruang ruang = new Ruang("R-14", "Ruang 14", 20);
        Peminjaman pagi = pinjam("M-1", ruang, 9, 11);
        Peminjaman sore = pinjam("M-2", ruang, 11, 13);
        JadwalPeminjaman jadwal = new JadwalPeminjaman(2);
        jadwal.ajukan(pagi);
        jadwal.ajukan(sore);
        assertThat(jadwal.semuaUrutMulai()).extracting(Peminjaman::getId)
                .containsExactly("M-1", "M-2");
    }

    @Test
    void asetPersetujuanTetapTidakBisaDipinjamSaatRusakBerat() {
        Ruang ruang = new Ruang("R-15", "Ruang 15", 20);
        Peminjaman peminjaman = pinjam("M-3", ruang, 9, 11);
        peminjaman.ubahStatus(StatusPeminjaman.DISETUJUI);
        ruang.setKondisi(Kondisi.RUSAK_BERAT);
        assertThat(ruang.bisaDipinjam()).isFalse();
    }

    @Test
    void pengembalianTanpaSaksiTidakMengubahKondisiOtomatis() {
        Ruang ruang = new Ruang("R-16", "Ruang 16", 20);
        Peminjaman peminjaman = pinjam("M-4", ruang, 9, 11);
        peminjaman.ubahStatus(StatusPeminjaman.DISETUJUI);
        peminjaman.ubahStatus(StatusPeminjaman.DIPINJAM);
        peminjaman.ubahStatus(StatusPeminjaman.DIKEMBALIKAN);
        assertThat(ruang.getKondisi()).isEqualTo(Kondisi.BAIK);
    }

    @Test
    void pembatalanDihitungDariStatusDisetujuiBukanDiajukan() {
        Ruang ruang = new Ruang("R-17", "Ruang 17", 20);
        Peminjaman diajukan = pinjam("M-5", ruang, 9, 11);
        assertThatThrownBy(() -> diajukan.ubahStatus(StatusPeminjaman.DIBATALKAN))
                .isInstanceOf(StatusTidakSahException.class);

        Peminjaman disetujui = pinjam("M-6", ruang, 13, 15);
        disetujui.ubahStatus(StatusPeminjaman.DISETUJUI);
        disetujui.ubahStatus(StatusPeminjaman.DIBATALKAN);
        assertThat(disetujui.getStatus()).isEqualTo(StatusPeminjaman.DIBATALKAN);
    }

    @Test
    void statusDiajukanTidakLangsungMasukStatusAkhirLain() {
        Ruang ruang = new Ruang("R-18", "Ruang 18", 20);
        Peminjaman peminjaman = pinjam("M-7", ruang, 9, 11);
        assertThat(peminjaman.getStatus()).isEqualTo(StatusPeminjaman.DIAJUKAN);
        peminjaman.ubahStatus(StatusPeminjaman.DITOLAK);
        assertThat(peminjaman.getStatus()).isEqualTo(StatusPeminjaman.DITOLAK);
    }

    @Test
    void statusTerlambatHanyaDapatDikembalikan() {
        Ruang ruang = new Ruang("R-19", "Ruang 19", 20);
        Peminjaman peminjaman = pinjam("M-8", ruang, 9, 11);
        peminjaman.ubahStatus(StatusPeminjaman.DISETUJUI);
        peminjaman.ubahStatus(StatusPeminjaman.DIPINJAM);
        peminjaman.ubahStatus(StatusPeminjaman.TERLAMBAT);
        peminjaman.ubahStatus(StatusPeminjaman.DIKEMBALIKAN);
        assertThat(peminjaman.getStatus()).isEqualTo(StatusPeminjaman.DIKEMBALIKAN);
    }

    private Peminjaman pinjam(String id, Ruang ruang, int mulaiJam, int selesaiJam) {
        LocalDateTime mulai = LocalDateTime.of(2026, 12, 17, mulaiJam, 0);
        LocalDateTime selesai = LocalDateTime.of(2026, 12, 17, selesaiJam, 0);
        return new Peminjaman(id, peminjam, ruang, mulai, selesai);
    }
}
