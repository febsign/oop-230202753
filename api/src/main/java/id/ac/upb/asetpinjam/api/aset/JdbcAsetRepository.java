package id.ac.upb.asetpinjam.api.aset;

import id.ac.upb.asetpinjam.dao.AsetDAO;
import id.ac.upb.asetpinjam.model.Aset;
import java.util.List;
import java.util.Optional;

/** Adaptasi {@link id.ac.upb.asetpinjam.dao.AsetDAO} ke kontrak repository lapisan API. */
public class JdbcAsetRepository implements AsetRepository {

    private final AsetDAO dao;

    public JdbcAsetRepository(AsetDAO dao) {
        if (dao == null) {
            throw new IllegalArgumentException("AsetDAO tidak boleh null");
        }
        this.dao = dao;
    }

    @Override
    public void simpan(Aset aset) {
        dao.simpan(aset);
    }

    @Override
    public Optional<Aset> cariByKode(String kode) {
        return dao.cariByKode(kode);
    }

    @Override
    public List<Aset> semua() {
        return dao.semua();
    }

    @Override
    public void perbarui(Aset aset) {
        if (dao instanceof id.ac.upb.asetpinjam.dao.JdbcAsetDAO jdbc) {
            jdbc.perbarui(aset);
        } else {
            dao.simpan(aset);
        }
    }

    @Override
    public boolean hapus(String kode) {
        return dao.hapus(kode);
    }
}
