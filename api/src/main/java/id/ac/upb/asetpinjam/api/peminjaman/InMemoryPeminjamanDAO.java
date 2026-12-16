package id.ac.upb.asetpinjam.api.peminjaman;

import id.ac.upb.asetpinjam.dao.PeminjamanDAO;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/** Penyimpanan peminjaman di memori untuk tes tanpa PostgreSQL. */
public class InMemoryPeminjamanDAO implements PeminjamanDAO {

    private final Map<String, Peminjaman> data = new ConcurrentHashMap<>();

    @Override
    public void simpan(Peminjaman peminjaman) {
        data.put(peminjaman.getId(), peminjaman);
    }

    @Override
    public Optional<Peminjaman> cariById(String id) {
        return Optional.ofNullable(data.get(id));
    }

    @Override
    public List<Peminjaman> semua() {
        List<Peminjaman> hasil = new ArrayList<>(data.values());
        hasil.sort(Comparator.comparing(Peminjaman::getMulai).thenComparing(Peminjaman::getId));
        return hasil;
    }

    @Override
    public boolean perbaruiStatus(String id, StatusPeminjaman status) {
        Peminjaman peminjaman = data.get(id);
        if (peminjaman == null) {
            return false;
        }
        peminjaman.setStatusDariPenyimpanan(status);
        return true;
    }
}
