package id.ac.upb.asetpinjam.dao;

import id.ac.upb.asetpinjam.exception.DataAksesException;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.Peminjam;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * Minggu 11: implementasi JDBC untuk {@link PeminjamanDAO}.
 * Aset dimuat lewat {@link AsetDAO} yang diberikan, sedangkan data peminjam dimuat lewat JOIN
 * terhadap tabel {@code peminjam}.
 */
public class JdbcPeminjamanDAO implements PeminjamanDAO {

    private static final String SQL_INSERT =
            "INSERT INTO peminjaman (id, peminjam_id, aset_kode, mulai, selesai, status) VALUES (?, ?, ?, ?, ?, ?)";
    private static final String SQL_SELECT_BY_ID =
            "SELECT p.id, p.peminjam_id, pm.nama AS peminjam_nama, p.aset_kode, p.mulai, p.selesai, p.status "
                    + "FROM peminjaman p JOIN peminjam pm ON p.peminjam_id = pm.id WHERE p.id = ?";
    private static final String SQL_UPDATE_STATUS =
            "UPDATE peminjaman SET status = ? WHERE id = ?";
    private static final String SQL_UPSERT_PEMINJAM =
            "INSERT INTO peminjam (id, nama) VALUES (?, ?) "
                    + "ON CONFLICT (id) DO UPDATE SET nama = EXCLUDED.nama";
    private static final String SQL_SELECT_ALL =
            "SELECT p.id, p.peminjam_id, pm.nama AS peminjam_nama, p.aset_kode, p.mulai, p.selesai, p.status "
                    + "FROM peminjaman p JOIN peminjam pm ON p.peminjam_id = pm.id ORDER BY p.mulai, p.id";

    private final Supplier<Connection> sumberKoneksi;
    private final AsetDAO asetDao;

    public JdbcPeminjamanDAO(Supplier<Connection> sumberKoneksi, AsetDAO asetDao) {
        if (sumberKoneksi == null) {
            throw new IllegalArgumentException("Sumber koneksi tidak boleh null");
        }
        if (asetDao == null) {
            throw new IllegalArgumentException("AsetDAO tidak boleh null");
        }
        this.sumberKoneksi = sumberKoneksi;
        this.asetDao = asetDao;
    }

    @Override
    public void simpan(Peminjaman peminjaman) {
        if (peminjaman == null) {
            throw new IllegalArgumentException("Peminjaman tidak boleh null");
        }
        try (Connection c = sumberKoneksi.get();
                PreparedStatement upsert = c.prepareStatement(SQL_UPSERT_PEMINJAM);
                PreparedStatement ps = c.prepareStatement(SQL_INSERT)) {
            upsert.setString(1, peminjaman.getPeminjam().id());
            upsert.setString(2, peminjaman.getPeminjam().nama());
            upsert.executeUpdate();
            ps.setString(1, peminjaman.getId());
            ps.setString(2, peminjaman.getPeminjam().id());
            ps.setString(3, peminjaman.getAset().getKode());
            ps.setTimestamp(4, Timestamp.valueOf(peminjaman.getMulai()));
            ps.setTimestamp(5, Timestamp.valueOf(peminjaman.getSelesai()));
            ps.setString(6, peminjaman.getStatus().name());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAksesException("Gagal menyimpan peminjaman dengan id: " + peminjaman.getId(), e);
        }
    }

    @Override
    public Optional<Peminjaman> cariById(String id) {
        if (id == null) {
            return Optional.empty();
        }
        String peminjamanId;
        String peminjamId;
        String peminjamNama;
        String asetKode;
        LocalDateTime mulai;
        LocalDateTime selesai;
        StatusPeminjaman status;

        try (Connection c = sumberKoneksi.get();
                PreparedStatement ps = c.prepareStatement(SQL_SELECT_BY_ID)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                peminjamanId = rs.getString("id");
                peminjamId = rs.getString("peminjam_id");
                peminjamNama = rs.getString("peminjam_nama");
                asetKode = rs.getString("aset_kode");
                mulai = rs.getTimestamp("mulai").toLocalDateTime();
                selesai = rs.getTimestamp("selesai").toLocalDateTime();
                status = StatusPeminjaman.valueOf(rs.getString("status"));
            }
        } catch (SQLException e) {
            throw new DataAksesException("Gagal mencari peminjaman dengan id: " + id, e);
        }

        Aset aset = asetDao.cariByKode(asetKode)
                .orElseThrow(() -> new DataAksesException(
                        "Aset dengan kode " + asetKode + " tidak ditemukan untuk peminjaman " + id, null));
        Peminjam peminjam = new Peminjam(peminjamId, peminjamNama);
        Peminjaman peminjaman = new Peminjaman(peminjamanId, peminjam, aset, mulai, selesai);
        peminjaman.setStatusDariPenyimpanan(status);
        return Optional.of(peminjaman);
    }

    @Override
    public List<Peminjaman> semua() {
        List<Peminjaman> hasil = new ArrayList<>();
        try (Connection c = sumberKoneksi.get();
                PreparedStatement ps = c.prepareStatement(SQL_SELECT_ALL);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String peminjamanId = rs.getString("id");
                String peminjamId = rs.getString("peminjam_id");
                String peminjamNama = rs.getString("peminjam_nama");
                String asetKode = rs.getString("aset_kode");
                LocalDateTime mulai = rs.getTimestamp("mulai").toLocalDateTime();
                LocalDateTime selesai = rs.getTimestamp("selesai").toLocalDateTime();
                StatusPeminjaman status = StatusPeminjaman.valueOf(rs.getString("status"));
                Aset aset = asetDao.cariByKode(asetKode)
                        .orElseThrow(() -> new DataAksesException(
                                "Aset dengan kode " + asetKode + " tidak ditemukan", null));
                Peminjaman peminjaman = new Peminjaman(
                        peminjamanId,
                        new Peminjam(peminjamId, peminjamNama),
                        aset,
                        mulai,
                        selesai);
                peminjaman.setStatusDariPenyimpanan(status);
                hasil.add(peminjaman);
            }
            return hasil;
        } catch (SQLException e) {
            throw new DataAksesException("Gagal mengambil daftar peminjaman", e);
        }
    }

    @Override
    public boolean perbaruiStatus(String id, StatusPeminjaman status) {
        if (status == null) {
            throw new IllegalArgumentException("Status peminjaman tidak boleh null");
        }
        if (id == null) {
            return false;
        }
        try (Connection c = sumberKoneksi.get();
                PreparedStatement ps = c.prepareStatement(SQL_UPDATE_STATUS)) {
            ps.setString(1, status.name());
            ps.setString(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAksesException("Gagal memperbarui status peminjaman dengan id: " + id, e);
        }
    }
}
