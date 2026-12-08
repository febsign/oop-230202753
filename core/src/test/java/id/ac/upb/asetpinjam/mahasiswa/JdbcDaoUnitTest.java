package id.ac.upb.asetpinjam.mahasiswa;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import id.ac.upb.asetpinjam.TestSupport;
import id.ac.upb.asetpinjam.dao.AsetDAO;
import id.ac.upb.asetpinjam.dao.JdbcAsetDAO;
import id.ac.upb.asetpinjam.dao.JdbcPeminjamanDAO;
import id.ac.upb.asetpinjam.exception.DataAksesException;
import id.ac.upb.asetpinjam.model.AlatLab;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.Kondisi;
import id.ac.upb.asetpinjam.model.Laptop;
import id.ac.upb.asetpinjam.model.Peminjam;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.Ruang;
import id.ac.upb.asetpinjam.model.StatusAset;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import id.ac.upb.asetpinjam.model.TingkatRisiko;
import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * Uji unit JDBC DAO menggunakan stub/proxy JDBC ringan sehingga logika PreparedStatement,
 * try-with-resources, pemetaan AsetFactory, dan pembungkusan DataAksesException terverifikasi
 * meskipun dijalankan tanpa instance PostgreSQL lokal.
 */
@Tag("week11")
class JdbcDaoUnitTest {

    @Test
    void jdbcAsetDaoSimpanMemakaiPreparedStatementDanMenutupResource() {
        Map<Integer, Object> params = new HashMap<>();
        AtomicBoolean connClosed = new AtomicBoolean(false);
        AtomicBoolean psClosed = new AtomicBoolean(false);
        StringBuilder capturedSql = new StringBuilder();

        PreparedStatement ps = proxyPreparedStatement(params, psClosed, 1, null);
        Connection conn = proxyConnection(capturedSql, ps, connClosed);

        JdbcAsetDAO dao = new JdbcAsetDAO(() -> conn);
        dao.simpan(new Laptop("L-1", "ThinkPad", "i7/16GB", "INV-99"));

        assertThat(capturedSql.toString()).contains("INSERT INTO aset").contains("VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)");
        assertThat(params.get(1)).isEqualTo("L-1");
        assertThat(params.get(2)).isEqualTo("ThinkPad");
        assertThat(params.get(3)).isEqualTo("LAPTOP");
        assertThat(params.get(7)).isEqualTo("i7/16GB");
        assertThat(params.get(8)).isEqualTo("INV-99");
        assertThat(psClosed).isTrue();
        assertThat(connClosed).isTrue();
    }

    @Test
    void jdbcAsetDaoCariByKodeMemetakanAlatLabViaAsetFactoryDanMenjagaStatusKondisi() {
        Map<String, Object> row = Map.of(
                "kode", "A-1",
                "nama", "Osiloskop",
                "jenis", "ALAT_LAB",
                "status", "RUSAK",
                "kondisi", "RUSAK_RINGAN",
                "laboratorium", "Lab Elektro",
                "tingkat_risiko", "TINGGI");
        AtomicBoolean rsClosed = new AtomicBoolean(false);
        AtomicBoolean psClosed = new AtomicBoolean(false);
        AtomicBoolean connClosed = new AtomicBoolean(false);

        ResultSet rs = proxyResultSet(List.of(row), rsClosed);
        PreparedStatement ps = proxyPreparedStatement(new HashMap<>(), psClosed, 0, rs);
        Connection conn = proxyConnection(new StringBuilder(), ps, connClosed);

        JdbcAsetDAO dao = new JdbcAsetDAO(() -> conn);
        Aset hasil = dao.cariByKode("A-1").orElseThrow();

        assertThat(hasil).isInstanceOf(AlatLab.class);
        assertThat(hasil.getStatus()).isEqualTo(StatusAset.RUSAK);
        assertThat(hasil.getKondisi()).isEqualTo(Kondisi.RUSAK_RINGAN);
        assertThat(((AlatLab) hasil).getLaboratorium()).isEqualTo("Lab Elektro");
        assertThat(((AlatLab) hasil).getTingkatRisiko()).isEqualTo(TingkatRisiko.TINGGI);
        assertThat(rsClosed).isTrue();
        assertThat(psClosed).isTrue();
        assertThat(connClosed).isTrue();
    }

    @Test
    void jdbcAsetDaoMembungkusSqlExceptionMenjadiDataAksesException() {
        AtomicBoolean psClosed = new AtomicBoolean(false);
        AtomicBoolean connClosed = new AtomicBoolean(false);
        SQLException sqlEx = new SQLException("duplicate key value violates unique constraint");

        PreparedStatement ps = (PreparedStatement) Proxy.newProxyInstance(
                PreparedStatement.class.getClassLoader(),
                new Class<?>[] {PreparedStatement.class},
                (proxy, method, args) -> switch (method.getName()) {
                    case "executeUpdate" -> throw sqlEx;
                    case "close" -> {
                        psClosed.set(true);
                        yield null;
                    }
                    default -> null;
                });
        Connection conn = proxyConnection(new StringBuilder(), ps, connClosed);

        JdbcAsetDAO dao = new JdbcAsetDAO(() -> conn);
        assertThatThrownBy(() -> dao.simpan(new Ruang("R-1", "Aula", 50)))
                .isInstanceOf(DataAksesException.class)
                .hasCause(sqlEx);
        assertThat(psClosed).isTrue();
        assertThat(connClosed).isTrue();
    }

    @Test
    void jdbcPeminjamanDaoCariByIdMemakaiJoinPeminjamDanAsetDao() {
        Map<String, Object> row = Map.of(
                "id", "PJ-1",
                "peminjam_id", "P-01",
                "peminjam_nama", "Budi",
                "aset_kode", "R-1",
                "mulai", Timestamp.valueOf(TestSupport.jam(9)),
                "selesai", Timestamp.valueOf(TestSupport.jam(11)),
                "status", "DISETUJUI");
        AtomicBoolean rsClosed = new AtomicBoolean(false);
        AtomicBoolean psClosed = new AtomicBoolean(false);
        AtomicBoolean connClosed = new AtomicBoolean(false);
        StringBuilder capturedSql = new StringBuilder();

        ResultSet rs = proxyResultSet(List.of(row), rsClosed);
        PreparedStatement ps = proxyPreparedStatement(new HashMap<>(), psClosed, 0, rs);
        Connection conn = proxyConnection(capturedSql, ps, connClosed);

        AsetDAO stubAsetDao = new AsetDAO() {
            @Override
            public void simpan(Aset aset) {}

            @Override
            public Optional<Aset> cariByKode(String kode) {
                return "R-1".equals(kode) ? Optional.of(new Ruang("R-1", "Aula", 80)) : Optional.empty();
            }

            @Override
            public List<Aset> semua() {
                return List.of();
            }

            @Override
            public void perbarui(Aset aset) {}

            @Override
            public boolean hapus(String kode) {
                return false;
            }
        };

        JdbcPeminjamanDAO dao = new JdbcPeminjamanDAO(() -> conn, stubAsetDao);
        Peminjaman hasil = dao.cariById("PJ-1").orElseThrow();

        assertThat(capturedSql.toString()).contains("JOIN peminjam");
        assertThat(hasil.getPeminjam()).isEqualTo(new Peminjam("P-01", "Budi"));
        assertThat(hasil.getAset().getKode()).isEqualTo("R-1");
        assertThat(hasil.getStatus()).isEqualTo(StatusPeminjaman.DISETUJUI);
        assertThat(rsClosed).isTrue();
        assertThat(psClosed).isTrue();
        assertThat(connClosed).isTrue();
    }

    private static Connection proxyConnection(StringBuilder sqlOut, PreparedStatement ps, AtomicBoolean closed) {
        return (Connection) Proxy.newProxyInstance(
                Connection.class.getClassLoader(),
                new Class<?>[] {Connection.class},
                (proxy, method, args) -> switch (method.getName()) {
                    case "prepareStatement" -> {
                        sqlOut.append(args[0]);
                        yield ps;
                    }
                    case "close" -> {
                        closed.set(true);
                        yield null;
                    }
                    default -> null;
                });
    }

    private static PreparedStatement proxyPreparedStatement(
            Map<Integer, Object> params, AtomicBoolean closed, int updateCount, ResultSet rs) {
        return (PreparedStatement) Proxy.newProxyInstance(
                PreparedStatement.class.getClassLoader(),
                new Class<?>[] {PreparedStatement.class},
                (proxy, method, args) -> switch (method.getName()) {
                    case "setString", "setInt", "setTimestamp" -> {
                        params.put((Integer) args[0], args[1]);
                        yield null;
                    }
                    case "setNull" -> {
                        params.put((Integer) args[0], null);
                        yield null;
                    }
                    case "executeUpdate" -> updateCount;
                    case "executeQuery" -> rs;
                    case "close" -> {
                        closed.set(true);
                        yield null;
                    }
                    default -> null;
                });
    }

    private static ResultSet proxyResultSet(List<Map<String, Object>> rows, AtomicBoolean closed) {
        AtomicInteger index = new AtomicInteger(-1);
        return (ResultSet) Proxy.newProxyInstance(
                ResultSet.class.getClassLoader(),
                new Class<?>[] {ResultSet.class},
                (proxy, method, args) -> switch (method.getName()) {
                    case "next" -> index.incrementAndGet() < rows.size();
                    case "getString" -> (String) rows.get(index.get()).get(args[0]);
                    case "getInt" -> (Integer) rows.get(index.get()).get(args[0]);
                    case "getTimestamp" -> (Timestamp) rows.get(index.get()).get(args[0]);
                    case "close" -> {
                        closed.set(true);
                        yield null;
                    }
                    default -> null;
                });
    }
}

