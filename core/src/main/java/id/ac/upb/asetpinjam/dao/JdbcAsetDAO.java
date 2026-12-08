package id.ac.upb.asetpinjam.dao;

import id.ac.upb.asetpinjam.exception.DataAksesException;
import id.ac.upb.asetpinjam.factory.AsetFactory;
import id.ac.upb.asetpinjam.model.AlatLab;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.JenisAset;
import id.ac.upb.asetpinjam.model.Kondisi;
import id.ac.upb.asetpinjam.model.Laptop;
import id.ac.upb.asetpinjam.model.Ruang;
import id.ac.upb.asetpinjam.model.StatusAset;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * Minggu 11: implementasi JDBC untuk {@link AsetDAO}.
 * Menggunakan PreparedStatement, try-with-resources, membungkus SQLException ke DataAksesException,
 * serta merekonstruksi objek domain menggunakan {@link AsetFactory}.
 */
public class JdbcAsetDAO implements AsetDAO {

    private static final String KOLOM_ASET =
            "kode, nama, jenis, status, kondisi, kapasitas, spesifikasi, nomor_inventaris, laboratorium, tingkat_risiko";

    private static final String SQL_INSERT =
            "INSERT INTO aset (" + KOLOM_ASET + ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
    private static final String SQL_SELECT_BY_KODE =
            "SELECT " + KOLOM_ASET + " FROM aset WHERE kode = ?";
    private static final String SQL_SELECT_ALL =
            "SELECT " + KOLOM_ASET + " FROM aset ORDER BY kode";
    private static final String SQL_UPDATE =
            "UPDATE aset SET nama = ?, status = ?, kondisi = ? WHERE kode = ?";
    private static final String SQL_DELETE =
            "DELETE FROM aset WHERE kode = ?";

    private final Supplier<Connection> sumberKoneksi;

    public JdbcAsetDAO(Supplier<Connection> sumberKoneksi) {
        if (sumberKoneksi == null) {
            throw new IllegalArgumentException("Sumber koneksi tidak boleh null");
        }
        this.sumberKoneksi = sumberKoneksi;
    }

    @Override
    public void simpan(Aset aset) {
        if (aset == null) {
            throw new IllegalArgumentException("Aset tidak boleh null");
        }
        try (Connection c = sumberKoneksi.get();
                PreparedStatement ps = c.prepareStatement(SQL_INSERT)) {
            isiParameterInsert(ps, aset);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAksesException("Gagal menyimpan aset dengan kode: " + aset.getKode(), e);
        }
    }

    @Override
    public Optional<Aset> cariByKode(String kode) {
        if (kode == null) {
            return Optional.empty();
        }
        try (Connection c = sumberKoneksi.get();
                PreparedStatement ps = c.prepareStatement(SQL_SELECT_BY_KODE)) {
            ps.setString(1, kode);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(petakanBaris(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAksesException("Gagal mencari aset dengan kode: " + kode, e);
        }
    }

    @Override
    public List<Aset> semua() {
        List<Aset> hasil = new ArrayList<>();
        try (Connection c = sumberKoneksi.get();
                PreparedStatement ps = c.prepareStatement(SQL_SELECT_ALL);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(petakanBaris(rs));
            }
            return hasil;
        } catch (SQLException e) {
            throw new DataAksesException("Gagal mengambil daftar semua aset", e);
        }
    }

    @Override
    public void perbarui(Aset aset) {
        if (aset == null) {
            throw new IllegalArgumentException("Aset tidak boleh null");
        }
        try (Connection c = sumberKoneksi.get();
                PreparedStatement ps = c.prepareStatement(SQL_UPDATE)) {
            ps.setString(1, aset.getNama());
            ps.setString(2, aset.getStatus().name());
            ps.setString(3, aset.getKondisi().name());
            ps.setString(4, aset.getKode());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAksesException("Gagal memperbarui aset dengan kode: " + aset.getKode(), e);
        }
    }

    @Override
    public boolean hapus(String kode) {
        if (kode == null) {
            return false;
        }
        try (Connection c = sumberKoneksi.get();
                PreparedStatement ps = c.prepareStatement(SQL_DELETE)) {
            ps.setString(1, kode);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAksesException("Gagal menghapus aset dengan kode: " + kode, e);
        }
    }

    private static void isiParameterInsert(PreparedStatement ps, Aset aset) throws SQLException {
        ps.setString(1, aset.getKode());
        ps.setString(2, aset.getNama());
        ps.setString(3, aset.getJenis().name());
        ps.setString(4, aset.getStatus().name());
        ps.setString(5, aset.getKondisi().name());
        ps.setNull(6, Types.INTEGER);
        ps.setNull(7, Types.VARCHAR);
        ps.setNull(8, Types.VARCHAR);
        ps.setNull(9, Types.VARCHAR);
        ps.setNull(10, Types.VARCHAR);

        if (aset instanceof Ruang ruang) {
            ps.setInt(6, ruang.getKapasitas());
        } else if (aset instanceof Laptop laptop) {
            ps.setString(7, laptop.getSpesifikasi());
            ps.setString(8, laptop.getNomorInventaris());
        } else if (aset instanceof AlatLab alatLab) {
            ps.setString(9, alatLab.getLaboratorium());
            ps.setString(10, alatLab.getTingkatRisiko().name());
        }
    }

    private static Aset petakanBaris(ResultSet rs) throws SQLException {
        String kode = rs.getString("kode");
        String nama = rs.getString("nama");
        JenisAset jenis = JenisAset.valueOf(rs.getString("jenis"));
        StatusAset status = StatusAset.valueOf(rs.getString("status"));
        Kondisi kondisi = Kondisi.valueOf(rs.getString("kondisi"));

        Aset aset = switch (jenis) {
            case RUANG -> AsetFactory.buat(jenis, kode, nama, String.valueOf(rs.getInt("kapasitas")));
            case LAPTOP -> AsetFactory.buat(
                    jenis, kode, nama, rs.getString("spesifikasi"), rs.getString("nomor_inventaris"));
            case ALAT_LAB -> AsetFactory.buat(
                    jenis, kode, nama, rs.getString("laboratorium"), rs.getString("tingkat_risiko"));
        };
        aset.setStatus(status);
        aset.setKondisi(kondisi);
        return aset;
    }
}
