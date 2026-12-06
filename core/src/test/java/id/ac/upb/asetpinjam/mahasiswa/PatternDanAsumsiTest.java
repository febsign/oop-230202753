package id.ac.upb.asetpinjam.mahasiswa;

import static id.ac.upb.asetpinjam.TestSupport.pinjam;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import id.ac.upb.asetpinjam.TestSupport;
import id.ac.upb.asetpinjam.config.Varian;
import id.ac.upb.asetpinjam.denda.DendaFlat;
import id.ac.upb.asetpinjam.denda.DendaProgresif;
import id.ac.upb.asetpinjam.denda.LayananDenda;
import id.ac.upb.asetpinjam.exception.KuotaHabisException;
import id.ac.upb.asetpinjam.exception.PeminjamanBentrokException;
import id.ac.upb.asetpinjam.factory.AsetFactory;
import id.ac.upb.asetpinjam.jadwal.JadwalPeminjaman;
import id.ac.upb.asetpinjam.katalog.KatalogAset;
import id.ac.upb.asetpinjam.model.AlatLab;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.JenisAset;
import id.ac.upb.asetpinjam.model.Kondisi;
import id.ac.upb.asetpinjam.model.Laptop;
import id.ac.upb.asetpinjam.model.Peminjam;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.Ruang;
import id.ac.upb.asetpinjam.model.StatusAset;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import id.ac.upb.asetpinjam.model.TingkatRisiko;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * Uji unit mandiri minggu 10: memverifikasi Factory, Strategy, kontrak model,
 * katalog, jadwal, serta konsistensi terhadap docs/asumsi.md.
 */
@Tag("week10")
class PatternDanAsumsiTest {

    @Test
    void factoryMembuatSemuaJenisAsetDenganAtributValid() {
        Aset ruang = AsetFactory.buat(JenisAset.RUANG, "R-10", "Lab Komputer", "40");
        Aset laptop = AsetFactory.buat(JenisAset.LAPTOP, "L-10", "ThinkPad", "i7/16GB", "INV-100");
        Aset alat = AsetFactory.buat(JenisAset.ALAT_LAB, "A-10", "Osiloskop", "Lab Elektro", "sedang");

        assertThat(ruang).isInstanceOf(Ruang.class);
        assertThat(ruang.getJenis()).isEqualTo(JenisAset.RUANG);
        assertThat(((Ruang) ruang).getKapasitas()).isEqualTo(40);

        assertThat(laptop).isInstanceOf(Laptop.class);
        assertThat(laptop.getJenis()).isEqualTo(JenisAset.LAPTOP);
        assertThat(((Laptop) laptop).getSpesifikasi()).isEqualTo("i7/16GB");

        assertThat(alat).isInstanceOf(AlatLab.class);
        assertThat(alat.getJenis()).isEqualTo(JenisAset.ALAT_LAB);
        assertThat(((AlatLab) alat).getTingkatRisiko()).isEqualTo(TingkatRisiko.SEDANG);
    }

    @Test
    void factoryMenolakAtributKosongSalahJumlahAtauAngkaNonPositif() {
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.RUANG, "R-1", "Ruang", "0"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.RUANG, "R-1", "Ruang", "-5"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.RUANG, "R-1", "Ruang", (String[]) null))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.LAPTOP, "L-1", "Laptop", "i5", "INV-1", "ekstra"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.ALAT_LAB, "A-1", "Alat", "Lab", ""))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void layananDendaMendukungPenggantianStrategiSecaraDinamis() {
        Aset laptop = AsetFactory.buat(JenisAset.LAPTOP, "L-20", "Laptop Uji", "i5/8GB", "INV-20");

        LayananDenda flat = new LayananDenda(new DendaFlat());
        LayananDenda progresif = new LayananDenda(new DendaProgresif());
        LayananDenda bebasDenda = new LayananDenda((aset, hari) -> 0L);

        assertThat(flat.hitung(laptop, 5)).isEqualTo(laptop.hitungDenda(5));
        assertThat(progresif.hitung(laptop, 10)).isGreaterThan(flat.hitung(laptop, 10));
        assertThat(bebasDenda.hitung(laptop, 10)).isZero();
    }

    @Test
    void layananDendaMenolakHariNegatifDanAsetNullPadaStrategiBawaan() {
        LayananDenda flat = new LayananDenda(new DendaFlat());
        LayananDenda progresif = new LayananDenda(new DendaProgresif());
        Aset ruang = TestSupport.ruang("R-2");

        assertThatThrownBy(() -> flat.hitung(null, 2)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> progresif.hitung(null, 2)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> flat.hitung(ruang, -1)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> progresif.hitung(ruang, -1)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void dendaProgresifSesuaiRumusTieredAsumsiA08() {
        Aset ruang = TestSupport.ruang("R-A08");
        LayananDenda progresif = new LayananDenda(new DendaProgresif());
        long tarifHarian = ruang.hitungDenda(1);

        assertThat(progresif.hitung(ruang, 0)).isZero();
        assertThat(progresif.hitung(ruang, 7)).isEqualTo(ruang.hitungDenda(7));
        assertThat(progresif.hitung(ruang, 10))
                .isEqualTo(ruang.hitungDenda(10) + 3L * (tarifHarian / 2));
    }

    @Test
    void katalogAsetOverloadingPencarianKataDanJenis() {
        KatalogAset katalog = new KatalogAset();
        katalog.tambah(AsetFactory.buat(JenisAset.RUANG, "R-1", "Ruang Seminar", "50"));
        katalog.tambah(AsetFactory.buat(JenisAset.LAPTOP, "L-1", "Laptop Seminar", "i5", "INV-1"));
        katalog.tambah(AsetFactory.buat(JenisAset.ALAT_LAB, "A-1", "Mikroskop", "Lab Bio", "RENDAH"));

        assertThat(katalog.cari("seminar")).hasSize(2);
        assertThat(katalog.cari("seminar", JenisAset.LAPTOP))
                .singleElement()
                .extracting(Aset::getKode)
                .isEqualTo("L-1");
        assertThat(katalog.cari(null)).isEmpty();
    }

    @Test
    void asetHanyaBisaDipinjamSaatTersediaDanTidakRusakBerat() {
        Aset aset = AsetFactory.buat(JenisAset.RUANG, "R-3", "Ruang Rapat", "15");
        assertThat(aset.bisaDipinjam()).isTrue();

        aset.setKondisi(Kondisi.RUSAK_RINGAN);
        assertThat(aset.bisaDipinjam()).isTrue();

        aset.setKondisi(Kondisi.RUSAK_BERAT);
        assertThat(aset.bisaDipinjam()).isFalse();

        aset.setKondisi(Kondisi.BAIK);
        aset.setStatus(StatusAset.DIPINJAM);
        assertThat(aset.bisaDipinjam()).isFalse();
    }

    @Test
    void jadwalAjukanMenjagaKonsistensiSaatBentrokDanKuotaHabis() {
        int kuota = Varian.aktif().kuotaLaptop;
        JadwalPeminjaman jadwal = new JadwalPeminjaman(kuota);
        Peminjam ani = TestSupport.peminjam("P-ANI");

        jadwal.ajukan(pinjam("J1", ani, TestSupport.ruang("R-1"), 9, 11));
        assertThatThrownBy(() -> jadwal.ajukan(pinjam("J2", TestSupport.peminjam("P-2"), TestSupport.ruang("R-1"), 10, 12)))
                .isInstanceOf(PeminjamanBentrokException.class);
        assertThat(jadwal.semuaUrutMulai()).hasSize(1);

        for (int i = 1; i <= kuota; i++) {
            Peminjaman p = pinjam("JL-" + i, ani, TestSupport.laptop("L-" + i), 8, 10);
            p.ubahStatus(StatusPeminjaman.DISETUJUI);
            jadwal.tambah(p);
        }
        assertThatThrownBy(() -> jadwal.ajukan(pinjam("JL-OVER", ani, TestSupport.laptop("L-OVER"), 12, 14)))
                .isInstanceOf(KuotaHabisException.class);
        assertThat(jadwal.semuaUrutMulai()).hasSize(1 + kuota);
    }
}

