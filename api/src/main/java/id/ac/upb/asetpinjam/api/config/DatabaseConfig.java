package id.ac.upb.asetpinjam.api.config;

import id.ac.upb.asetpinjam.dao.AsetDAO;
import id.ac.upb.asetpinjam.dao.JdbcAsetDAO;
import id.ac.upb.asetpinjam.dao.JdbcPeminjamanDAO;
import id.ac.upb.asetpinjam.dao.Koneksi;
import id.ac.upb.asetpinjam.dao.PeminjamanDAO;
import id.ac.upb.asetpinjam.api.aset.AsetRepository;
import id.ac.upb.asetpinjam.api.aset.InMemoryAsetRepository;
import id.ac.upb.asetpinjam.api.aset.JdbcAsetRepository;
import id.ac.upb.asetpinjam.api.peminjaman.InMemoryPeminjamanDAO;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DatabaseConfig {

    @Bean
    public AsetRepository asetRepository(AsetDAO asetDAO) {
        if (databaseTersedia()) {
            return new JdbcAsetRepository(asetDAO);
        }
        return new InMemoryAsetRepository();
    }

    @Bean
    public AsetDAO asetDAO() {
        return new JdbcAsetDAO(Koneksi::baru);
    }

    @Bean
    public PeminjamanDAO peminjamanDAO(AsetDAO asetDAO) {
        return databaseTersedia()
                ? new JdbcPeminjamanDAO(Koneksi::baru, asetDAO)
                : new InMemoryPeminjamanDAO();
    }

    private static boolean databaseTersedia() {
        String url = System.getenv("DB_URL");
        return url != null && !url.isBlank();
    }
}
